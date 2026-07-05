#!/usr/bin/env python3
"""
Modrinth Collection Sorter — Rule-based, no AI key needed
----------------------------------------------------------
Fetches followed projects, clusters them by Modrinth's own
category taxonomy + project type, then creates collections.

Requirements:
    pip install requests

Usage:
    python modrinth_sorter.py
    MODRINTH_TOKEN=mrp_xxx python modrinth_sorter.py
"""

import os, sys, time, json
from collections import defaultdict

try:
    import requests
except ImportError:
    print("Run: pip install requests"); sys.exit(1)

MODRINTH_API = "https://api.modrinth.com"
UA = "modrinth-rule-sorter/1.0"


# ── Terminal colors ────────────────────────────────────────────────────────
class C:
    R="\033[0m"; B="\033[1m"; G="\033[92m"; Y="\033[93m"
    Cy="\033[96m"; Re="\033[91m"; Dim="\033[2m"

def ok(m):   print(f"  {C.G}✓{C.R}  {m}")
def err(m):  print(f"  {C.Re}✗{C.R}  {m}")
def info(m): print(f"  {C.Cy}→{C.R}  {m}")
def head(m): print(f"\n{C.B}{m}{C.R}")
def dim(m):  print(f"     {C.Dim}{m}{C.R}")


# ── Cluster definitions ────────────────────────────────────────────────────
#
# categories : Modrinth category slugs  → +2 pts each match
# keywords   : substring in title/desc  → +1 pt each match
# types      : project_type whitelist   (empty set = all types accepted)
#
CLUSTERS = [
    {
        "name": "Performance & Optimization",
        "description": "Mods that improve FPS, reduce server lag, and optimize rendering.",
        "categories": {"optimization", "utility", "library"},
        "keywords": {"sodium", "lithium", "iris", "starlight", "phosphor", "optifi",
                     "perform", "optim", "render", "fps", "tps", "memory", "cache"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "Tech & Automation",
        "description": "Technology, machinery, automation, pipes, and energy systems.",
        "categories": {"technology", "storage", "transportation", "management", "economy"},
        "keywords": {"tech", "automat", "machine", "factory", "pipe", "wire", "power",
                     "energy", "generator", "conveyor", "applied", "mekanism", "thermal",
                     "industrialcraft", "create", "buildcraft", "logistic", "ae2"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "Magic & Mysticism",
        "description": "Magic systems, spells, rituals, and arcane mechanics.",
        "categories": {"magic", "cursed"},
        "keywords": {"magic", "spell", "ritual", "rune", "arcane", "mana", "enchant",
                     "witch", "wizard", "thaumcraft", "botania", "blood", "astral",
                     "mystic", "ars", "forbidden", "psi", "twilight", "occult"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "Adventure & Combat",
        "description": "Dungeons, bosses, new mobs, weapons, and combat overhauls.",
        "categories": {"adventure", "equipment", "mobs"},
        "keywords": {"dungeon", "boss", "weapon", "armor", "sword", "bow", "combat",
                     "rpg", "quest", "hero", "battle", "monster", "adventure",
                     "structure", "ruins", "tower", "loot"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "World & Exploration",
        "description": "World generation, new biomes, dimensions, and exploration content.",
        "categories": {"worldgen"},
        "keywords": {"worldgen", "biome", "terrain", "dimension", "caves", "nether",
                     "overworld", "world", "generat", "island", "village"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "Food, Decor & Quality of Life",
        "description": "Food systems, decorative blocks, and everyday quality-of-life tweaks.",
        "categories": {"food", "decoration", "game-mechanics", "social"},
        "keywords": {"food", "cook", "farm", "crop", "decor", "furniture", "plant",
                     "flower", "qol", "tweak", "immersive", "farmer", "cosmetic"},
        "types": {"mod", "datapack"},
    },
    {
        "name": "Shaders & Atmospherics",
        "description": "Shader packs for enhanced lighting, shadows, and atmosphere.",
        "categories": {"atmosphere", "realistic", "potato", "cartoon",
                       "semi-realistic", "vanilla-like", "foliage"},
        "keywords": {"shader", "bsl", "seus", "complementary", "kappa", "sildur"},
        "types": {"shader"},
    },
    {
        "name": "Resource Packs & Textures",
        "description": "Texture packs, GUI overhauls, fonts, and visual enhancements.",
        "categories": {"realistic", "simplistic", "vanilla-like", "themed",
                       "animated", "gui", "items", "fonts", "models", "audio"},
        "keywords": {"texture", "resource", "gui", "hud", "font", "16x", "32x",
                     "64x", "128x", "faithful", "vanilla-like"},
        "types": {"resourcepack"},
    },
    {
        "name": "Modpacks",
        "description": "Curated modpacks with handpicked mod selections.",
        "categories": set(),
        "keywords": set(),
        "types": {"modpack"},
    },
]

FALLBACK_NAME = "Miscellaneous"
FALLBACK_DESC = "Other followed projects that don't fit neatly into a single category."


# ── Scoring engine ─────────────────────────────────────────────────────────
def score(project, cluster):
    ptype = project.get("project_type", "mod")
    if cluster["types"] and ptype not in cluster["types"]:
        return 0

    proj_cats = {c.lower().replace(" ", "-") for c in project.get("categories", [])}
    s = 2 * len(proj_cats & cluster["categories"])

    text = " ".join([
        project.get("title") or "",
        project.get("description") or "",
        project.get("slug") or "",
    ]).lower()
    s += sum(1 for kw in cluster["keywords"] if kw in text)
    return s


def assign(project):
    scored = [(score(project, c), i) for i, c in enumerate(CLUSTERS)]
    best_score, best_idx = max(scored)
    return best_idx if best_score > 0 else None


def sort_projects(projects):
    buckets = defaultdict(list)
    fallback = []
    for p in projects:
        idx = assign(p)
        (fallback if idx is None else buckets[idx]).append(p)

    result = []
    for i, cluster in enumerate(CLUSTERS):
        if buckets[i]:
            result.append({
                "name": cluster["name"],
                "description": cluster["description"],
                "projects": buckets[i],
            })
    if fallback:
        result.append({"name": FALLBACK_NAME, "description": FALLBACK_DESC, "projects": fallback})
    return result


# ── Modrinth API ───────────────────────────────────────────────────────────
def m_get(path, token):
    r = requests.get(MODRINTH_API + path,
                     headers={"Authorization": token, "User-Agent": UA}, timeout=15)
    r.raise_for_status()
    return r.json()


def m_post(path, body, token):
    r = requests.post(MODRINTH_API + path, json=body,
                      headers={"Authorization": token, "User-Agent": UA}, timeout=15)
    r.raise_for_status()
    return r.json()


# ── Main ───────────────────────────────────────────────────────────────────
def main():
    print(f"\n{C.B}{'─'*54}")
    print("  Modrinth Collection Sorter  (rule-based, no AI key)")
    print(f"{'─'*54}{C.R}\n")

    head("Credentials")
    token = os.environ.get("MODRINTH_TOKEN") or input(
        f"  {C.Cy}Modrinth PAT{C.R} (modrinth.com/settings/pats): "
    ).strip()
    if not token:
        err("No token. Exiting."); sys.exit(1)

    head("Connecting")
    try:
        user = m_get("/v2/user", token)
        ok(f"Logged in as @{user['username']}")
    except requests.HTTPError as e:
        err(f"Auth failed ({e.response.status_code}) — check token"); sys.exit(1)

    try:
        projects = m_get(f"/v2/user/{user['id']}/follows", token)
    except requests.HTTPError as e:
        err(f"Could not fetch follows: {e}"); sys.exit(1)

    if not projects:
        err("No followed projects."); sys.exit(0)

    ok(f"Fetched {len(projects)} followed projects")
    type_counts = defaultdict(int)
    for p in projects:
        type_counts[p.get("project_type", "?")] += 1
    dim("  ·  ".join(f"{n} {t}" for t, n in type_counts.items()))

    head("Sorting")
    collections = sort_projects(projects)
    ok(f"{len(collections)} collections ready")

    head("Preview")
    for col in collections:
        n = len(col["projects"])
        print(f"\n  {C.B}{col['name']}{C.R}  {C.Dim}({n}){C.R}")
        dim(col["description"])
        for p in col["projects"]:
            cats = ", ".join(p.get("categories", [])[:3]) or "—"
            ptype = p.get("project_type", "")
            title = (p.get("title") or p["id"])[:32]
            print(f"     {C.Dim}·{C.R} {title:<32}  {C.Dim}[{ptype}]  {cats}{C.R}")

    total = sum(len(c["projects"]) for c in collections)
    print(f"\n  {C.Dim}{total}/{len(projects)} projects assigned{C.R}")

    print(f"\n  {C.B}What to do?{C.R}")
    print("   [c]  Create collections on Modrinth")
    print("   [j]  Export to JSON (review offline)")
    print("   [q]  Quit")
    choice = input("\n  Choice: ").strip().lower()

    if choice == "j":
        out = "modrinth_collections.json"
        with open(out, "w") as f:
            json.dump([
                {"name": c["name"], "description": c["description"],
                 "projects": [{"id": p["id"], "title": p.get("title")} for p in c["projects"]]}
                for c in collections
            ], f, indent=2, ensure_ascii=False)
        ok(f"Saved to {out}"); sys.exit(0)

    if choice != "c":
        info("Nothing done."); sys.exit(0)

    head("Creating collections on Modrinth")
    ok_count, fail_count = 0, 0
    for col in collections:
        info(f'Creating "{col["name"]}" ({len(col["projects"])} projects)…')
        try:
            r = m_post("/v3/collection", {
                "name": col["name"],
                "description": col["description"],
                "projects": [p["id"] for p in col["projects"]],
            }, token)
            cid = r.get("id", "")
            ok(f'"{col["name"]}" → {C.Cy}modrinth.com/collection/{cid}{C.R}')
            ok_count += 1
            time.sleep(0.3)
        except requests.HTTPError as e:
            body = ""
            try: body = e.response.json().get("description", "")
            except: pass
            err(f'"{col["name"]}" failed ({e.response.status_code}) {body}')
            fail_count += 1

    head("Done")
    ok(f"{ok_count} collection(s) created")
    if fail_count:
        err(f"{fail_count} failed")
    print()


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n  Interrupted."); sys.exit(0)
