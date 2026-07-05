#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
SaturatePack Colorgrade

Увеличивает насыщенность (сатурацию) PNG-текстур распакованного Minecraft resource pack'а, 
не трогая мобов/Entity/CEM и шейдерные карты.
Отлично подходит для паков, которые уже были осветлены.

Зависимости:
    pip install pillow numpy

Быстрый запуск (добавит +20% насыщенности):
    python saturate_pack.py

Настроить силу (например, +40%):
    python saturate_pack.py --saturation 1.4
"""

from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import sys
import zipfile
from collections import Counter
from pathlib import Path
from typing import Dict, Iterable, List, Optional, Sequence, Tuple

try:
    import numpy as np
    from PIL import Image
except Exception as exc:
    print("Не хватает зависимостей. Установи их так: pip install pillow numpy", file=sys.stderr)
    raise

# Базовое значение насыщенности (1.2 = +20%)
DEFAULT_SATURATION = 1.2

# Исключения (не трогаем мобов, интерфейс, шрифты и т.д.)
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

# Исключения для шейдеров (нормали, блики нельзя сатурировать)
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

def normalize_rel(path: Path) -> str:
    return path.as_posix().replace("\\", "/").lower()

def should_skip_png(rel: Path) -> Optional[str]:
    p = "/" + normalize_rel(rel)
    name = rel.name.lower()
    stem = rel.stem.lower()

    if not name.endswith(".png"):
        return "not_png"

    for bad in ALWAYS_SKIP_SUBSTRINGS:
        if bad in p:
            return f"protected_path:{bad.strip('/')}"

    if "/textures/colormap/" not in p and "/optifine/colormap/" not in p:
        if any(s in stem for s in PBR_NAME_SUBSTRINGS):
            return "pbr_or_emissive_name"
        if PBR_SUFFIX_RE.search(stem):
            return "pbr_or_emissive_suffix"

    return None

def boost_saturation(rgb: np.ndarray, alpha: np.ndarray, saturation_multiplier: float) -> np.ndarray:
    """Увеличивает насыщенность цвета, используя стандартную формулу luma."""
    out = rgb.copy()
    mask = alpha > 0.01
    if not np.any(mask):
        return out

    pix = out[mask]
    
    # Считаем яркость (luma) каждого пикселя по стандарту sRGB
    luma = pix[..., 0] * 0.2126 + pix[..., 1] * 0.7152 + pix[..., 2] * 0.0722
    
    # Линейно отдаляем цвет от серого (luma). 
    # multiplier > 1 = больше цвета, multiplier < 1 = ближе к ЧБ.
    pix = luma[..., None] + (pix - luma[..., None]) * saturation_multiplier
    
    # Обрезаем значения, чтобы не вылезти за пределы 0-1
    pix = np.clip(pix, 0.0, 1.0)
    
    out[mask] = pix
    return out

def patch_png(path: Path, rel: Path, saturation_multiplier: float) -> Tuple[bool, str]:
    reason = should_skip_png(rel)
    if reason:
        return False, reason

    try:
        with Image.open(path) as img:
            original_mode = img.mode
            info = dict(img.info)
            rgba_img = img.convert("RGBA")
            arr_u8 = np.array(rgba_img, dtype=np.uint8)
    except Exception as exc:
        return False, f"open_error:{type(exc).__name__}"

    alpha = arr_u8[..., 3].astype(np.float32) / 255.0
    visible = alpha > 0.01
    if not np.any(visible):
        return False, "fully_transparent"

    rgb = arr_u8[..., :3].astype(np.float32) / 255.0
    graded_rgb = boost_saturation(rgb, alpha, saturation_multiplier)

    out_u8 = arr_u8.copy()
    out_u8[..., :3] = np.rint(graded_rgb * 255.0).astype(np.uint8)

    out_img = Image.fromarray(out_u8, mode="RGBA")
    save_kwargs = {"optimize": True}
    if "icc_profile" in info:
        save_kwargs["icc_profile"] = info["icc_profile"]

    if original_mode in {"RGB", "L", "P"} and np.all(out_u8[..., 3] == 255):
        out_img = out_img.convert("RGB")

    try:
        out_img.save(path, format="PNG", **save_kwargs)
    except Exception as exc:
        return False, f"save_error:{type(exc).__name__}"

    return True, "saturated"

def is_pack_root(path: Path) -> bool:
    return path.is_dir() and (path / "pack.mcmeta").exists() and (path / "assets").is_dir()

def auto_find_pack_root(base: Path) -> Path:
    base = base.resolve()
    if is_pack_root(base):
        return base

    candidates = [p for p in base.iterdir() if is_pack_root(p)]
    candidates = [p for p in candidates if not p.name.endswith("__saturated") and not p.name.endswith("__bright")]

    if len(candidates) == 1:
        return candidates[0].resolve()

    if not candidates:
        raise SystemExit(
            "Не нашёл распакованный resource pack рядом со скриптом. "
            "Положи рядом папку с pack.mcmeta и assets/"
        )

    names = "\n".join(f"  - {p.name}" for p in candidates)
    raise SystemExit(f"Нашёл несколько ресурспаков, выбери один явно:\n{names}")

def copy_resource_pack(src: Path, dst: Path, force: bool) -> None:
    src = src.resolve()
    dst = dst.resolve()

    if dst.exists():
        if force:
            shutil.rmtree(dst)
        else:
            raise SystemExit(f"Папка уже существует: {dst}\nДобавь --force, чтобы перезаписать её.")

    ignore = shutil.ignore_patterns("__MACOSX", ".DS_Store", "Thumbs.db")
    shutil.copytree(src, dst, symlinks=False, ignore=ignore)

def iter_pngs(root: Path) -> Iterable[Path]:
    skip_dirs = {".git", ".svn", "__macosx", "node_modules"}
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d.lower() not in skip_dirs]
        for filename in filenames:
            if filename.lower().endswith(".png"):
                yield Path(dirpath) / filename

def zip_folder(folder: Path) -> Path:
    zip_path = folder.with_suffix(".zip")
    if zip_path.exists():
        zip_path.unlink()
    with zipfile.ZipFile(zip_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        for file in folder.rglob("*"):
            if file.is_file():
                zf.write(file, file.relative_to(folder).as_posix())
    return zip_path

def parse_args(argv: Optional[Sequence[str]] = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Увеличивает насыщенность текстур ресурспака.")
    parser.add_argument("input", nargs="?", help="Папка распакованного resource pack.")
    parser.add_argument("--saturation", type=float, default=DEFAULT_SATURATION, help="Сила насыщенности: 1.0 = без изменений, 1.2 = +20%% (по умолчанию), 1.5 = +50%%.")
    parser.add_argument("--force", action="store_true", help="Перезаписать output папку.")
    parser.add_argument("--zip", action="store_true", help="Собрать готовый .zip после работы.")
    return parser.parse_args(argv)

def main(argv: Optional[Sequence[str]] = None) -> int:
    args = parse_args(argv)

    if args.saturation < 0:
        raise SystemExit("--saturation не может быть отрицательным.")

    cwd = Path.cwd()
    src = Path(args.input).resolve() if args.input else auto_find_pack_root(cwd)
    out_dir = src.with_name(f"{src.name}__saturated")

    print(f"Копируем: {src.name} -> {out_dir.name}")
    copy_resource_pack(src, out_dir, force=args.force)
    
    processed = 0
    skipped_total = 0
    skip_counts: Counter[str] = Counter()

    pngs = list(iter_pngs(out_dir))
    total = len(pngs)
    print(f"Найдено PNG: {total}")
    print(f"Применяем насыщенность x{args.saturation}...")

    for idx, path in enumerate(pngs, start=1):
        rel = path.relative_to(out_dir)
        did, label = patch_png(path, rel, args.saturation)

        if did:
            processed += 1
        else:
            skipped_total += 1
            skip_counts[label] += 1

        if idx % 500 == 0 or idx == total:
            print(f"  {idx}/{total} | обработано={processed} пропущено={skipped_total}")

    print("\nГотово!")
    print(f"Обработано файлов: {processed}")
    print(f"Пропущено (интерфейсы, мобы, шейдеры): {skipped_total}")
    print(f"Результат сохранен в: {out_dir}")
    
    if args.zip:
        print("Собираем ZIP архив...")
        zip_path = zip_folder(out_dir)
        print(f"Архив готов: {zip_path}")

    return 0

if __name__ == "__main__":
    raise SystemExit(main())