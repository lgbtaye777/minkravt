import json
import os
import re
import shutil
import urllib.request
import zipfile
from datetime import datetime
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parent
SOURCE_GLOB = "deep.origins.overlays*reworked_beta2_1.20.2-26.1.2"
WHIMSCAPE_BLOCKS = ROOT / "Whimscape" / "assets" / "minecraft" / "textures" / "block"
BASE_TEXTURES = ROOT / "deep_origins_basetextures"
OUTPUT_DIR = ROOT / "WS_CTM"
JUNK_DIR = ROOT / "junk"
VERSION_DIRS = ("1.21", "1.21.4")
EXCLUDED_SOURCE_DIRS = {"1.21.5"}
MC_VERSION = "1.21.1"
MOJANG_VERSION_MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
EXTEND_TARGETS = os.environ.get("WS_CTM_EXTEND_TARGETS") == "1"

PACK_MCMETA = {
    "pack": {
        "description": "\u00a79Vimscape CTM \u00a78| \u00a79Requires Fusion \u00a7b1.2.11+",
        "pack_format": 75,
        "supported_formats": [18, 84],
        "min_format": 18,
        "max_format": 84,
    },
    "overlays": {
        "entries": [
            {
                "directory": "1.21",
                "formats": {"min_inclusive": 34, "max_inclusive": 84},
                "min_format": 34,
                "max_format": 84,
            },
            {
                "directory": "1.21.4",
                "formats": {"min_inclusive": 46, "max_inclusive": 84},
                "min_format": 46,
                "max_format": 84,
            },
        ]
    },
    "fusion": {"min_version": "1.2.11"},
}

TEXTURE_MAP = {
    "grass_block_surface_top.png": "grass_block_top.png",
    "grass_block_surface_side.png": "grass_block_side_overlay.png",
    "grass_podzol_base_side.png": "grass_block_side.png",
    "snow_block.png": "snow.png",
    "snow.png": "snow.png",
    "basalt_side_left.png": "basalt_side.png",
    "basalt_side_right.png": "basalt_side.png",
    "basalt_side_up.png": "basalt_side.png",
    "blackstone_side.png": "blackstone.png",
    "deepslate_side_left.png": "deepslate.png",
    "deepslate_side_right.png": "deepslate.png",
    "deepslate_side_up.png": "deepslate.png",
    "dirt_path.png": "dirt_path_side.png",
    "sandstone_side.png": "sandstone.png",
    "sandstone_side_connected.png": "sandstone.png",
    "red_sandstone_side.png": "red_sandstone.png",
    "red_sandstone_side_connected.png": "red_sandstone.png",
    "crimson_nylium_surface_top.png": "crimson_nylium.png",
    "crimson_nylium_surface_side.png": "crimson_nylium_side.png",
    "warped_nylium_surface_top.png": "warped_nylium.png",
    "warped_nylium_surface_side.png": "warped_nylium_side.png",
    "podzol_surface_top.png": "podzol_top.png",
    "podzol_surface_side.png": "podzol_side.png",
    "mycelium_surface_top.png": "mycelium_top.png",
    "mycelium_surface_side.png": "mycelium_side.png",
    "mycelium_base_side.png": "mycelium_side.png",
    "nylium_base_side.png": "netherrack.png",
    "moss_carpet.png": "moss_block.png",
    "pale_moss_carpet.png": "pale_moss_block.png",
}

GRASS_TINTED = {
    "grass_block_surface_top.png",
    "grass_block_surface_side.png",
    "grass_podzol_base_side.png",
}

TARGET_GROUPS = {
    "dirt": ("dirt", "coarse_dirt", "rooted_dirt"),
    "grass_block": ("grass_block",),
    "sand": ("sand", "red_sand"),
    "gravel": ("gravel",),
    "stone": ("stone", "cobblestone", "blackstone", "deepslate"),
    "snow": ("snow_block",),
    "mud": ("mud",),
    "clay": ("clay",),
    "moss": ("moss_block",),
    "podzol": ("podzol",),
    "mycelium": ("mycelium",),
}

VALID_BLOCKS_CACHE = ROOT / f"valid_minecraft_blocks_{MC_VERSION}.txt"


def find_source() -> Path:
    matches = [p for p in ROOT.glob(SOURCE_GLOB) if p.is_dir()]
    if not matches:
        raise FileNotFoundError(f"Cannot find source pack matching {SOURCE_GLOB}")
    return matches[0]


def ensure_inside_root(path: Path) -> Path:
    resolved = path.resolve()
    try:
        resolved.relative_to(ROOT)
    except ValueError as exc:
        raise RuntimeError(f"Refusing to mutate outside workspace: {resolved}") from exc
    return resolved


def copy_tree_contents(src: Path, dst: Path, exclude_root_dirs=None) -> None:
    exclude_root_dirs = exclude_root_dirs or set()
    dst.mkdir(parents=True, exist_ok=True)
    for item in src.iterdir():
        if item.is_dir() and item.name in exclude_root_dirs:
            continue
        target = dst / item.name
        if item.is_dir():
            shutil.copytree(item, target, dirs_exist_ok=True)
        else:
            shutil.copy2(item, target)


def parse_properties(path: Path) -> dict:
    data = {}
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, _, value = line.partition("=")
        data[key.strip()] = value.strip()
    return data


def normalize_block_token(token: str) -> str | None:
    token = token.strip()
    if not token or token.startswith("<") or "/" in token or "=" in token:
        return None
    token = token.removeprefix("minecraft:")
    if ":" in token:
        token = token.split(":", 1)[0]
    if not re.match(r"^[a-z0-9_]+$", token):
        return None
    return token


def download_json(url: str) -> dict:
    with urllib.request.urlopen(url, timeout=30) as response:
        return json.loads(response.read().decode("utf-8"))


def build_valid_block_cache() -> set[str]:
    manifest = download_json(MOJANG_VERSION_MANIFEST)
    version_url = None
    for entry in manifest.get("versions", []):
        if entry.get("id") == MC_VERSION:
            version_url = entry.get("url")
            break
    if not version_url:
        raise RuntimeError(f"Could not find Minecraft {MC_VERSION} in Mojang version manifest")

    version_data = download_json(version_url)
    client_url = version_data["downloads"]["client"]["url"]
    with urllib.request.urlopen(client_url, timeout=120) as response:
        jar_bytes = response.read()

    blocks = set()
    from io import BytesIO

    with zipfile.ZipFile(BytesIO(jar_bytes)) as jar:
        for name in jar.namelist():
            if name.startswith("assets/minecraft/blockstates/") and name.endswith(".json"):
                blocks.add(Path(name).stem)

    if not blocks:
        raise RuntimeError(f"Could not extract blockstates from Minecraft {MC_VERSION} client jar")
    VALID_BLOCKS_CACHE.write_text("\n".join(sorted(blocks)) + "\n", encoding="utf-8")
    return blocks


def load_valid_blocks() -> set[str]:
    if VALID_BLOCKS_CACHE.exists():
        return {
            line.strip()
            for line in VALID_BLOCKS_CACHE.read_text(encoding="utf-8").splitlines()
            if line.strip()
        }
    return build_valid_block_cache()


def collect_targets_from_optifine_root(old_overlay_root: Path) -> dict[str, list[str]]:
    folder_to_group = {}
    for group, folders in TARGET_GROUPS.items():
        for folder in folders:
            folder_to_group[folder] = group

    collected = {name: [] for name in TARGET_GROUPS}
    for folder, group in folder_to_group.items():
        overlay_dir = old_overlay_root / folder
        if not overlay_dir.is_dir():
            continue
        for prop_path in overlay_dir.glob("*.properties"):
            prop = parse_properties(prop_path)
            for token in prop.get("matchBlocks", "").split():
                normalized = normalize_block_token(token)
                if normalized:
                    collected[group].append(normalized)

    return {key: dedupe(values) for key, values in collected.items()}


def collect_old_targets() -> dict[str, list[str]]:
    candidates = [OUTPUT_DIR]
    if JUNK_DIR.is_dir():
        backups = sorted(
            (p for p in JUNK_DIR.glob("WS_CTM_backup_*") if p.is_dir()),
            key=lambda p: p.stat().st_mtime,
            reverse=True,
        )
        candidates.extend(backups)

    for root in candidates:
        old_overlay_root = root / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays"
        if old_overlay_root.is_dir():
            targets = collect_targets_from_optifine_root(old_overlay_root)
            if any(targets.values()):
                return targets

    return {name: [] for name in TARGET_GROUPS}


def dedupe(values):
    seen = set()
    result = []
    for value in values:
        if isinstance(value, (dict, list)):
            marker = json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(",", ":"))
        else:
            marker = value
        if marker not in seen:
            seen.add(marker)
            result.append(value)
    return result


def backup_output() -> Path | None:
    if not OUTPUT_DIR.exists():
        return None
    JUNK_DIR.mkdir(exist_ok=True)
    stamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup = JUNK_DIR / f"WS_CTM_backup_{stamp}"
    shutil.copytree(OUTPUT_DIR, backup)
    return backup


def reset_output() -> None:
    ensure_inside_root(OUTPUT_DIR)
    if OUTPUT_DIR.exists():
        shutil.rmtree(OUTPUT_DIR)
    OUTPUT_DIR.mkdir(parents=True)


def find_base_texture(name: str) -> Path | None:
    for root in (WHIMSCAPE_BLOCKS, BASE_TEXTURES):
        candidate = root / name
        if candidate.exists():
            return candidate
    return None


def tile_to_size(img: Image.Image, size: tuple[int, int]) -> Image.Image:
    src = img.convert("RGBA")
    target_w, target_h = size
    out = Image.new("RGBA", size)
    for y in range(0, target_h, src.height):
        for x in range(0, target_w, src.width):
            out.paste(src, (x, y))
    return out


def fill_transparent_rgb(img: Image.Image) -> Image.Image:
    rgba = img.convert("RGBA")
    if hasattr(rgba, "get_flattened_data"):
        pixels = list(rgba.get_flattened_data())
    else:
        pixels = list(rgba.getdata())
    visible = [pixel for pixel in pixels if pixel[3] > 0]
    if not visible:
        return rgba
    fill = tuple(round(sum(pixel[i] for pixel in visible) / len(visible)) for i in range(3))
    fixed = [
        pixel if pixel[3] > 0 else (fill[0], fill[1], fill[2], 0)
        for pixel in pixels
    ]
    rgba.putdata(fixed)
    return rgba


def compose_texture(source_path: Path, base_path: Path, grayscale: bool) -> None:
    source = Image.open(source_path).convert("RGBA")
    base = fill_transparent_rgb(tile_to_size(Image.open(base_path), source.size))
    alpha = source.getchannel("A")

    if grayscale:
        gray = base.convert("L")
        out = Image.merge("RGBA", (gray, gray, gray, alpha))
    else:
        out = Image.new("RGBA", source.size)
        out.paste(base.convert("RGB"))
        out.putalpha(alpha)

    out.save(source_path)


def regenerate_textures() -> tuple[list[str], list[str]]:
    warnings = []
    changed = []
    texture_dirs = []
    for prefix in [OUTPUT_DIR, *(OUTPUT_DIR / version for version in VERSION_DIRS)]:
        texture_root = prefix / "assets" / "minecraft" / "textures" / "block"
        texture_dirs.extend([texture_root / "overlay", texture_root / "connect"])

    for texture_dir in texture_dirs:
        if not texture_dir.is_dir():
            continue
        for png_path in sorted(texture_dir.glob("*.png")):
            mapped_name = TEXTURE_MAP.get(png_path.name, png_path.name)
            base_path = find_base_texture(mapped_name)
            if not base_path:
                warnings.append(f"No Vimscape counterpart for {png_path.relative_to(OUTPUT_DIR)}; kept Deep Origins texture")
                continue
            compose_texture(
                png_path,
                base_path,
                grayscale=png_path.name in GRASS_TINTED,
            )
            changed.append(str(png_path.relative_to(OUTPUT_DIR)))

    return changed, warnings


def write_pack_mcmeta() -> None:
    (OUTPUT_DIR / "pack.mcmeta").write_text(
        json.dumps(PACK_MCMETA, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )


def filter_targets_for_version(targets: list, valid_blocks: set[str]) -> list:
    filtered = []
    for target in targets:
        if isinstance(target, str):
            block_id = target.removeprefix("minecraft:")
            if ":" in block_id:
                filtered.append(target)
                continue
            if block_id not in valid_blocks:
                continue
        filtered.append(target)
    return dedupe(filtered)


def append_targets_to_modifier(path: Path, old_targets: dict[str, list[str]], valid_blocks: set[str]) -> bool:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except json.JSONDecodeError:
        return False
    if not isinstance(data, dict) or not isinstance(data.get("targets"), list):
        return False

    before = data["targets"]
    data["targets"] = filter_targets_for_version(data["targets"], valid_blocks)

    append_values = data.get("append", [])
    if not isinstance(append_values, list):
        if data["targets"] != before:
            path.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
            return True
        return False

    append_text = " ".join(str(value) for value in append_values)
    groups = []
    for group in TARGET_GROUPS:
        if group in append_text:
            groups.append(group)
    if "snow_block_powder_snow" in append_text or "connect/snow" in append_text:
        groups.append("snow")
    if "grass_block_surface" in append_text:
        groups.append("grass_block")
    if not groups:
        if data["targets"] != before:
            path.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
            return True
        return False

    extra = []
    for group in dedupe(groups):
        extra.extend(old_targets.get(group, []))
    if not extra:
        return data["targets"] != before

    merged = filter_targets_for_version([*data["targets"], *extra], valid_blocks)
    if merged == data["targets"]:
        return False

    data["targets"] = merged
    path.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    return True


def extend_model_modifier_targets(old_targets: dict[str, list[str]], valid_blocks: set[str]) -> int:
    count = 0
    modifier_roots = []
    for prefix in [OUTPUT_DIR, *(OUTPUT_DIR / version for version in VERSION_DIRS)]:
        modifier_roots.append(prefix / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks")

    for root in modifier_roots:
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.json")):
            if append_targets_to_modifier(path, old_targets, valid_blocks):
                count += 1
    return count


def validate_json_files() -> list[str]:
    errors = []
    for path in sorted(OUTPUT_DIR.rglob("*.json")):
        try:
            json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            errors.append(f"{path.relative_to(OUTPUT_DIR)}: {exc}")
    return errors


def collect_available_textures() -> set[str]:
    available = set()
    search_roots = [OUTPUT_DIR, *(OUTPUT_DIR / version for version in VERSION_DIRS)]
    for root in search_roots:
        texture_root = root / "assets" / "minecraft" / "textures"
        if not texture_root.is_dir():
            continue
        for path in texture_root.rglob("*.png"):
            rel = path.relative_to(texture_root).with_suffix("").as_posix()
            available.add(rel)
            available.add(f"minecraft:{rel}")
    return available


def validate_model_texture_references() -> list[str]:
    missing = []
    available = collect_available_textures()
    model_roots = []
    for prefix in [OUTPUT_DIR, *(OUTPUT_DIR / version for version in VERSION_DIRS)]:
        model_roots.append(prefix / "assets" / "minecraft" / "models")

    def walk(value):
        if isinstance(value, dict):
            for item in value.values():
                yield from walk(item)
        elif isinstance(value, list):
            for item in value:
                yield from walk(item)
        elif isinstance(value, str):
            yield value

    for root in model_roots:
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.json")):
            try:
                data = json.loads(path.read_text(encoding="utf-8"))
            except json.JSONDecodeError:
                continue
            for value in walk(data.get("textures", {})):
                if value.startswith("#"):
                    continue
                texture = value.removeprefix("minecraft:")
                if not (texture.startswith("block/overlay/") or texture.startswith("block/connect/")):
                    continue
                if texture not in available and f"minecraft:{texture}" not in available:
                    missing.append(f"{path.relative_to(OUTPUT_DIR)} -> {value}")
    return missing


def validate_modifier_targets(valid_blocks: set[str]) -> list[str]:
    invalid = []
    modifier_roots = [
        OUTPUT_DIR / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
        OUTPUT_DIR / "1.21" / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
    ]
    for root in modifier_roots:
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.json")):
            try:
                data = json.loads(path.read_text(encoding="utf-8"))
            except json.JSONDecodeError:
                continue
            targets = data.get("targets", [])
            if not isinstance(targets, list):
                continue
            for target in targets:
                if not isinstance(target, str):
                    continue
                block_id = target.removeprefix("minecraft:")
                if ":" in block_id:
                    continue
                if block_id not in valid_blocks:
                    invalid.append(f"{path.relative_to(OUTPUT_DIR)} -> {target}")
    return invalid


def assert_expected_output() -> list[str]:
    errors = []
    if not (OUTPUT_DIR / "assets" / "minecraft" / "fusion").is_dir():
        errors.append("Missing assets/minecraft/fusion")
    if (OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm").exists():
        errors.append("Unexpected assets/minecraft/optifine/ctm")

    grass_top = OUTPUT_DIR / "assets" / "minecraft" / "textures" / "block" / "overlay" / "grass_block_surface_top.png.mcmeta"
    grass_side = OUTPUT_DIR / "assets" / "minecraft" / "textures" / "block" / "overlay" / "grass_block_surface_side.png.mcmeta"
    snow = OUTPUT_DIR / "assets" / "minecraft" / "textures" / "block" / "overlay" / "snow_block.png.mcmeta"

    for path in (grass_top, grass_side):
        if not path.exists() or '"tinting":"biome_grass"' not in path.read_text(encoding="utf-8"):
            errors.append(f"Missing biome_grass tinting in {path.relative_to(OUTPUT_DIR)}")
    if not snow.exists():
        errors.append("Missing snow_block.png.mcmeta")
    else:
        snow_text = snow.read_text(encoding="utf-8")
        if '"type":"connecting"' not in snow_text or '"render_type":"translucent"' not in snow_text:
            errors.append("snow_block.png.mcmeta does not declare Fusion translucent connecting overlay")
    return errors


def main() -> int:
    source = find_source()
    if not WHIMSCAPE_BLOCKS.is_dir():
        raise FileNotFoundError(f"Missing Vimscape block textures: {WHIMSCAPE_BLOCKS}")

    old_targets = collect_old_targets() if EXTEND_TARGETS else {}
    valid_blocks = load_valid_blocks() if EXTEND_TARGETS else set()
    backup = backup_output()
    reset_output()

    copy_tree_contents(source, OUTPUT_DIR, exclude_root_dirs={*VERSION_DIRS, *EXCLUDED_SOURCE_DIRS})
    for version in VERSION_DIRS:
        copy_tree_contents(source / version, OUTPUT_DIR / version)

    write_pack_mcmeta()
    changed_textures, texture_warnings = regenerate_textures()
    modifier_count = extend_model_modifier_targets(old_targets, valid_blocks) if EXTEND_TARGETS else 0

    json_errors = validate_json_files()
    reference_errors = validate_model_texture_references()
    target_errors = validate_modifier_targets(valid_blocks) if EXTEND_TARGETS else []
    output_errors = assert_expected_output()

    print(f"Source: {source.name}")
    print(f"Backup: {backup.relative_to(ROOT) if backup else '(none)'}")
    print(f"Regenerated textures: {len(changed_textures)}")
    print(f"Target extension: {'enabled' if EXTEND_TARGETS else 'disabled'}")
    if EXTEND_TARGETS:
        print(f"Valid Minecraft {MC_VERSION} blocks: {len(valid_blocks)}")
        print(f"Extended model modifier files: {modifier_count}")
    if texture_warnings:
        print("Warnings:")
        for warning in texture_warnings:
            print(f"  - {warning}")
    if json_errors or reference_errors or target_errors or output_errors:
        print("Validation failed:")
        for error in [*json_errors, *reference_errors, *target_errors, *output_errors]:
            print(f"  - {error}")
        return 1

    print("Validation OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
