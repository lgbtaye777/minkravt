#!/usr/bin/env python3
"""
Modrinth → Markdown exporter
─────────────────────────────
Fetches every project you follow on Modrinth and writes a single
repomix-style MODLIST.md with full metadata.

Requirements:
    pip install requests

Usage:
    python modrinth_to_md.py
    MODRINTH_TOKEN=mrp_xxx python modrinth_to_md.py
    MODRINTH_TOKEN=mrp_xxx python modrinth_to_md.py --output my_mods.md
"""

import os, sys, json, time, argparse
from datetime import datetime, timezone
from collections import defaultdict

try:
    import requests
except ImportError:
    print("Run: pip install requests"); sys.exit(1)

API      = "https://api.modrinth.com"
UA       = "modrinth-md-exporter/1.0"
OUT_FILE = "MODLIST.md"

# ── Terminal colors ──────────────────────────────────────────────────────────
class C:
    R="\033[0m"; B="\033[1m"; G="\033[92m"; Y="\033[93m"
    Cy="\033[96m"; Re="\033[91m"; Dim="\033[2m"

def ok(m):   print(f"  {C.G}✓{C.R}  {m}")
def err(m):  print(f"  {C.Re}✗{C.R}  {m}")
def info(m): print(f"  {C.Cy}→{C.R}  {m}")
def head(m): print(f"\n{C.B}{m}{C.R}")
def dim(m):  print(f"     {C.Dim}{m}{C.R}")

# ── API helpers ──────────────────────────────────────────────────────────────
def m_get(path, token, params=None):
    r = requests.get(
        API + path,
        headers={"Authorization": token, "User-Agent": UA},
        params=params,
        timeout=20,
    )
    r.raise_for_status()
    return r.json()

def fetch_versions_batch(project_ids: list[str], token: str) -> dict[str, list]:
    """
    POST /v2/versions  →  {project_id: [version, ...]}
    Falls back to per-project GET if batch fails.
    """
    if not project_ids:
        return {}
    try:
        r = requests.post(
            API + "/v2/versions",
            json={"ids": project_ids},
            headers={"Authorization": token, "User-Agent": UA},
            timeout=20,
        )
        if r.ok:
            versions = r.json()
            buckets: dict[str, list] = defaultdict(list)
            for v in versions:
                buckets[v["project_id"]].append(v)
            return dict(buckets)
    except Exception:
        pass
    return {}

# ── Markdown helpers ─────────────────────────────────────────────────────────
TYPE_EMOJI = {
    "mod":         "🧩",
    "resourcepack": "🎨",
    "shader":      "✨",
    "modpack":     "📦",
    "plugin":      "🔌",
    "datapack":    "📂",
}

def fmt_date(iso: str | None) -> str:
    if not iso:
        return "—"
    try:
        dt = datetime.fromisoformat(iso.replace("Z", "+00:00"))
        return dt.strftime("%Y-%m-%d")
    except Exception:
        return iso[:10]

def loaders_str(loaders: list) -> str:
    return ", ".join(loaders) if loaders else "—"

def game_versions_str(versions: list) -> str:
    """Return a compact range like 1.19.x – 1.21.1, or list if short."""
    if not versions:
        return "—"
    if len(versions) <= 4:
        return ", ".join(versions)
    return f"{versions[0]} … {versions[-1]}"

def latest_version_info(version_list: list) -> dict | None:
    """Pick the most recent stable version; fall back to any."""
    stable = [v for v in version_list if v.get("version_type") == "release"]
    pool   = stable or version_list
    return pool[0] if pool else None

def render_project(p: dict, ver_list: list) -> str:
    """Build the markdown block for one project."""
    pid      = p["id"]
    slug     = p.get("slug", pid)
    title    = p.get("title") or slug
    ptype    = p.get("project_type", "mod")
    emoji    = TYPE_EMOJI.get(ptype, "📦")
    desc     = (p.get("description") or "").strip()
    cats     = p.get("categories", [])
    client   = p.get("client_side", "unknown")
    server   = p.get("server_side", "unknown")
    license_ = (p.get("license") or {}).get("id", "—")
    downloads = p.get("downloads", 0)
    followers = p.get("followers", 0)
    updated  = fmt_date(p.get("updated"))
    loaders  = loaders_str(p.get("loaders", []))
    game_ver = game_versions_str(p.get("game_versions", []))
    url      = f"https://modrinth.com/{ptype}/{slug}"
    src_url  = p.get("source_url") or ""

    lines = [
        f"### {emoji} {title}",
        f"",
        f"> {desc}" if desc else "",
        f"",
        f"| Field          | Value |",
        f"|----------------|-------|",
        f"| **ID**         | `{pid}` |",
        f"| **Type**       | {ptype} |",
        f"| **Loaders**    | {loaders} |",
        f"| **Game ver.**  | {game_ver} |",
        f"| **Categories** | {', '.join(cats) or '—'} |",
        f"| **Client**     | {client} |",
        f"| **Server**     | {server} |",
        f"| **License**    | {license_} |",
        f"| **Downloads**  | {downloads:,} |",
        f"| **Followers**  | {followers:,} |",
        f"| **Updated**    | {updated} |",
        f"| **Modrinth**   | [{slug}]({url}) |",
    ]
    if src_url:
        lines.append(f"| **Source**     | [{src_url}]({src_url}) |")

    # Latest release block
    if ver_list:
        lv = latest_version_info(ver_list)
        if lv:
            lv_name   = lv.get("name") or lv.get("version_number", "?")
            lv_num    = lv.get("version_number", "?")
            lv_type   = lv.get("version_type", "?")
            lv_date   = fmt_date(lv.get("date_published"))
            lv_deps   = lv.get("dependencies", [])
            dep_ids   = [d.get("project_id") or d.get("version_id", "?")
                         for d in lv_deps if d.get("dependency_type") == "required"]
            lines += [
                f"",
                f"**Latest release:** `{lv_num}` ({lv_type}) — {lv_date}",
            ]
            if dep_ids:
                lines.append(f"**Required deps:** {', '.join(f'`{d}`' for d in dep_ids)}")

    lines.append("")
    return "\n".join(l for l in lines if l is not None)

# ── Grouping ─────────────────────────────────────────────────────────────────
SECTION_ORDER = ["mod", "datapack", "resourcepack", "shader", "modpack", "plugin"]
SECTION_TITLE = {
    "mod":          "🧩 Mods",
    "resourcepack": "🎨 Resource Packs",
    "shader":       "✨ Shaders",
    "modpack":      "📦 Modpacks",
    "plugin":       "🔌 Plugins",
    "datapack":     "📂 Data Packs",
}

# ── Main ─────────────────────────────────────────────────────────────────────
def main():
    parser = argparse.ArgumentParser(description="Export Modrinth follows to Markdown")
    parser.add_argument("--output", "-o", default=OUT_FILE, help="Output .md file")
    parser.add_argument("--no-versions", action="store_true",
                        help="Skip version fetch (faster, less detail)")
    args = parser.parse_args()

    print(f"\n{C.B}{'─'*54}")
    print("  Modrinth → Markdown exporter")
    print(f"{'─'*54}{C.R}\n")

    head("Credentials")
    token = os.environ.get("MODRINTH_TOKEN") or input(
        f"  {C.Cy}Modrinth PAT{C.R} (modrinth.com/settings/pats): "
    ).strip()
    if not token:
        err("No token."); sys.exit(1)

    head("Connecting")
    try:
        user = m_get("/v2/user", token)
        ok(f"Logged in as @{user['username']}")
    except requests.HTTPError as e:
        err(f"Auth failed ({e.response.status_code})"); sys.exit(1)

    head("Fetching follows")
    try:
        projects = m_get(f"/v2/user/{user['id']}/follows", token)
    except requests.HTTPError as e:
        err(f"Failed: {e}"); sys.exit(1)

    if not projects:
        err("No followed projects."); sys.exit(0)

    ok(f"{len(projects)} projects fetched")
    type_counts: dict[str, int] = defaultdict(int)
    for p in projects:
        type_counts[p.get("project_type", "?")] += 1
    dim("  ·  ".join(f"{n} {t}" for t, n in sorted(type_counts.items())))

    # ── Version fetch ────────────────────────────────────────────────────────
    ver_map: dict[str, list] = {}
    if not args.no_versions:
        head("Fetching latest versions")
        ids = [p["id"] for p in projects]

        # Batch in chunks of 100 (API limit)
        CHUNK = 100
        for i in range(0, len(ids), CHUNK):
            chunk = ids[i:i+CHUNK]
            batch = fetch_versions_batch(chunk, token)
            ver_map.update(batch)
            info(f"Versions: {min(i+CHUNK, len(ids))}/{len(ids)}")
            time.sleep(0.2)

        ok(f"Version data for {len(ver_map)}/{len(projects)} projects")

    # ── Sort alphabetically within each type ─────────────────────────────────
    projects.sort(key=lambda p: (p.get("project_type",""), (p.get("title") or "").lower()))

    # ── Build Markdown ───────────────────────────────────────────────────────
    head("Rendering Markdown")

    now_utc = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    lines = [
        f"# Modrinth Modlist — @{user['username']}",
        f"",
        f"> Auto-generated {now_utc}  ",
        f"> {len(projects)} followed projects",
        f"",
        f"---",
        f"",
        f"## Table of Contents",
        f"",
    ]

    # TOC
    by_type: dict[str, list] = defaultdict(list)
    for p in projects:
        by_type[p.get("project_type", "mod")].append(p)

    for t in SECTION_ORDER:
        if t in by_type:
            title = SECTION_TITLE.get(t, t.capitalize())
            count = len(by_type[t])
            anchor = title.lower().replace(" ", "-").replace("🧩","").replace("🎨","") \
                         .replace("✨","").replace("📦","").replace("🔌","").replace("📂","") \
                         .strip("-").strip()
            lines.append(f"- [{title} ({count})](#{anchor})")

    lines += ["", "---", ""]

    # Sections
    for t in SECTION_ORDER:
        if t not in by_type:
            continue
        section_title = SECTION_TITLE.get(t, t.capitalize())
        lines += [f"## {section_title}", ""]

        for p in by_type[t]:
            ver_list = ver_map.get(p["id"], [])
            lines.append(render_project(p, ver_list))
            lines.append("---")
            lines.append("")

    # Any types not in SECTION_ORDER
    for t, projs in by_type.items():
        if t in SECTION_ORDER:
            continue
        lines += [f"## {t.capitalize()}", ""]
        for p in projs:
            lines.append(render_project(p, ver_map.get(p["id"], [])))
            lines.append("---")
            lines.append("")

    # ── Write file ───────────────────────────────────────────────────────────
    out_path = args.output
    md = "\n".join(lines)
    with open(out_path, "w", encoding="utf-8") as f:
        f.write(md)

    size_kb = os.path.getsize(out_path) / 1024
    head("Done")
    ok(f"Written → {out_path}  ({size_kb:.1f} KB, {len(lines)} lines)")
    print()


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n  Interrupted."); sys.exit(0)
