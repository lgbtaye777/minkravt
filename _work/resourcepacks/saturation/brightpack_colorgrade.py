#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
BrightPack Colorgrade

Мягко осветляет PNG-текстуры распакованного Minecraft resource pack'а, не трогая мобов/Entity/CEM.
Оригинальный пак не меняется: скрипт копирует его в новую папку и патчит уже копию.

Зависимости:
    pip install pillow numpy

Быстрый запуск:
    python brightpack_colorgrade.py

Если рядом со скриптом лежит одна папка с pack.mcmeta и assets/, она будет выбрана автоматически.
Иначе укажи путь явно:
    python brightpack_colorgrade.py "Мой Resource Pack" --strength 1.0 --zip
"""

from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import sys
import zipfile
from collections import Counter, defaultdict
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Dict, Iterable, List, Optional, Sequence, Tuple

try:
    import numpy as np
    from PIL import Image
except Exception as exc:  # pragma: no cover - helpful CLI message
    print("Не хватает зависимостей. Установи их так: pip install pillow numpy", file=sys.stderr)
    raise


@dataclass(frozen=True)
class GradeProfile:
    name: str
    lift: float                 # midtone/high-safe brightness lift
    gamma: float                # < 1.0 brightens; applied softly, not to black outlines
    saturation: float           # normal saturation multiplier
    vibrance: float             # boosts less-saturated pixels more than already-saturated ones
    contrast: float = 1.0
    warmth: Tuple[float, float, float] = (1.0, 1.0, 1.0)
    green_warm: float = 0.0     # pushes green slightly toward sunny yellow-green
    cyan_clean: float = 0.0     # tiny cyan/blue cleanup for water/ice/sky
    max_value: float = 0.988    # soft highlight ceiling before final clamp


# Настроено под айдентику из шоукейса: сочная дневная зелень, тёплое дерево,
# чистое небо/вода, камень без кислотности и без выбеливания.
PROFILES: Dict[str, GradeProfile] = {
    "default": GradeProfile("default", lift=0.046, gamma=0.940, saturation=1.014, vibrance=0.022, contrast=1.002),
    "foliage": GradeProfile(
        "foliage", lift=0.074, gamma=0.912, saturation=1.018, vibrance=0.042,
        warmth=(1.012, 1.006, 0.986), green_warm=0.026, max_value=0.982,
    ),
    "plant": GradeProfile(
        "plant", lift=0.070, gamma=0.918, saturation=1.024, vibrance=0.044,
        warmth=(1.010, 1.006, 0.988), green_warm=0.022, max_value=0.984,
    ),
    "flower": GradeProfile(
        "flower", lift=0.060, gamma=0.925, saturation=1.032, vibrance=0.050,
        warmth=(1.006, 1.003, 0.996), max_value=0.986,
    ),
    "wood": GradeProfile(
        "wood", lift=0.055, gamma=0.928, saturation=1.024, vibrance=0.025,
        warmth=(1.017, 1.007, 0.992), contrast=1.004,
    ),
    "earth": GradeProfile(
        "earth", lift=0.057, gamma=0.925, saturation=1.020, vibrance=0.024,
        warmth=(1.014, 1.006, 0.993), contrast=1.003,
    ),
    "sand": GradeProfile(
        "sand", lift=0.061, gamma=0.920, saturation=1.018, vibrance=0.020,
        warmth=(1.012, 1.008, 0.996), max_value=0.985,
    ),
    "stone": GradeProfile("stone", lift=0.040, gamma=0.945, saturation=1.004, vibrance=0.006, contrast=1.004),
    "ore": GradeProfile("ore", lift=0.045, gamma=0.940, saturation=1.016, vibrance=0.018, contrast=1.004),
    "metal": GradeProfile("metal", lift=0.034, gamma=0.955, saturation=1.004, vibrance=0.006, contrast=1.004),
    "water": GradeProfile(
        "water", lift=0.047, gamma=0.936, saturation=1.020, vibrance=0.026,
        warmth=(0.996, 1.004, 1.010), cyan_clean=0.016, max_value=0.986,
    ),
    "snow": GradeProfile("snow", lift=0.030, gamma=0.965, saturation=1.002, vibrance=0.003, contrast=1.002, max_value=0.975),
    "nether": GradeProfile(
        "nether", lift=0.036, gamma=0.952, saturation=1.012, vibrance=0.014,
        warmth=(1.010, 1.002, 0.992), contrast=1.004,
    ),
    "end": GradeProfile("end", lift=0.032, gamma=0.958, saturation=1.010, vibrance=0.012, contrast=1.002),
    "item": GradeProfile("item", lift=0.042, gamma=0.943, saturation=1.016, vibrance=0.020, contrast=1.002),
    "colormap": GradeProfile(
        "colormap", lift=0.050, gamma=0.930, saturation=1.024, vibrance=0.036,
        warmth=(1.010, 1.006, 0.988), green_warm=0.022, max_value=0.982,
    ),
    "sky": GradeProfile(
        "sky", lift=0.036, gamma=0.950, saturation=1.012, vibrance=0.014,
        warmth=(0.996, 1.004, 1.010), cyan_clean=0.012, max_value=0.985,
    ),
    "particle": GradeProfile("particle", lift=0.034, gamma=0.952, saturation=1.012, vibrance=0.014, contrast=1.001),
    "armor": GradeProfile("armor", lift=0.030, gamma=0.960, saturation=1.006, vibrance=0.006, contrast=1.002),
}


# Пути, где правки чаще ломают совместимость, читаемость или Fresh Animations/EMF/ETF.
DEFAULT_STRENGTH = 1.35
EXTRA_BRIGHTNESS_MULTIPLIER = 1.35
EXTRA_CHROMA_MULTIPLIER = 1.45

ALWAYS_SKIP_SUBSTRINGS: Tuple[str, ...] = (
    "/textures/entity/",
    "/optifine/cem/",
    "/cem/",
    "/emf/",
    "/etf/",
    "/optifine/random/entity/",
    "/textures/gui/",
    "/textures/font/",
    "/textures/mob_effect/",
    "/textures/map/",
    "/textures/misc/",
    "/textures/painting/",
    "/textures/trims/",
)

# PBR/шейдерные карты и эмиссивы нельзя осветлять как обычный albedo/diffuse.
PBR_SUFFIX_RE = re.compile(
    r"(^|[_\-.])(n|normal|normals|s|spec|specular|e|emissive|height|roughness|metallic|metalness|ao|occlusion|mer|orm)(\d+)?$",
    re.IGNORECASE,
)
PBR_NAME_SUBSTRINGS: Tuple[str, ...] = (
    "_normal", "-normal", ".normal",
    "_specular", "-specular", ".specular",
    "_emissive", "-emissive", ".emissive",
    "_height", "-height", ".height",
    "_roughness", "-roughness", ".roughness",
    "_metallic", "-metallic", ".metallic",
    "_metalness", "-metalness", ".metalness",
)

PROCESS_HINTS: Tuple[str, ...] = (
    "/textures/block/",
    "/textures/item/",
    "/textures/particle/",
    "/textures/environment/",
    "/textures/colormap/",
    "/textures/models/armor/",
    "/optifine/ctm/",
    "/optifine/cit/",
    "/optifine/sky/",
    "/optifine/colormap/",
)

FOLIAGE_WORDS = {
    "grass", "leaves", "leaf", "foliage", "fern", "vine", "vines", "moss", "mossy", "azalea",
    "lily", "kelp", "seagrass", "bush", "sapling", "crop", "wheat", "carrot", "carrots", "potato",
    "potatoes", "beetroot", "beetroots", "cactus", "sugar_cane", "bamboo", "roots", "sprouts",
}
PLANT_WORDS = {
    "tall_grass", "short_grass", "large_fern", "dead_bush", "nether_sprouts", "twisting_vines",
    "weeping_vines", "hanging_roots", "mangrove_roots", "pitcher_plant", "torchflower", "cave_vines",
}
FLOWER_WORDS = {
    "flower", "dandelion", "poppy", "tulip", "orchid", "allium", "azure_bluet", "cornflower", "lilac",
    "peony", "rose", "sunflower", "daisy", "spore_blossom", "pink_petals",
}
WOOD_WORDS = {
    "wood", "planks", "log", "stem", "hyphae", "stripped", "bark", "door", "trapdoor", "fence", "gate",
    "slab", "stairs", "boat", "sign", "chest", "barrel", "bookshelf", "cabinet", "table", "chair",
}
EARTH_WORDS = {
    "dirt", "mud", "podzol", "farmland", "path", "rooted_dirt", "clay", "terracotta", "brick", "bricks",
    "gravel", "coarse_dirt", "mycelium",
}
SAND_WORDS = {"sand", "sandstone", "red_sand", "concrete_powder", "end_stone"}
STONE_WORDS = {
    "stone", "cobblestone", "cobbled", "deepslate", "tuff", "andesite", "diorite", "granite", "basalt",
    "blackstone", "calcite", "dripstone", "slate", "netherrack", "bedrock", "polished", "tiles",
}
ORE_WORDS = {"ore", "raw_", "amethyst", "lapis", "diamond", "emerald", "redstone", "coal", "copper", "quartz"}
METAL_WORDS = {"iron", "gold", "netherite", "chainmail", "anvil", "cauldron", "rail", "lantern"}
WATER_WORDS = {"water", "ice", "packed_ice", "blue_ice", "bubble", "prismarine", "coral", "sealantern", "sea_lantern"}
SNOW_WORDS = {"snow", "powder_snow", "white_wool", "quartz"}
NETHER_WORDS = {"nether", "crimson", "warped", "soul", "magma", "lava", "glowstone", "shroomlight"}
END_WORDS = {"end_", "purpur", "chorus", "endstone", "end_stone"}
SKY_WORDS = {"sky", "cloud", "sun", "moon", "stars"}


def normalize_rel(path: Path) -> str:
    return path.as_posix().replace("\\", "/").lower()


def split_words(path: str) -> List[str]:
    parts = re.split(r"[/_\-.\s]+", path.lower())
    # Also keep underscore phrases by filename/path for names like grass_block_top.
    return [p for p in parts if p]


def has_word(path: str, words: Iterable[str]) -> bool:
    tokens = set(split_words(path))
    for word in words:
        if word.endswith("_") or word.endswith("/"):
            if word in path:
                return True
        elif "_" in word:
            if word in path:
                return True
        elif word in tokens or word in path:
            return True
    return False


def smoothstep(edge0: float, edge1: float, x: np.ndarray) -> np.ndarray:
    if edge0 == edge1:
        return (x >= edge1).astype(np.float32)
    t = np.clip((x - edge0) / (edge1 - edge0), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)


def luminance(rgb: np.ndarray) -> np.ndarray:
    return rgb[..., 0] * 0.2126 + rgb[..., 1] * 0.7152 + rgb[..., 2] * 0.0722


def saturation_estimate(rgb: np.ndarray) -> np.ndarray:
    maxc = np.max(rgb, axis=-1)
    minc = np.min(rgb, axis=-1)
    return np.where(maxc > 1e-6, (maxc - minc) / maxc, 0.0)


def image_color_hints(rgba: np.ndarray, mask: np.ndarray) -> Dict[str, float]:
    """Cheap pixel analysis for context fallback when the path is vague."""
    if not np.any(mask):
        return {"green": 0.0, "blue": 0.0, "warm": 0.0, "neutral": 1.0, "mean_luma": 0.0, "mean_sat": 0.0}

    rgb = rgba[..., :3][mask].astype(np.float32) / 255.0
    # Limit huge images for speed; deterministic stride, no randomness.
    if rgb.shape[0] > 200_000:
        stride = max(1, rgb.shape[0] // 200_000)
        rgb = rgb[::stride]

    r, g, b = rgb[:, 0], rgb[:, 1], rgb[:, 2]
    sat = saturation_estimate(rgb)
    lum = luminance(rgb)
    chroma_ok = sat > 0.12

    green = np.mean((g > r * 1.05) & (g > b * 1.06) & chroma_ok)
    blue = np.mean((b > r * 1.05) & (g > r * 0.90) & chroma_ok)
    warm = np.mean((r > b * 1.08) & (g > b * 0.70) & chroma_ok)
    neutral = np.mean(sat < 0.10)
    return {
        "green": float(green),
        "blue": float(blue),
        "warm": float(warm),
        "neutral": float(neutral),
        "mean_luma": float(np.mean(lum)),
        "mean_sat": float(np.mean(sat)),
    }


def should_skip_png(rel: Path) -> Optional[str]:
    p = "/" + normalize_rel(rel)
    name = rel.name.lower()
    stem = rel.stem.lower()

    if not name.endswith(".png"):
        return "not_png"

    for bad in ALWAYS_SKIP_SUBSTRINGS:
        if bad in p:
            return f"protected_path:{bad.strip('/')}"

    # Explicitly keep colormaps processable; suffix checks below should not eat grass/foliage maps.
    if "/textures/colormap/" not in p and "/optifine/colormap/" not in p:
        if any(s in stem for s in PBR_NAME_SUBSTRINGS):
            return "pbr_or_emissive_name"
        if PBR_SUFFIX_RE.search(stem):
            return "pbr_or_emissive_suffix"

    if not any(hint in p for hint in PROCESS_HINTS):
        return "outside_world_texture_scope"

    return None


def classify_texture(rel: Path, rgba: np.ndarray, mask: np.ndarray) -> str:
    p = "/" + normalize_rel(rel)

    if "/textures/colormap/" in p or "/optifine/colormap/" in p:
        return "colormap"
    if "/optifine/sky/" in p or has_word(p, SKY_WORDS):
        return "sky"
    if "/textures/particle/" in p:
        return "particle"
    if "/textures/models/armor/" in p:
        return "armor"

    # Strong context first.
    if has_word(p, NETHER_WORDS):
        return "nether"
    if has_word(p, END_WORDS):
        return "end"
    if has_word(p, FLOWER_WORDS):
        return "flower"
    if has_word(p, PLANT_WORDS):
        return "plant"
    if has_word(p, FOLIAGE_WORDS):
        return "foliage"
    if has_word(p, WATER_WORDS):
        return "water"
    if has_word(p, SNOW_WORDS):
        return "snow"
    if has_word(p, WOOD_WORDS):
        return "wood"
    if has_word(p, ORE_WORDS):
        return "ore"
    if has_word(p, METAL_WORDS):
        return "metal"
    if has_word(p, SAND_WORDS):
        return "sand"
    if has_word(p, EARTH_WORDS):
        return "earth"
    if has_word(p, STONE_WORDS):
        return "stone"

    # Items are usually small icons; do not over-grade them unless path/colour says otherwise.
    if "/textures/item/" in p or "/optifine/cit/" in p:
        return "item"

    # Pixel fallback for vague mod textures/CTM.
    hints = image_color_hints(rgba, mask)
    if hints["green"] > 0.34 and hints["mean_sat"] > 0.18:
        return "foliage"
    if hints["blue"] > 0.34 and hints["mean_sat"] > 0.14:
        return "water"
    if hints["neutral"] > 0.72 and hints["mean_luma"] < 0.72:
        return "stone"
    if hints["warm"] > 0.46 and hints["mean_sat"] > 0.16:
        return "wood"

    return "default"


def effective_profile(profile_name: str, strength: float) -> GradeProfile:
    p = PROFILES[profile_name]
    # Strength scales toward/away from identity. Clamp so "oops, 3.0" does not nuke the pack.
    s = float(np.clip(strength, 0.0, 2.0))
    brightness_s = float(np.clip(s * EXTRA_BRIGHTNESS_MULTIPLIER, 0.0, 2.35))
    chroma_s = float(np.clip(s * EXTRA_CHROMA_MULTIPLIER, 0.0, 2.0))
    gamma = 1.0 - (1.0 - p.gamma) * brightness_s
    gamma = float(np.clip(gamma, 0.80, 1.06))
    sat = 1.0 + (p.saturation - 1.0) * chroma_s
    contrast = 1.0 + (p.contrast - 1.0) * s
    warmth = tuple(1.0 + (c - 1.0) * s for c in p.warmth)
    max_value = min(0.995, p.max_value + 0.006 * min(s, 2.0))
    return GradeProfile(
        name=p.name,
        lift=float(p.lift * brightness_s),
        gamma=gamma,
        saturation=float(sat),
        vibrance=float(p.vibrance * chroma_s),
        contrast=float(contrast),
        warmth=warmth,  # type: ignore[arg-type]
        green_warm=float(p.green_warm * s),
        cyan_clean=float(p.cyan_clean * s),
        max_value=float(max_value),
    )


def soft_grade_rgb(rgb: np.ndarray, alpha: np.ndarray, profile: GradeProfile) -> np.ndarray:
    """Return graded RGB in 0..1, alpha unchanged. rgb shape HxWx3."""
    out = rgb.copy()
    mask = alpha > 0.01
    if not np.any(mask):
        return out

    pix = out[mask]
    pix_original = pix.copy()
    sat_original = saturation_estimate(pix_original)
    y0 = luminance(pix)

    # Не трогаем почти чёрные контуры и почти белые блики так же сильно, как середину.
    shadow_gate = smoothstep(0.035, 0.155, y0).astype(np.float32)
    highlight_gate = (1.0 - smoothstep(0.700, 0.985, y0)).astype(np.float32)
    mid_weight = shadow_gate * (0.30 + 0.70 * highlight_gate)
    mid_weight = np.clip(mid_weight, 0.0, 1.0)

    # Soft gamma, mixed by midtone weight. This brightens texture body but keeps pixel-art edges readable.
    gammaed = np.power(np.clip(pix, 0.0, 1.0), profile.gamma)
    pix = pix * (1.0 - 0.94 * mid_weight[:, None]) + gammaed * (0.94 * mid_weight[:, None])

    # Gentle brightness lift toward white, protected by the same mid/high gates.
    pix = pix + profile.lift * (1.0 - pix) * mid_weight[:, None]

    # Tiny contrast recovery so textures do not become washed out.
    if abs(profile.contrast - 1.0) > 1e-6:
        center = 0.50
        pix = (pix - center) * profile.contrast + center

    pix = np.clip(pix, 0.0, 1.0)

    # Vibrance first: boosts muted colours, does not shove already-saturated greens into neon.
    y1 = luminance(pix)
    sat = saturation_estimate(pix)
    vib_factor = 1.0 + profile.vibrance * (1.0 - np.clip(sat, 0.0, 1.0)) * (0.55 + 0.45 * highlight_gate)
    sat_factor = profile.saturation
    combined = vib_factor * sat_factor
    pix = y1[:, None] + (pix - y1[:, None]) * combined[:, None]

    # Very subtle material warmth/coolness.
    warm = np.array(profile.warmth, dtype=np.float32)
    if np.max(np.abs(warm - 1.0)) > 1e-6:
        before = luminance(pix)
        warmed = pix * warm[None, :]
        # Mostly keep the hue shift, partly preserve luminance to avoid accidental exposure jumps.
        after = np.maximum(luminance(warmed), 1e-6)
        warmed *= (before / after)[:, None] ** 0.22
        pix = warmed

    # Showcase-like sunny yellow-green, only on green pixels and only softly.
    if profile.green_warm > 0:
        r, g, b = pix[:, 0], pix[:, 1], pix[:, 2]
        sat2 = saturation_estimate(pix)
        green_mask = ((g > r * 1.02) & (g > b * 1.05) & (sat2 > 0.15)).astype(np.float32)
        amt = profile.green_warm * green_mask * mid_weight
        pix[:, 0] = pix[:, 0] + amt * (1.0 - pix[:, 0])
        pix[:, 1] = pix[:, 1] + amt * 0.20 * (1.0 - pix[:, 1])
        pix[:, 2] = pix[:, 2] - amt * 0.32 * pix[:, 2]

    # Cleaner cyan for water/sky without turning stone blue.
    if profile.cyan_clean > 0:
        r, g, b = pix[:, 0], pix[:, 1], pix[:, 2]
        sat3 = saturation_estimate(pix)
        cyan_mask = ((b > r * 1.04) & (g > r * 0.86) & (sat3 > 0.10)).astype(np.float32)
        amt = profile.cyan_clean * cyan_mask * mid_weight
        pix[:, 1] = pix[:, 1] + amt * 0.45 * (1.0 - pix[:, 1])
        pix[:, 2] = pix[:, 2] + amt * 0.55 * (1.0 - pix[:, 2])
        pix[:, 0] = pix[:, 0] - amt * 0.18 * pix[:, 0]


    # Restore lost chroma after brightness lift. Brightening toward white can wash textures out;
    # this keeps grass/wood/items vivid while still being gentle on stone and near-gray pixels.
    restore = float(np.clip(profile.vibrance * 18.0 + max(profile.saturation - 1.0, 0.0) * 10.0, 0.0, 1.0))
    if restore > 1e-6:
        sat_now = saturation_estimate(pix)
        colourful = (sat_original > 0.10).astype(np.float32)
        target_sat = np.minimum(0.94, sat_original * (1.0 + max(profile.saturation - 1.0, 0.0) * 1.35 + profile.vibrance * 0.28))
        ratio = np.clip(target_sat / np.maximum(sat_now, 1e-6), 1.0, 1.60)
        factor = 1.0 + (ratio - 1.0) * restore * colourful * mid_weight
        y_restore = luminance(pix)
        pix = y_restore[:, None] + (pix - y_restore[:, None]) * factor[:, None]

    # Soft shoulder: keep whites and light UIs/particles from clipping harshly.
    mv = profile.max_value
    over = pix > mv
    pix = np.where(over, mv + (pix - mv) * 0.28, pix)
    pix = np.clip(pix, 0.0, 1.0)

    out[mask] = pix
    return out


def patch_png(path: Path, rel: Path, strength: float, dry_run: bool = False) -> Tuple[bool, str, Dict[str, float]]:
    """Patch a single PNG. Returns (processed, profile/reason, stats)."""
    reason = should_skip_png(rel)
    if reason:
        return False, reason, {}

    try:
        with Image.open(path) as img:
            original_mode = img.mode
            info = dict(img.info)
            rgba_img = img.convert("RGBA")
            arr_u8 = np.array(rgba_img, dtype=np.uint8)
    except Exception as exc:
        return False, f"open_error:{type(exc).__name__}", {}

    alpha = arr_u8[..., 3].astype(np.float32) / 255.0
    visible = alpha > 0.01
    if not np.any(visible):
        return False, "fully_transparent", {}

    profile_name = classify_texture(rel, arr_u8, visible)
    profile = effective_profile(profile_name, strength)

    rgb = arr_u8[..., :3].astype(np.float32) / 255.0
    old_luma = float(np.mean(luminance(rgb[visible])))
    old_sat = float(np.mean(saturation_estimate(rgb[visible])))

    graded_rgb = soft_grade_rgb(rgb, alpha, profile)
    new_luma = float(np.mean(luminance(graded_rgb[visible])))
    new_sat = float(np.mean(saturation_estimate(graded_rgb[visible])))

    if dry_run:
        return True, profile_name, {
            "old_luma": old_luma, "new_luma": new_luma,
            "old_sat": old_sat, "new_sat": new_sat,
        }

    out_u8 = arr_u8.copy()
    out_u8[..., :3] = np.rint(graded_rgb * 255.0).astype(np.uint8)

    out_img = Image.fromarray(out_u8, mode="RGBA")
    save_kwargs = {"optimize": True}
    if "icc_profile" in info:
        save_kwargs["icc_profile"] = info["icc_profile"]

    # Drop alpha for original RGB/L/P textures only if the result is fully opaque.
    # Minecraft is fine with RGBA, but this keeps ordinary opaque textures a bit cleaner.
    if original_mode in {"RGB", "L", "P"} and np.all(out_u8[..., 3] == 255):
        out_img = out_img.convert("RGB")

    try:
        out_img.save(path, format="PNG", **save_kwargs)
    except Exception as exc:
        return False, f"save_error:{type(exc).__name__}", {}

    return True, profile_name, {
        "old_luma": old_luma, "new_luma": new_luma,
        "old_sat": old_sat, "new_sat": new_sat,
    }


def is_pack_root(path: Path) -> bool:
    return path.is_dir() and (path / "pack.mcmeta").exists() and (path / "assets").is_dir()


def auto_find_pack_root(base: Path) -> Path:
    base = base.resolve()
    if is_pack_root(base):
        return base

    candidates = [p for p in base.iterdir() if is_pack_root(p)]
    # Ignore previous outputs if the script is re-run in the same folder.
    candidates = [p for p in candidates if not p.name.endswith("__bright") and not p.name.endswith("__brighter")]

    if len(candidates) == 1:
        return candidates[0].resolve()

    if not candidates:
        raise SystemExit(
            "Не нашёл распакованный resource pack рядом со скриптом. "
            "Положи рядом папку с pack.mcmeta и assets/ или укажи путь: "
            "python brightpack_colorgrade.py \"Pack Folder\""
        )

    names = "\n".join(f"  - {p.name}" for p in candidates)
    raise SystemExit(
        "Нашёл несколько resource pack папок, выбери одну явно:\n"
        f"{names}\n\nПример: python brightpack_colorgrade.py \"{candidates[0].name}\""
    )


def safe_output_path(src: Path, out_arg: Optional[str]) -> Path:
    if out_arg:
        out = Path(out_arg).expanduser()
        if not out.is_absolute():
            out = (Path.cwd() / out).resolve()
        return out
    return src.with_name(f"{src.name}__bright")


def path_is_inside(child: Path, parent: Path) -> bool:
    try:
        child.resolve().relative_to(parent.resolve())
        return True
    except ValueError:
        return False


def copy_resource_pack(src: Path, dst: Path, force: bool) -> None:
    src = src.resolve()
    dst = dst.resolve()

    if dst == src or path_is_inside(dst, src):
        raise SystemExit("Output папка не должна быть внутри исходного resource pack'а.")

    if dst.exists():
        if force:
            shutil.rmtree(dst)
        else:
            raise SystemExit(f"Папка уже существует: {dst}\nДобавь --force, чтобы перезаписать её.")

    ignore = shutil.ignore_patterns(
        "__MACOSX", ".DS_Store", "Thumbs.db",
        "patch_report.json", "patch_report.txt",
    )
    shutil.copytree(src, dst, symlinks=False, ignore=ignore)


def iter_pngs(root: Path) -> Iterable[Path]:
    # os.walk is faster and lets us avoid common junk dirs.
    skip_dirs = {".git", ".svn", "__macosx", "node_modules"}
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d.lower() not in skip_dirs]
        for filename in filenames:
            if filename.lower().endswith(".png"):
                yield Path(dirpath) / filename


def write_report(out_dir: Path, report: Dict[str, object]) -> None:
    json_path = out_dir / "patch_report.json"
    txt_path = out_dir / "patch_report.txt"

    json_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")

    profiles = report.get("profiles", {}) or {}
    skipped = report.get("skipped", {}) or {}
    errors = report.get("errors", []) or []

    lines = [
        "BrightPack Colorgrade report",
        "============================",
        f"Source: {report.get('source')}",
        f"Output: {report.get('output')}",
        f"Strength: {report.get('strength')}",
        f"Processed PNG: {report.get('processed')}",
        f"Skipped PNG: {report.get('skipped_total')}",
        f"Average luma delta: {report.get('avg_luma_delta')}",
        f"Average saturation delta: {report.get('avg_sat_delta')}",
        "",
        "Profiles:",
    ]
    for key, value in sorted(profiles.items(), key=lambda kv: (-kv[1], kv[0])):
        lines.append(f"  {key}: {value}")
    lines.append("")
    lines.append("Skipped reasons:")
    for key, value in sorted(skipped.items(), key=lambda kv: (-kv[1], kv[0])):
        lines.append(f"  {key}: {value}")
    if errors:
        lines.append("")
        lines.append("Errors:")
        for item in errors[:100]:
            lines.append(f"  {item}")
        if len(errors) > 100:
            lines.append(f"  ... and {len(errors) - 100} more")
    txt_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def zip_folder(folder: Path, zip_path: Optional[Path] = None) -> Path:
    folder = folder.resolve()
    if zip_path is None:
        zip_path = folder.with_suffix(".zip")
    else:
        zip_path = zip_path.resolve()

    if zip_path.exists():
        zip_path.unlink()

    with zipfile.ZipFile(zip_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        for file in folder.rglob("*"):
            if file.is_file():
                zf.write(file, file.relative_to(folder).as_posix())
    return zip_path


def parse_args(argv: Optional[Sequence[str]] = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Мягко осветляет resource pack, не трогая entity/mobs/CEM/Fresh Animations paths.",
        formatter_class=argparse.ArgumentDefaultsHelpFormatter,
    )
    parser.add_argument("input", nargs="?", help="Папка распакованного resource pack. Если не указана — авто-поиск рядом со скриптом.")
    parser.add_argument("-o", "--output", help="Куда положить готовую папку. По умолчанию: <pack>__bright рядом с исходником.")
    parser.add_argument("--strength", type=float, default=DEFAULT_STRENGTH, help="Сила цветокора: 0.65 очень мягко, 1.0 прежний мягкий режим, 1.35 по умолчанию, 1.5 ярче, 2.0 максимум.")
    parser.add_argument("--force", action="store_true", help="Перезаписать output папку, если она уже есть.")
    parser.add_argument("--dry-run", action="store_true", help="Ничего не копировать/патчить; только показать, что было бы обработано.")
    parser.add_argument("--zip", action="store_true", help="После патча собрать готовый .zip resource pack рядом с output папкой.")
    parser.add_argument("--limit", type=int, default=0, help="Для тестов: обработать максимум N PNG. 0 = без лимита.")
    return parser.parse_args(argv)


def main(argv: Optional[Sequence[str]] = None) -> int:
    args = parse_args(argv)

    if args.strength < 0:
        raise SystemExit("--strength не может быть отрицательным.")
    if args.strength > 2.0:
        print("[!] --strength выше 2.0 будет ограничен до 2.0 внутри цветокора.", file=sys.stderr)

    cwd = Path.cwd()
    if args.input:
        src = Path(args.input).expanduser()
        if not src.is_absolute():
            src = (cwd / src).resolve()
        if not is_pack_root(src):
            raise SystemExit(f"Это не похоже на resource pack root: {src}\nНужны pack.mcmeta и assets/.")
    else:
        src = auto_find_pack_root(cwd)

    out_dir = safe_output_path(src, args.output)

    if args.dry_run:
        work_root = src
        print(f"[dry-run] Source: {src}")
    else:
        print(f"Copy: {src} -> {out_dir}")
        copy_resource_pack(src, out_dir, force=args.force)
        work_root = out_dir

    processed = 0
    skipped_total = 0
    profile_counts: Counter[str] = Counter()
    skip_counts: Counter[str] = Counter()
    errors: List[str] = []
    luma_deltas: List[float] = []
    sat_deltas: List[float] = []

    pngs = list(iter_pngs(work_root))
    total = len(pngs)
    print(f"PNG found: {total}")

    for idx, path in enumerate(pngs, start=1):
        rel = path.relative_to(work_root)
        did, label, stats = patch_png(path, rel, args.strength, dry_run=args.dry_run)

        if did:
            processed += 1
            profile_counts[label] += 1
            if stats:
                luma_deltas.append(stats["new_luma"] - stats["old_luma"])
                sat_deltas.append(stats["new_sat"] - stats["old_sat"])
        else:
            skipped_total += 1
            skip_counts[label] += 1
            if label.startswith("open_error") or label.startswith("save_error"):
                errors.append(f"{rel.as_posix()}: {label}")

        if idx % 250 == 0 or idx == total:
            print(f"  {idx}/{total} | processed={processed} skipped={skipped_total}")

        if args.limit and processed >= args.limit:
            print(f"[limit] Stopped after {processed} processed PNG.")
            break

    report: Dict[str, object] = {
        "source": str(src),
        "output": str(out_dir if not args.dry_run else src),
        "strength": args.strength,
        "dry_run": bool(args.dry_run),
        "processed": processed,
        "skipped_total": skipped_total,
        "profiles": dict(profile_counts),
        "skipped": dict(skip_counts),
        "errors": errors,
        "avg_luma_delta": round(float(np.mean(luma_deltas)), 6) if luma_deltas else 0.0,
        "avg_sat_delta": round(float(np.mean(sat_deltas)), 6) if sat_deltas else 0.0,
        "profile_settings": {name: asdict(profile) for name, profile in PROFILES.items()},
    }

    if not args.dry_run:
        write_report(out_dir, report)
        print(f"Report: {out_dir / 'patch_report.txt'}")
        if args.zip:
            zip_path = zip_folder(out_dir)
            print(f"ZIP: {zip_path}")
        print(f"Done: {out_dir}")
    else:
        print(json.dumps(report, ensure_ascii=False, indent=2))

    return 0


if __name__ == "__main__":
    raise SystemExit(main())

