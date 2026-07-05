#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
remove_pikl_3d_item.py

In-place remover for item overrides from p1kl's 3D Items resource pack.

What it does for each item ID:
  1) Removes assets/<namespace>/items/<item>.json in the base pack and overlays.
  2) Removes matching .json.rpo sidecars.
  3) Removes now-unused in-hand model JSON files referenced by that item definition.
  4) Removes now-unused texture PNGs referenced only by removed models.
  5) Cleans Hold My Items Lua transform checks for the removed item/variants.
  6) Cleans Punchy compat JSON item lists.

It modifies the selected pack folder directly. Use --dry-run first.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any, Iterable

DEFAULT_PACK = r"C:\Users\godbless\Desktop\dsds\3d_itemsFIX\3D_itemsPATCH"

VALID_ID_RE = re.compile(r"^[a-z0-9_.\-/]+(?::[a-z0-9_.\-/]+)?$")
ITEMS_GET_RE = re.compile(r'Items:get\("([^"]+)"\)')
# Captures the I:isOf(... Items:get("id")) call without trailing "or" / ") then".
LUA_CONDITION_RE = re.compile(r'(\s*I:isOf\(.+?Items:get\("([^"]+)"\)\))')
IF_START_RE = re.compile(r'\bif\s*\(')
THEN_CLOSE_RE = re.compile(r'\)\s*then\b')

SPECIAL_VARIANTS: dict[str, list[str]] = {
    "bow": ["bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"],
    "crossbow": [
        "crossbow",
        "crossbow_pulling_0",
        "crossbow_pulling_1",
        "crossbow_pulling_2",
        "crossbow_arrow",
        "crossbow_firework",
    ],
    "brush": ["brush", "brush_brushing_0", "brush_brushing_1", "brush_brushing_2"],
    "fishing_rod": ["fishing_rod", "fishing_rod_cast"],
    "milk_bucket": ["milk_bucket", "milk_bucket_eating"],
    "potion": ["potion", "potion_eating"],
    "elytra": ["elytra", "elytra_broken"],
}

STRIP_MODEL_SUFFIXES = (
    "_in_hand",
    "_eating",
    "_cast",
    "_broken",
    "_dyed",
)


def normalize_item_id(raw: str) -> tuple[str, str]:
    value = raw.strip().strip('"').strip("'").replace("\\", "/")
    value = value.removeprefix("item/")
    if not value or not VALID_ID_RE.match(value):
        raise ValueError(f"Invalid item id: {raw!r}")
    if ":" in value:
        namespace, path = value.split(":", 1)
    else:
        namespace, path = "minecraft", value
    path = path.removeprefix("item/")
    if not namespace or not path:
        raise ValueError(f"Invalid item id: {raw!r}")
    return namespace, path


def split_resource_id(value: str, default_namespace: str = "minecraft") -> tuple[str, str]:
    value = value.strip().replace("\\", "/")
    if ":" in value:
        namespace, path = value.split(":", 1)
    else:
        namespace, path = default_namespace, value
    return namespace, path


def full_id(namespace: str, path: str) -> str:
    return f"{namespace}:{path}"


def normalize_resource_id(value: str, default_namespace: str = "minecraft") -> str | None:
    if not isinstance(value, str) or value.startswith("#"):
        return None
    namespace, path = split_resource_id(value, default_namespace)
    if not namespace or not path:
        return None
    return full_id(namespace, path)


def item_definition_rel(namespace: str, item_path: str) -> Path:
    return Path("assets") / namespace / "items" / f"{item_path}.json"


def model_rel(model_id: str) -> Path:
    namespace, path = split_resource_id(model_id)
    return Path("assets") / namespace / "models" / f"{path}.json"


def texture_rel(texture_id: str) -> Path:
    namespace, path = split_resource_id(texture_id)
    return Path("assets") / namespace / "textures" / f"{path}.png"


def find_paths_ending_with(pack: Path, relative_suffix: Path) -> list[Path]:
    """Find base-pack and overlay files whose relative path ends with relative_suffix."""
    suffix = relative_suffix.as_posix()
    paths: list[Path] = []
    for p in pack.rglob(relative_suffix.name):
        if not p.is_file():
            continue
        try:
            rel = p.relative_to(pack).as_posix()
        except ValueError:
            continue
        if rel == suffix or rel.endswith("/" + suffix):
            paths.append(p)
    return sorted(set(paths), key=lambda x: x.as_posix())


def iter_json_files(pack: Path) -> Iterable[Path]:
    for p in pack.rglob("*.json"):
        if p.is_file():
            yield p


def read_json(path: Path) -> Any | None:
    try:
        return json.loads(path.read_text(encoding="utf-8-sig"))
    except Exception:
        return None


def write_json(path: Path, obj: Any) -> None:
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def collect_model_ids(obj: Any, include_parent: bool = False) -> set[str]:
    refs: set[str] = set()

    def walk(node: Any) -> None:
        if isinstance(node, dict):
            for key, value in node.items():
                if key == "model" and isinstance(value, str):
                    rid = normalize_resource_id(value)
                    if rid:
                        refs.add(rid)
                elif include_parent and key == "parent" and isinstance(value, str):
                    rid = normalize_resource_id(value)
                    if rid:
                        refs.add(rid)
                else:
                    walk(value)
        elif isinstance(node, list):
            for item in node:
                walk(item)

    walk(obj)
    return refs


def collect_texture_ids(obj: Any) -> set[str]:
    refs: set[str] = set()

    def walk(node: Any) -> None:
        if isinstance(node, dict):
            textures = node.get("textures")
            if isinstance(textures, dict):
                for value in textures.values():
                    if isinstance(value, str) and not value.startswith("#"):
                        rid = normalize_resource_id(value)
                        if rid:
                            refs.add(rid)
            for value in node.values():
                walk(value)
        elif isinstance(node, list):
            for item in node:
                walk(item)

    walk(obj)
    return refs


def sidecars_for(path: Path) -> list[Path]:
    sidecars = [Path(str(path) + ".rpo")]
    if path.suffix.lower() == ".png":
        sidecars.append(Path(str(path) + ".mcmeta"))
    return [p for p in sidecars if p.exists()]


def build_hmi_target_strings(
    item_ids: Iterable[tuple[str, str]],
    direct_model_refs: Iterable[str],
) -> set[str]:
    names: set[str] = set()

    for namespace, item_path in item_ids:
        base_name = item_path.split("/")[-1]
        names.add(item_path)
        names.add(base_name)
        for variant in SPECIAL_VARIANTS.get(base_name, []):
            names.add(variant)

    for model_id in direct_model_refs:
        _, path = split_resource_id(model_id)
        if path.startswith("item/"):
            name = path.removeprefix("item/")
            names.add(name)
            for suffix in STRIP_MODEL_SUFFIXES:
                if name.endswith(suffix):
                    names.add(name[: -len(suffix)])

    targets: set[str] = set()
    for name in names:
        if not name:
            continue
        targets.add(name)
        targets.add(f"minecraft:{name}")
    return targets


def line_newline(text: str) -> str:
    return "\r\n" if "\r\n" in text else "\n"


def rewrite_lua_conditions(text: str, targets: set[str]) -> tuple[str, bool]:
    """Remove target Items:get(...) checks from HMI Lua if-blocks.

    If an if-block becomes empty, removes the whole if...end block.
    """
    nl = line_newline(text)
    had_final_newline = text.endswith(("\n", "\r\n"))
    lines = text.splitlines()
    out: list[str] = []
    changed = False
    i = 0

    while i < len(lines):
        line = lines[i]
        if not IF_START_RE.search(line):
            out.append(line)
            i += 1
            continue

        # Scan condition header through the line that closes with ") then".
        j = i
        while j < len(lines) and not THEN_CLOSE_RE.search(lines[j]):
            j += 1
        if j >= len(lines):
            out.append(line)
            i += 1
            continue

        header_lines = lines[i : j + 1]
        header_has_item_checks = any(ITEMS_GET_RE.search(h) for h in header_lines)
        if not header_has_item_checks:
            out.extend(header_lines)
            i = j + 1
            continue

        kept_conditions: list[str] = []
        removed_any = False
        for h in header_lines:
            item_match = ITEMS_GET_RE.search(h)
            if not item_match:
                continue
            item_name = item_match.group(1)
            cond_match = LUA_CONDITION_RE.search(h)
            if not cond_match:
                continue
            if item_name in targets:
                removed_any = True
            else:
                kept_conditions.append(cond_match.group(1).rstrip())

        if not removed_any:
            out.extend(header_lines)
            i = j + 1
            continue

        changed = True

        if kept_conditions:
            # Rebuild only the condition header and leave the body untouched.
            indent = re.match(r"^(\s*)", lines[i]).group(1)
            end_indent = re.match(r"^(\s*)", lines[j]).group(1)
            out.append(f"{indent}if (")
            for idx, condition in enumerate(kept_conditions):
                suffix = " or" if idx < len(kept_conditions) - 1 else ""
                out.append(f"{condition}{suffix}")
            out.append(f"{end_indent}) then")
            i = j + 1
            continue

        # No conditions left: remove the whole if...end block.
        k = j + 1
        depth = 1
        while k < len(lines):
            stripped = lines[k].strip()
            if stripped.startswith("--"):
                k += 1
                continue
            # Nested ifs inside the body, e.g. the shears block has "if context.bl then".
            if re.search(r"\bif\b.*\bthen\b", lines[k]):
                depth += 1
            if stripped == "end" or stripped.startswith("end "):
                depth -= 1
                if depth == 0:
                    k += 1
                    break
            k += 1
        i = k

    result = nl.join(out)
    if had_final_newline:
        result += nl
    return result, changed


def remove_strings_from_json_lists(obj: Any, targets: set[str]) -> tuple[Any, bool]:
    changed = False

    def walk(node: Any) -> Any:
        nonlocal changed
        if isinstance(node, list):
            new_list = []
            for item in node:
                if isinstance(item, str) and item in targets:
                    changed = True
                    continue
                new_list.append(walk(item))
            return new_list
        if isinstance(node, dict):
            return {key: walk(value) for key, value in node.items()}
        return node

    return walk(obj), changed


def rel_to_pack(pack: Path, path: Path) -> str:
    try:
        return path.relative_to(pack).as_posix()
    except ValueError:
        return path.as_posix()


def print_list(title: str, paths: Iterable[Path], pack: Path) -> None:
    paths = sorted(set(paths), key=lambda x: rel_to_pack(pack, x))
    if not paths:
        return
    print(f"\n{title} ({len(paths)}):")
    for p in paths:
        print(f"  - {rel_to_pack(pack, p)}")


def clean_empty_dirs(pack: Path, changed_paths: Iterable[Path], dry_run: bool) -> None:
    # Conservative cleanup: remove only directories that became empty, below the pack root.
    dirs = sorted({p.parent for p in changed_paths}, key=lambda x: len(x.parts), reverse=True)
    for d in dirs:
        while d != pack and d.exists():
            try:
                next(d.iterdir())
                break
            except StopIteration:
                if not dry_run:
                    try:
                        d.rmdir()
                    except OSError:
                        break
                d = d.parent


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Remove item overrides from p1kl's 3D Items resource pack in-place.",
        formatter_class=argparse.ArgumentDefaultsHelpFormatter,
    )
    parser.add_argument("items", nargs="*", help="Item IDs, e.g. diamond_pickaxe or minecraft:diamond_pickaxe")
    parser.add_argument("--pack", default=DEFAULT_PACK, help="Path to the unpacked resource pack folder")
    parser.add_argument("--dry-run", action="store_true", help="Show what would change, but do not edit/delete anything")
    parser.add_argument("--keep-assets", action="store_true", help="Only remove item definitions and compat logic; keep model/texture files")
    args = parser.parse_args()

    pack = Path(args.pack).expanduser().resolve()
    if not pack.exists() or not pack.is_dir():
        print(f"ERROR: pack folder not found: {pack}", file=sys.stderr)
        return 2

    raw_items = list(args.items)
    if not raw_items:
        typed = input("Item ID(s), separated by spaces: ").strip()
        raw_items = typed.split()
    if not raw_items:
        print("Nothing to remove.")
        return 0

    try:
        normalized_items = [normalize_item_id(item) for item in raw_items]
    except ValueError as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2

    normalized_items = list(dict.fromkeys(normalized_items))  # stable unique

    item_def_paths: set[Path] = set()
    direct_model_refs: set[str] = set()
    warnings: list[str] = []

    for namespace, item_path in normalized_items:
        matches = find_paths_ending_with(pack, item_definition_rel(namespace, item_path))
        if not matches:
            warnings.append(f"No item definition found for {full_id(namespace, item_path)}")
            continue
        for p in matches:
            item_def_paths.add(p)
            obj = read_json(p)
            if obj is not None:
                direct_model_refs.update(collect_model_ids(obj, include_parent=False))

    delete_paths: set[Path] = set(item_def_paths)
    for p in list(item_def_paths):
        delete_paths.update(sidecars_for(p))

    # Decide which referenced in-hand model files are safe to remove.
    model_paths_to_delete: set[Path] = set()
    texture_paths_to_delete: set[Path] = set()

    if not args.keep_assets:
        model_candidates_by_id: dict[str, list[Path]] = {}
        for model_id in sorted(direct_model_refs):
            paths = find_paths_ending_with(pack, model_rel(model_id))
            if paths:
                model_candidates_by_id[model_id] = paths

        remaining_model_refs: set[str] = set()
        for p in iter_json_files(pack):
            if p in item_def_paths:
                continue
            obj = read_json(p)
            if obj is not None:
                remaining_model_refs.update(collect_model_ids(obj, include_parent=True))

        for model_id, paths in model_candidates_by_id.items():
            if model_id not in remaining_model_refs:
                model_paths_to_delete.update(paths)

        delete_paths.update(model_paths_to_delete)
        for p in list(model_paths_to_delete):
            delete_paths.update(sidecars_for(p))

        # Textures used by the model files we are about to remove.
        candidate_texture_refs: set[str] = set()
        for p in model_paths_to_delete:
            obj = read_json(p)
            if obj is not None:
                candidate_texture_refs.update(collect_texture_ids(obj))

        remaining_texture_refs: set[str] = set()
        for p in iter_json_files(pack):
            if p in item_def_paths or p in model_paths_to_delete:
                continue
            obj = read_json(p)
            if obj is not None:
                remaining_texture_refs.update(collect_texture_ids(obj))

        for texture_id in sorted(candidate_texture_refs):
            if texture_id in remaining_texture_refs:
                continue
            for p in find_paths_ending_with(pack, texture_rel(texture_id)):
                texture_paths_to_delete.add(p)

        delete_paths.update(texture_paths_to_delete)
        for p in list(texture_paths_to_delete):
            delete_paths.update(sidecars_for(p))

    # Build target names for HMI / Punchy cleanup.
    hmi_targets = build_hmi_target_strings(normalized_items, direct_model_refs)
    punchy_targets = {full_id(ns, path) for ns, path in normalized_items}

    lua_files_to_modify: dict[Path, str] = {}
    for p in pack.rglob("*.lua"):
        rel = rel_to_pack(pack, p)
        if "/holdmyitems/" not in f"/{rel}" and "holdmyitems" not in p.parts:
            continue
        try:
            old_text = p.read_text(encoding="utf-8-sig")
        except UnicodeDecodeError:
            old_text = p.read_text(encoding="utf-8", errors="replace")
        new_text, changed = rewrite_lua_conditions(old_text, hmi_targets)
        if changed and new_text != old_text:
            lua_files_to_modify[p] = new_text

    punchy_json_to_modify: dict[Path, Any] = {}
    for p in iter_json_files(pack):
        rel = rel_to_pack(pack, p)
        if "/punchy/compat/" not in f"/{rel}":
            continue
        obj = read_json(p)
        if obj is None:
            continue
        new_obj, changed = remove_strings_from_json_lists(obj, punchy_targets)
        if changed:
            punchy_json_to_modify[p] = new_obj

    if warnings:
        print("Warnings:")
        for warning in warnings:
            print(f"  - {warning}")

    mode = "DRY RUN" if args.dry_run else "APPLY"
    print(f"\nMode: {mode}")
    print("Items:")
    for namespace, item_path in normalized_items:
        print(f"  - {full_id(namespace, item_path)}")

    print_list("Delete", delete_paths, pack)
    print_list("Modify Hold My Items Lua", lua_files_to_modify.keys(), pack)
    print_list("Modify Punchy JSON", punchy_json_to_modify.keys(), pack)

    if args.dry_run:
        print("\nNo files changed. Run again without --dry-run to apply.")
        return 0

    changed_paths: set[Path] = set()

    for p, new_text in lua_files_to_modify.items():
        p.write_text(new_text, encoding="utf-8")
        changed_paths.add(p)

    for p, new_obj in punchy_json_to_modify.items():
        write_json(p, new_obj)
        changed_paths.add(p)

    for p in sorted(delete_paths, key=lambda x: rel_to_pack(pack, x), reverse=True):
        if p.exists() and p.is_file():
            p.unlink()
            changed_paths.add(p)

    clean_empty_dirs(pack, changed_paths, dry_run=False)

    print("\nDone. Reload resource packs in-game with F3+T or restart Minecraft.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
