#!/usr/bin/env python3
"""
Resource pack cleanup — recursively processes ALL overlay directories (pre-*).
Run from the resource pack root: python cleanup.py
"""
import logging
import re
import shutil
from pathlib import Path

logging.basicConfig(level=logging.INFO, format='%(levelname)-8s %(message)s')
log = logging.getLogger(__name__)
BASE = Path(__file__).parent

# ── items whose isOf lines must be removed from Lua ──────────────────────────
DELETED_ITEMS = frozenset({
    'netherite_sword','diamond_sword','golden_sword','iron_sword','copper_sword','stone_sword','wooden_sword',
    'netherite_axe','diamond_axe','golden_axe','iron_axe','copper_axe','stone_axe','wooden_axe',
    'netherite_pickaxe','diamond_pickaxe','golden_pickaxe','iron_pickaxe','copper_pickaxe','stone_pickaxe','wooden_pickaxe',
    'netherite_shovel','diamond_shovel','golden_shovel','iron_shovel','copper_shovel','stone_shovel','wooden_shovel',
    'netherite_hoe','diamond_hoe','golden_hoe','iron_hoe','copper_hoe','stone_hoe','wooden_hoe',
    'bow','bow_pulling_0','bow_pulling_1','bow_pulling_2',
    'crossbow','crossbow_pulling_0','crossbow_pulling_1','crossbow_pulling_2','crossbow_arrow','crossbow_firework',
    'fishing_rod','fishing_rod_cast','carrot_on_a_stick','warped_fungus_on_a_stick',
    'arrow','spectral_arrow','tipped_arrow',
    'trident',
})

ISOF_RE = re.compile(r'I:isOf\([^,]+,\s*Items:get\(["\'](?:minecraft:)?(\w+)["\']\)\)')
CLOSE_RE = re.compile(r'\)\s*then\s*$')
COND_CLOSE_RE = re.compile(r'^(.+\))\s*\)\s*then\s*$')

# ── file-name helpers ─────────────────────────────────────────────────────────

def stem0(p: Path) -> str:
    return p.name.split('.')[0]

def should_delete(p: Path) -> bool:
    s = stem0(p)
    if 'axolotl' in s:
        return False
    return (
        '_shovel' in s or '_pickaxe' in s or '_hoe' in s or '_sword' in s or
        ('_axe' in s) or
        s.startswith('fishing_rod') or s.startswith('carrot_on_a_stick') or
        s.startswith('warped_fungus_on_a_stick') or
        (s.startswith('bow') and not s.startswith('bowl')) or
        s.startswith('crossbow') or s.startswith('arrow') or
        s.startswith('spectral_arrow') or s.startswith('tipped_arrow') or
        s.startswith('trident')
    )

# ── Task 1 ────────────────────────────────────────────────────────────────────

def task1():
    n = 0
    for d in list(BASE.rglob('punchy')):
        if d.is_dir():
            log.info(f'DEL DIR  {d.relative_to(BASE)}')
            shutil.rmtree(d); n += 1
    for pat in ('*_eating.json', '*_eating_in_hand.json'):
        for f in BASE.rglob(pat):
            if f.is_file():
                log.info(f'DEL      {f.relative_to(BASE)}')
                f.unlink(); n += 1
    for f in BASE.rglob('*bucket.json.rpo'):
        if f.is_file():
            log.info(f'DEL      {f.relative_to(BASE)}')
            f.unlink(); n += 1
    log.info(f'Task 1: {n} removals')

# ── Task 2 ────────────────────────────────────────────────────────────────────

ITEM_DIRS = {'items', 'item'}

def task2():
    n = 0
    for f in BASE.rglob('*'):
        if not f.is_file():
            continue
        if not any(p in ITEM_DIRS for p in f.parts):
            continue
        name = f.name
        if not (name.endswith('.json') or name.endswith('.json.rpo') or
                name.endswith('.png') or name.endswith('.bbmodel')):
            continue
        if should_delete(f):
            log.info(f'DEL      {f.relative_to(BASE)}')
            f.unlink(); n += 1
    log.info(f'Task 2: {n} removals')

# ── Task 3 ────────────────────────────────────────────────────────────────────

def _is_deleted(line: str) -> bool:
    m = ISOF_RE.search(line)
    return bool(m) and m.group(1) in DELETED_ITEMS

def _strip_or(s: str) -> str:
    return re.sub(r'\s+or\s*$', '', s.rstrip('\r\n'))

def clean_lua(source: str):
    lines = source.splitlines(keepends=True)
    result, removed = [], 0
    i = 0
    while i < len(lines):
        raw = lines[i]
        stripped = raw.rstrip('\r\n')

        if re.match(r'\s*if\s*\(', stripped):
            if_header = raw
            conditions, close_then = [], ') then\n'
            i += 1

            # collect conditions until ") then"
            while i < len(lines):
                cl = lines[i]; cl_s = cl.rstrip('\r\n')
                if CLOSE_RE.search(cl_s):
                    if ISOF_RE.search(cl_s):               # combined: condition + ) then
                        m2 = COND_CLOSE_RE.match(cl_s)
                        if m2:
                            conditions.append(m2.group(1) + '\n')
                        else:
                            log.warning(f'Fallback close parse: {cl_s!r}')
                            conditions.append(cl)
                        close_then = ') then\n'
                    else:
                        close_then = cl                    # standalone ) then
                    i += 1; break
                else:
                    conditions.append(cl); i += 1

            # collect body until matching "end"
            body, end_line, depth = [], 'end\n', 1
            while i < len(lines):
                bl = lines[i]; bl_s = bl.rstrip('\r\n').lstrip()
                if re.match(r'if\b', bl_s): depth += 1
                if re.match(r'end\b', bl_s):
                    depth -= 1
                    if depth == 0:
                        end_line = bl; i += 1; break
                body.append(bl); i += 1

            has_del = any(_is_deleted(c) for c in conditions)
            if not has_del:
                result += [if_header] + conditions + [close_then] + body + [end_line]
                continue

            kept = [c for c in conditions if c.strip() and not _is_deleted(c)]
            removed += sum(1 for c in conditions if _is_deleted(c))

            if not kept:
                log.info('  Removed empty if-block')
                if i < len(lines) and not lines[i].strip(): i += 1
                continue

            fixed = []
            for j, k in enumerate(kept):
                base = _strip_or(k)
                fixed.append(base + (' or\n' if j < len(kept)-1 else '\n'))

            result += [if_header] + fixed + [close_then] + body + [end_line]
        else:
            result.append(raw); i += 1

    return ''.join(result), removed

def task3():
    lua_files = [f for f in BASE.rglob('*.lua') if 'holdmyitems' in f.parts]
    for lua_path in lua_files:
        rel = lua_path.relative_to(BASE)
        log.info(f'Lua  {rel}')
        original = lua_path.read_text(encoding='utf-8')
        backup = lua_path.with_suffix(lua_path.suffix + '.bak')
        backup.write_text(original, encoding='utf-8')
        cleaned, n = clean_lua(original)
        if n > 0:
            lua_path.write_text(cleaned, encoding='utf-8')
            log.info(f'  Saved — {n} conditions removed')
        else:
            log.info(f'  No changes')
            backup.unlink()

# ── Entry ─────────────────────────────────────────────────────────────────────

if __name__ == '__main__':
    log.info('=== Task 1: crash fixes ===')
    task1()
    log.info('\n=== Task 2: 3D tool file deletion ===')
    task2()
    log.info('\n=== Task 3: Lua cleanup ===')
    task3()
    log.info('\nAll done.')
