import json
import re
import shutil
from datetime import datetime
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parent
SOURCE_DIR = ROOT / "junk" / "Deep-origins-overlays§8_1-3_1-17_1-21-9"
SOURCE_CTM = SOURCE_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays"
WHIMSCAPE_BLOCKS = ROOT / "Whimscape" / "assets" / "minecraft" / "textures" / "block"
WHIMSCAPE_COLORMAP = ROOT / "Whimscape" / "assets" / "minecraft" / "textures" / "colormap"
RESPRITED = ROOT / "resprited"
BASE_TEXTURES = ROOT / "deep_origins_basetextures"
OUTPUT_DIR = ROOT / "WS_CTM"
JUNK_DIR = ROOT / "junk"
BETA2_DIR = ROOT / "deep.origins.overlays§8_reworked_beta2_1.20.2-26.1.2"
VALID_BLOCKS_CACHE = ROOT / "valid_minecraft_blocks_1.21.1.txt"
DIAGNOSTIC_THIN_OVERLAY = True

PACK_MCMETA = {
    "pack": {
        "pack_format": 34,
        "supported_formats": {"min_inclusive": 34, "max_inclusive": 46},
        "description": "§9Vimscape CTM §8| §9Requires Continuity/OptiFine",
    }
}

EXPLICIT_BASES = {
    "grass_block": "grass_block_top.png",
    "snow_block": "snow.png",
    "powder_snow": "powder_snow.png",
    "basalt": "basalt_side.png",
    "blackstone_side": "blackstone.png",
    "deepslate_side_left": "deepslate.png",
    "deepslate_side_right": "deepslate.png",
    "deepslate_side_up": "deepslate.png",
    "dirt_path": "dirt_path_side.png",
    "sandstone": "sandstone.png",
    "red_sandstone": "red_sandstone.png",
    "crimson_nylium": "crimson_nylium.png",
    "warped_nylium": "warped_nylium.png",
    "podzol": "podzol_top.png",
    "mycelium": "mycelium_top.png",
    "moss_carpet": "moss_block.png",
}

CONNECT_ALIASES = {
    "powdered_snow": "powder_snow.png",
    "grass_block": "grass_block_top.png",
    "snow": "snow.png",
}

GRASS_SIDE_TILE_RANGES = (range(20, 37), range(40, 57))

MODEL_TO_CTM_FOLDER = {
    "grass_block_surface": "grass_block",
    "grass_block_surface_top": "grass_block",
    "grass_podzol_base": "grass_block",
    "podzol_surface": "podzol",
    "mycelium_surface": "mycelium",
    "mycelium_base": "mycelium",
    "crimson_nylium_surface": "crimson_nylium",
    "warped_nylium_surface": "warped_nylium",
    "snow_block_powder_snow": "snow_block",
    "snow": "snow",
    "moss_carpet": "moss_carpet",
    "basalt_axis_x": "basalt",
    "basalt_axis_y": "basalt",
    "basalt_axis_z": "basalt",
    "deepslate_axis_x": "deepslate",
    "deepslate_axis_y": "deepslate",
    "deepslate_axis_z": "deepslate",
}


def ensure_workspace_path(path: Path) -> Path:
    resolved = path.resolve()
    try:
        resolved.relative_to(ROOT)
    except ValueError as exc:
        raise RuntimeError(f"Refusing to mutate outside workspace: {resolved}") from exc
    return resolved


def backup_output() -> Path | None:
    if not OUTPUT_DIR.exists():
        return None
    JUNK_DIR.mkdir(exist_ok=True)
    stamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup = JUNK_DIR / f"WS_CTM_continuity_backup_{stamp}"
    shutil.copytree(OUTPUT_DIR, backup)
    return backup


def reset_output() -> None:
    ensure_workspace_path(OUTPUT_DIR)
    if OUTPUT_DIR.exists():
        shutil.rmtree(OUTPUT_DIR)
    OUTPUT_DIR.mkdir(parents=True)


def parse_properties(path: Path | None) -> dict[str, str]:
    if path is None:
        return {}
    data = {}
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, _, value = line.partition("=")
        data[key.strip()] = value.strip()
    return data


def write_properties(path: Path, data: dict[str, str]) -> None:
    path.write_text(
        "\n".join(f"{key}={value}" for key, value in data.items()) + "\n",
        encoding="utf-8",
    )


def expand_tiles(value: str) -> set[int]:
    tiles = set()
    for token in re.split(r"[\s,]+", value.strip()):
        if not token or token.startswith("<"):
            continue
        token = token.removesuffix(".png")
        match = re.match(r"^(\d+)-(\d+)$", token)
        if match:
            start, end = int(match.group(1)), int(match.group(2))
            tiles.update(range(start, end + 1))
        elif token.isdigit():
            tiles.add(int(token))
    return tiles


def dedupe(values: list[str]) -> list[str]:
    seen = set()
    result = []
    for value in values:
        if value not in seen:
            seen.add(value)
            result.append(value)
    return result


def load_valid_blocks() -> set[str]:
    if not VALID_BLOCKS_CACHE.exists():
        return set()
    return {
        line.strip()
        for line in VALID_BLOCKS_CACHE.read_text(encoding="utf-8").splitlines()
        if line.strip()
    }


def normalize_block_target(target) -> str | None:
    if isinstance(target, str):
        block_id = target.removeprefix("minecraft:")
    elif isinstance(target, dict) and isinstance(target.get("block"), str):
        block_id = target["block"].removeprefix("minecraft:")
    else:
        return None
    if ":" in block_id:
        return None
    if not re.match(r"^[a-z0-9_]+$", block_id):
        return None
    return block_id


def tile_property_map(folder: Path) -> dict[int, Path | None]:
    png_tiles = {
        int(path.stem): path
        for path in folder.glob("*.png")
        if path.stem.isdigit()
    }
    properties = sorted(folder.glob("*.properties"))
    if not properties:
        return {tile: None for tile in png_tiles}
    if len(properties) == 1:
        return {tile: properties[0] for tile in png_tiles}

    ranges = []
    for prop_path in properties:
        match = re.match(r"^(\d+)", prop_path.stem)
        start = int(match.group(1)) if match else 0
        tiles = expand_tiles(parse_properties(prop_path).get("tiles", ""))
        ranges.append((start, prop_path, tiles))
    ranges.sort(key=lambda item: item[0])

    mapping = {}
    for tile in png_tiles:
        chosen = None
        for _, prop_path, tiles in ranges:
            if tiles and tile in tiles:
                chosen = prop_path
                break
        if chosen is None:
            before = [item for item in ranges if item[0] <= tile]
            chosen = (before[-1] if before else ranges[0])[1]
        mapping[tile] = chosen
    return mapping


def normalize_texture_name(name: str) -> str:
    name = name.strip().replace("\\", "/").removeprefix("minecraft:block/")
    name = name.rsplit("/", 1)[-1]
    return name if name.endswith(".png") else f"{name}.png"


def base_candidates(rel_folder: str, prop: dict[str, str]) -> list[str]:
    folder_name = Path(rel_folder).name
    candidates = []
    if rel_folder == "grass_block" and prop.get("faces") == "top":
        candidates.append("grass_block_top.png")
    if folder_name in EXPLICIT_BASES:
        candidates.append(EXPLICIT_BASES[folder_name])
    for token in prop.get("connectTiles", "").split():
        alias = CONNECT_ALIASES.get(token)
        candidates.append(alias or normalize_texture_name(token))
    candidates.append(f"{folder_name}.png")
    candidates.append(f"{rel_folder}.png")

    seen = set()
    result = []
    for item in candidates:
        if item and item not in seen:
            seen.add(item)
            result.append(item)
    return result


def find_base_texture(candidates: list[str]) -> Path | None:
    roots = (RESPRITED, WHIMSCAPE_BLOCKS, BASE_TEXTURES)
    for candidate in candidates:
        for root in roots:
            path = root / candidate
            if path.exists():
                return path
    return None


def tile_to_size(img: Image.Image, size: tuple[int, int]) -> Image.Image:
    src = img.convert("RGBA")
    out = Image.new("RGBA", size)
    for y in range(0, size[1], src.height):
        for x in range(0, size[0], src.width):
            out.paste(src, (x, y))
    return out


def compose_tile(mask_path: Path, base_path: Path, out_path: Path) -> None:
    mask = Image.open(mask_path).convert("RGBA")
    base = tile_to_size(Image.open(base_path), mask.size)
    base.putalpha(mask.getchannel("A"))
    out_path.parent.mkdir(parents=True, exist_ok=True)
    base.save(out_path)


def compose_with_alpha_texture(alpha_path: Path, base_path: Path, out_path: Path) -> None:
    alpha_source = Image.open(alpha_path).convert("RGBA")
    base = tile_to_size(Image.open(base_path), alpha_source.size)
    base.putalpha(alpha_source.getchannel("A"))
    out_path.parent.mkdir(parents=True, exist_ok=True)
    base.save(out_path)


def write_diagnostic_overlay_tiles(folder: Path, tiles: range) -> None:
    folder.mkdir(parents=True, exist_ok=True)
    for tile in tiles:
        img = Image.new("RGBA", (16, 16), (255, 0, 0, 232))
        pixels = img.load()
        for y in range(16):
            for x in range(16):
                if (x + y) % 4 == 0:
                    pixels[x, y] = (255, 255, 0, 255)
                elif x in {0, 15} or y in {0, 15}:
                    pixels[x, y] = (255, 0, 255, 255)
        img.save(folder / f"{tile}.png")


def should_skip_tile(rel_folder: str, tile: int, prop_path: Path | None) -> bool:
    if rel_folder != "grass_block":
        return False
    if prop_path and prop_path.name in {"20.properties", "40.properties"}:
        return True
    return any(tile in tile_range for tile_range in GRASS_SIDE_TILE_RANGES)


def copy_sidecar_files(src_folder: Path, out_folder: Path, rel_folder: str) -> None:
    for path in src_folder.iterdir():
        if path.suffix == ".properties":
            if rel_folder == "grass_block" and path.name in {"20.properties", "40.properties"}:
                continue
            shutil.copy2(path, out_folder / path.name)
        elif path.name.endswith(".png.mcmeta"):
            tile = path.name.split(".", 1)[0]
            if rel_folder == "grass_block" and tile.isdigit() and should_skip_tile(rel_folder, int(tile), None):
                continue
            shutil.copy2(path, out_folder / path.name)
        elif path.suffix in {".txt", ".mcmeta"}:
            shutil.copy2(path, out_folder / path.name)


def process_overlay_folder(rel_folder: str) -> tuple[int, list[str]]:
    src_folder = SOURCE_CTM / rel_folder
    out_folder = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / rel_folder
    warnings = []
    mapping = tile_property_map(src_folder)
    if not mapping:
        return 0, warnings

    out_folder.mkdir(parents=True, exist_ok=True)
    count = 0
    prop_cache = {}
    base_cache = {}
    for tile, prop_path in sorted(mapping.items()):
        if should_skip_tile(rel_folder, tile, prop_path):
            continue
        prop = prop_cache.setdefault(prop_path, parse_properties(prop_path))
        base = base_cache.get(prop_path)
        if base is None:
            candidates = base_candidates(rel_folder, prop)
            base = find_base_texture(candidates)
            base_cache[prop_path] = base
        mask_path = src_folder / f"{tile}.png"
        if base is None:
            shutil.copy2(mask_path, out_folder / mask_path.name)
            warnings.append(f"No Vimscape base for {rel_folder}/{tile}.png; kept Deep Origins RGB")
        else:
            compose_tile(mask_path, base, out_folder / mask_path.name)
        count += 1

    copy_sidecar_files(src_folder, out_folder, rel_folder)
    return count, warnings


def is_overlay_leaf(path: Path) -> bool:
    return any(child.is_file() and (child.suffix == ".properties" or child.name.endswith(".png")) for child in path.iterdir())


def overlay_folders() -> list[str]:
    folders = []
    for path in SOURCE_CTM.rglob("*"):
        if path.is_dir() and is_overlay_leaf(path):
            folders.append(path.relative_to(SOURCE_CTM).as_posix())
    return sorted(folders)


def copy_regular_overrides() -> None:
    block_out = OUTPUT_DIR / "assets" / "minecraft" / "textures" / "block"
    block_out.mkdir(parents=True, exist_ok=True)
    for path in sorted(RESPRITED.glob("grass_block*.png")):
        shutil.copy2(path, block_out / path.name)
    for name in ("snow.png", "powder_snow.png"):
        src = WHIMSCAPE_BLOCKS / name
        if src.exists():
            shutil.copy2(src, block_out / name)

    colormap_out = OUTPUT_DIR / "assets" / "minecraft" / "textures" / "colormap"
    colormap_out.mkdir(parents=True, exist_ok=True)
    for name in ("grass.png", "foliage.png"):
        src = WHIMSCAPE_COLORMAP / name
        if src.exists():
            shutil.copy2(src, colormap_out / name)


def create_moss_carpet_overhang() -> int:
    snow_src = SOURCE_CTM / "snow_block"
    moss_src = SOURCE_CTM / "moss_block"
    out = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "moss_carpet"
    moss_top = find_base_texture(["moss_block.png"])
    moss_side = find_base_texture(["moss_block.png"])
    if not snow_src.is_dir() or not moss_src.is_dir() or moss_top is None or moss_side is None:
        return 0

    out.mkdir(parents=True, exist_ok=True)
    count = 0
    for tile in range(0, 17):
        compose_tile(snow_src / f"{tile}.png", moss_top, out / f"{tile}.png")
        count += 1
    for source_tile, out_tile in zip(range(0, 17), range(20, 37)):
        compose_tile(moss_src / f"{source_tile}.png", moss_side, out / f"{out_tile}.png")
        count += 1

    snow_top = parse_properties(snow_src / "0.properties")
    moss_side_props = parse_properties(moss_src / "moss_block.properties")
    match_blocks = snow_top.get("matchBlocks", "")
    (out / "0.properties").write_text(
        f"matchBlocks={match_blocks}\n"
        "method=overlay\n"
        "connect=tile\n"
        "connectTiles=moss_block moss_carpet_side moss_carpet\n"
        "layer=cutout.mipped\n"
        "tiles=0-16\n"
        "faces=top bottom\n",
        encoding="utf-8",
    )
    (out / "20.properties").write_text(
        f"matchBlocks={moss_side_props.get('matchBlocks', match_blocks)}\n"
        "method=overlay\n"
        "connect=block\n"
        "connectBlocks=moss_carpet\n"
        "layer=cutout.mipped\n"
        "tiles=20-36\n"
        "faces=sides\n",
        encoding="utf-8",
    )
    if DIAGNOSTIC_THIN_OVERLAY:
        write_diagnostic_overlay_tiles(out, range(20, 37))
    return count


def patch_snow_bottom_face() -> None:
    prop_path = (
        OUTPUT_DIR
        / "assets"
        / "minecraft"
        / "optifine"
        / "ctm"
        / "_overlays"
        / "snow_block"
        / "0.properties"
    )
    if not prop_path.exists():
        return
    text = prop_path.read_text(encoding="utf-8")
    text = text.replace("faces=top bottom", "faces=top")
    prop_path.write_text(text, encoding="utf-8")


def patch_snow_lower_side_tiles() -> None:
    snow_dir = (
        OUTPUT_DIR
        / "assets"
        / "minecraft"
        / "optifine"
        / "ctm"
        / "_overlays"
        / "snow_block"
    )
    apply_smooth_lower_side_tiles(snow_dir)


def apply_smooth_lower_side_tiles(tile_dir: Path) -> None:
    for side_tile in range(20, 37):
        compact_tile = side_tile - 20
        compact_path = tile_dir / f"{compact_tile}.png"
        side_path = tile_dir / f"{side_tile}.png"
        if not compact_path.exists() or not side_path.exists():
            continue
        side_img = Image.open(side_path).convert("RGBA")
        compact_alpha = Image.open(compact_path).convert("RGBA").getchannel("A")
        side_img.putalpha(compact_alpha)
        side_img.save(side_path)

    def apply_alpha(tile: int, rows: dict[int, tuple[int, int, int]]) -> None:
        tile_path = tile_dir / f"{tile}.png"
        if not tile_path.exists():
            return
        img = Image.open(tile_path).convert("RGBA")
        alpha = Image.new("L", img.size, 0)
        pixels = alpha.load()
        for y, (start, end, opacity) in rows.items():
            for x in range(start, end + 1):
                pixels[x, y] = opacity
        img.putalpha(alpha)
        img.save(tile_path)

    apply_alpha(
        34,
        {
            0: (12, 15, 255),
            1: (11, 15, 255),
            2: (12, 15, 230),
            3: (13, 15, 220),
            4: (14, 15, 180),
        },
    )
    apply_alpha(
        35,
        {
            0: (0, 15, 255),
            1: (0, 15, 255),
            2: (1, 14, 230),
            3: (3, 13, 220),
            4: (4, 12, 180),
            5: (6, 9, 150),
        },
    )
    apply_alpha(
        36,
        {
            0: (0, 3, 255),
            1: (0, 4, 255),
            2: (0, 3, 230),
            3: (0, 2, 220),
            4: (0, 1, 180),
        },
    )


def retarget_overlay_properties(folder: Path, connect_blocks: str) -> None:
    for prop_path in sorted(folder.glob("*.properties")):
        data = parse_properties(prop_path)
        data["connect"] = "block"
        data["connectBlocks"] = connect_blocks
        data.pop("connectTiles", None)
        if prop_path.name == "0.properties":
            data["faces"] = "top"
        elif prop_path.name == "20.properties":
            data["faces"] = "sides"
        write_properties(prop_path, data)


def compose_folder_from_base(folder: Path, base_path: Path) -> None:
    source_masks = SOURCE_CTM / "snow_block"
    for tile_path in sorted(folder.glob("*.png")):
        if not tile_path.stem.isdigit():
            continue
        mask_path = source_masks / tile_path.name
        if mask_path.exists():
            compose_tile(mask_path, base_path, tile_path)


def beta2_targets_for_connect_model(model_name: str, valid_blocks: set[str]) -> list[str]:
    targets = []
    rel_path = Path("0_respackopts") / "moss_and_snow_overhangs" / f"{model_name}.json"
    modifier_roots = [
        BETA2_DIR / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
        BETA2_DIR / "1.21" / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
    ]
    for root in modifier_roots:
        path = root / rel_path
        if not path.exists():
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError:
            continue
        for target in data.get("targets", []):
            block = normalize_block_target(target)
            if block and (not valid_blocks or block in valid_blocks):
                targets.append(block)
    return dedupe(targets)


def create_snow_layer_overhang() -> bool:
    source_masks = SOURCE_CTM / "snow_block"
    target = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "snow"
    snow_base = find_base_texture(["snow.png"])
    if not source_masks.is_dir() or snow_base is None:
        return False

    if target.exists():
        shutil.rmtree(target)
    target.mkdir(parents=True)
    snow_block_folder = target.parent / "snow_block"
    for tile in range(20, 37):
        patched = snow_block_folder / f"{tile}.png"
        if patched.exists():
            shutil.copy2(patched, target / patched.name)
        else:
            side_mask = source_masks / f"{tile}.png"
            compose_tile(side_mask, snow_base, target / f"{tile}.png")

    valid_blocks = load_valid_blocks()
    targets = beta2_targets_for_connect_model("snow", valid_blocks)
    if not targets:
        targets = parse_properties(SOURCE_CTM / "snow_block" / "20.properties").get("matchBlocks", "").split()
    snow_block_side = parse_properties(target.parent / "snow_block" / "20.properties")
    targets = snow_block_side.get("matchBlocks", " ".join(targets)).split()
    write_properties(
        target / "20.properties",
        {
            "matchBlocks": " ".join(dedupe(targets)),
            "method": "overlay",
            "tiles": "20-36",
            "connect": "block",
            "connectBlocks": "snow",
            "faces": "sides",
            "layer": "translucent",
        },
    )
    if DIAGNOSTIC_THIN_OVERLAY:
        write_diagnostic_overlay_tiles(target, range(20, 37))
    return True


def create_powder_snow_overlay() -> bool:
    source = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "snow_block"
    target = source.parent / "powder_snow"
    powder_base = find_base_texture(["powder_snow.png"])
    if not source.is_dir() or powder_base is None:
        return False
    if target.exists():
        shutil.rmtree(target)
    shutil.copytree(source, target)
    compose_folder_from_base(target, powder_base)
    patch_snow_lower_side_tiles_for_folder(target)
    retarget_overlay_properties(target, "powder_snow")
    return True


def patch_snow_lower_side_tiles_for_folder(snow_dir: Path) -> None:
    original_output = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "snow_block"
    if snow_dir == original_output:
        patch_snow_lower_side_tiles()
        return
    apply_smooth_lower_side_tiles(snow_dir)


def split_snow_overlays() -> tuple[bool, bool]:
    snow_block = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "snow_block"
    if snow_block.is_dir():
        retarget_overlay_properties(snow_block, "snow_block")
    snow_layer_created = create_snow_layer_overhang()
    powder_created = create_powder_snow_overlay()
    return snow_layer_created, powder_created


def collect_beta2_target_additions(valid_blocks: set[str]) -> dict[str, list[str]]:
    if not BETA2_DIR.is_dir():
        return {}

    additions: dict[str, list[str]] = {}
    modifier_roots = [
        BETA2_DIR / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
        BETA2_DIR / "1.21" / "assets" / "minecraft" / "fusion" / "model_modifiers" / "blocks",
    ]
    for root in modifier_roots:
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.json")):
            try:
                data = json.loads(path.read_text(encoding="utf-8"))
            except json.JSONDecodeError:
                continue
            targets = [
                block
                for block in (normalize_block_target(target) for target in data.get("targets", []))
                if block and (not valid_blocks or block in valid_blocks)
            ]
            if not targets:
                continue
            for append in data.get("append", []):
                if not isinstance(append, str):
                    continue
                model = append.removeprefix("minecraft:block/").rsplit("/", 1)[-1]
                folder = MODEL_TO_CTM_FOLDER.get(model, model)
                additions.setdefault(folder, []).extend(targets)
    return {folder: dedupe(blocks) for folder, blocks in additions.items()}


def apply_beta2_match_blocks() -> int:
    valid_blocks = load_valid_blocks()
    additions = collect_beta2_target_additions(valid_blocks)
    overlay_root = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays"
    changed = 0
    for folder, targets in additions.items():
        folder_path = overlay_root / folder
        if not folder_path.is_dir():
            continue
        for prop_path in sorted(folder_path.glob("*.properties")):
            data = parse_properties(prop_path)
            existing = data.get("matchBlocks", "").split()
            merged = dedupe([*existing, *targets])
            if merged != existing:
                data["matchBlocks"] = " ".join(merged)
                write_properties(prop_path, data)
                changed += 1
    return changed


def write_pack_files() -> None:
    (OUTPUT_DIR / "pack.mcmeta").write_text(
        json.dumps(PACK_MCMETA, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    for name in ("pack.png", "LICENSE", "README.md", "credits.rtf"):
        src = SOURCE_DIR / name
        if src.exists():
            shutil.copy2(src, OUTPUT_DIR / name)


def validate_properties() -> list[str]:
    errors = []
    root = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays"
    for prop_path in sorted(root.rglob("*.properties")):
        data = parse_properties(prop_path)
        rel_parent = prop_path.parent.relative_to(root)
        source_parent = SOURCE_CTM / rel_parent
        for tile in expand_tiles(data.get("tiles", "")):
            out_tile = prop_path.parent / f"{tile}.png"
            source_tile = source_parent / f"{tile}.png"
            if not out_tile.exists() and source_tile.exists():
                errors.append(f"{prop_path.relative_to(OUTPUT_DIR)} references missing tile {tile}.png")
    return errors


def validate_output() -> list[str]:
    errors = []
    if not (OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays").is_dir():
        errors.append("Missing assets/minecraft/optifine/ctm/_overlays")
    if (OUTPUT_DIR / "assets" / "minecraft" / "fusion").exists():
        errors.append("Unexpected Fusion directory in Continuity pack")
    grass = OUTPUT_DIR / "assets" / "minecraft" / "optifine" / "ctm" / "_overlays" / "grass_block"
    if (grass / "20.properties").exists() or (grass / "40.properties").exists():
        errors.append("Grass side overlay properties were not removed")
    if not (grass / "0.properties").exists():
        errors.append("Missing grass top overlay properties")
    if not (OUTPUT_DIR / "assets" / "minecraft" / "textures" / "colormap" / "grass.png").exists():
        errors.append("Missing copied Whimscape grass colormap")
    try:
        json.loads((OUTPUT_DIR / "pack.mcmeta").read_text(encoding="utf-8"))
    except json.JSONDecodeError as exc:
        errors.append(f"pack.mcmeta is invalid JSON: {exc}")
    return [*errors, *validate_properties()]


def main() -> int:
    if not SOURCE_CTM.is_dir():
        raise FileNotFoundError(f"Missing OptiFine CTM source: {SOURCE_CTM}")
    if not WHIMSCAPE_BLOCKS.is_dir():
        raise FileNotFoundError(f"Missing Whimscape block textures: {WHIMSCAPE_BLOCKS}")

    backup = backup_output()
    reset_output()
    write_pack_files()

    processed_tiles = 0
    warnings = []
    for rel in overlay_folders():
        count, folder_warnings = process_overlay_folder(rel)
        processed_tiles += count
        warnings.extend(folder_warnings)

    moss_tiles = create_moss_carpet_overhang()
    patch_snow_bottom_face()
    patch_snow_lower_side_tiles()
    beta2_properties = apply_beta2_match_blocks()
    snow_layer_created, powder_created = split_snow_overlays()
    copy_regular_overrides()

    errors = validate_output()
    print(f"Source: {SOURCE_DIR.relative_to(ROOT)}")
    print(f"Backup: {backup.relative_to(ROOT) if backup else '(none)'}")
    print(f"Processed overlay tiles: {processed_tiles}")
    print(f"Generated moss carpet tiles: {moss_tiles}")
    print(f"Beta 2 target-expanded properties: {beta2_properties}")
    print(f"Snow layer overhang: {'created' if snow_layer_created else 'missing'}")
    print(f"Powder snow overlay: {'created' if powder_created else 'missing'}")
    print(f"Diagnostic thin overlay: {'enabled' if DIAGNOSTIC_THIN_OVERLAY else 'disabled'}")
    print("Grass side overlays: removed")
    if warnings:
        print("Warnings:")
        for warning in warnings[:30]:
            print(f"  - {warning}")
        if len(warnings) > 30:
            print(f"  - ... and {len(warnings) - 30} more")
    if errors:
        print("Validation failed:")
        for error in errors:
            print(f"  - {error}")
        return 1
    print("Validation OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
