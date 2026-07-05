#!/usr/bin/env python3
"""
Sort all Modrinth followed projects by Minecraft version support.

Source: GET /v2/user/{id}/follows
Targets: 1.21.1, 1.20.1, 1.21.2+
Output: _work/mods/modrinth_followed_version_sort
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
import time
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any
from urllib.parse import quote

import requests


ROOT = Path(r"C:\Users\godbless\Desktop\dsds")
OUT_DIR = ROOT / "_work" / "mods" / "modrinth_followed_version_sort"
API_V2 = "https://api.modrinth.com/v2"
API_V3 = "https://api.modrinth.com/v3"
UA = "Codex-dsds-followed-version-sort/1.0 (m-fedurin)"

TARGETS = {
    "1.21.1": {"title": "1.21.1", "folder": "1.21.1", "kind": "exact", "version": (1, 21, 1)},
    "1.20.1": {"title": "1.20.1", "folder": "1.20.1", "kind": "exact", "version": (1, 20, 1)},
    "1.21.2_plus": {
        "title": "1.21.2+",
        "folder": "1.21.2_plus",
        "kind": "min",
        "version": (1, 21, 2),
    },
}

TYPE_PATH = {
    "mod": "mod",
    "resourcepack": "resourcepack",
    "shader": "shader",
    "modpack": "modpack",
    "plugin": "plugin",
    "datapack": "datapack",
    "project": "project",
}


def token_from_env() -> str:
    return os.environ.get("MODRINTH_TOKEN", "").strip()


def headers(token: str = "") -> dict[str, str]:
    result = {"User-Agent": UA}
    if token:
        result["Authorization"] = token
    return result


def request_json(method: str, url: str, token: str = "", **kwargs: Any) -> Any:
    response = requests.request(method, url, headers=headers(token), timeout=40, **kwargs)
    response.raise_for_status()
    if response.content:
        return response.json()
    return None


def parse_mc_version(value: str) -> tuple[int, int, int] | None:
    match = re.fullmatch(r"(\d+)\.(\d+)(?:\.(\d+))?", value)
    if not match:
        return None
    return (int(match.group(1)), int(match.group(2)), int(match.group(3) or 0))


def supports_target(project: dict[str, Any], target_key: str) -> bool:
    target = TARGETS[target_key]
    wanted = target["version"]
    for raw in project.get("game_versions", []) or []:
        parsed = parse_mc_version(raw)
        if parsed is None:
            continue
        if target["kind"] == "exact" and parsed == wanted:
            return True
        if target["kind"] == "min" and parsed >= wanted:
            return True
    return False


def safe_name(value: str) -> str:
    value = re.sub(r'[<>:"/\\|?*\x00-\x1f]', "_", value)
    value = re.sub(r"\s+", " ", value).strip()
    return value[:120] or "project"


def project_url(project: dict[str, Any]) -> str:
    ptype = TYPE_PATH.get(project.get("project_type") or "mod", project.get("project_type") or "project")
    slug = project.get("slug") or project.get("id")
    return f"https://modrinth.com/{ptype}/{slug}"


def compact_versions(versions: list[str]) -> str:
    if not versions:
        return "-"
    parsed_pairs = []
    other = []
    for value in versions:
        parsed = parse_mc_version(value)
        if parsed:
            parsed_pairs.append((parsed, value))
        else:
            other.append(value)
    parsed_pairs.sort(key=lambda item: item[0])
    ordered = [value for _, value in parsed_pairs] + sorted(other)
    if len(ordered) <= 8:
        return ", ".join(ordered)
    return f"{ordered[0]} ... {ordered[-1]} ({len(ordered)} versions)"


def write_url_file(path: Path, url: str) -> None:
    path.write_text(f"[InternetShortcut]\nURL={url}\n", encoding="utf-8")


def fetch_followed(token: str) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    user = request_json("GET", f"{API_V2}/user", token)
    projects = request_json("GET", f"{API_V2}/user/{quote(user['id'])}/follows", token)
    if not isinstance(projects, list):
        projects = []
    projects.sort(key=lambda p: ((p.get("title") or p.get("slug") or p.get("id") or "").lower()))
    return user, projects


def bucket_projects(projects: list[dict[str, Any]]) -> dict[str, list[dict[str, Any]]]:
    buckets: dict[str, list[dict[str, Any]]] = {}
    for key in TARGETS:
        buckets[key] = [p for p in projects if supports_target(p, key)]
    return buckets


def render_target_md(target_key: str, projects: list[dict[str, Any]]) -> str:
    title = TARGETS[target_key]["title"]
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    lines = [
        f"# Followed projects for Minecraft {title}",
        "",
        f"> Generated {now} from all Modrinth followed projects.",
        "",
        f"Total: **{len(projects)}**",
        "",
        "| Project | Type | Loaders | Client | Server | Game versions | Link |",
        "|---|---|---|---|---|---|---|",
    ]
    for p in projects:
        title_text = (p.get("title") or p.get("slug") or p.get("id") or "-").replace("|", "\\|")
        loaders = ", ".join(p.get("loaders") or []) or "-"
        game_versions = compact_versions(p.get("game_versions") or []).replace("|", "\\|")
        lines.append(
            "| {title} | {ptype} | {loaders} | {client} | {server} | {versions} | [Modrinth]({url}) |".format(
                title=title_text,
                ptype=p.get("project_type", "-"),
                loaders=loaders.replace("|", "\\|"),
                client=p.get("client_side", "unknown"),
                server=p.get("server_side", "unknown"),
                versions=game_versions,
                url=project_url(p),
            )
        )
    lines.append("")
    return "\n".join(lines)


def render_readme(
    user: dict[str, Any],
    projects: list[dict[str, Any]],
    buckets: dict[str, list[dict[str, Any]]],
    collection_urls: dict[str, str],
) -> str:
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    type_counts = defaultdict(int)
    for p in projects:
        type_counts[p.get("project_type", "unknown")] += 1

    lines = [
        "# Modrinth followed projects version sort",
        "",
        f"> Generated {now} from Modrinth follows for `@{user.get('username')}`.",
        "",
        "## Summary",
        "",
        f"- Followed projects total: `{len(projects)}`",
        "- Types: " + ", ".join(f"`{k}={v}`" for k, v in sorted(type_counts.items())),
        "",
        "| Bucket | Projects | Modrinth collection | Local folder |",
        "|---|---:|---|---|",
    ]
    for key, meta in TARGETS.items():
        url = collection_urls.get(key, "")
        url_text = f"[collection]({url})" if url else "-"
        lines.append(f"| {meta['title']} | {len(buckets[key])} | {url_text} | `{OUT_DIR / meta['folder']}` |")

    lines += [
        "",
        "## Files",
        "",
        "- `MODS_1.21.1.md` - full markdown list for followed projects supporting Minecraft 1.21.1.",
        "- `sort_summary.json` - machine-readable summary.",
        "- `<version>/projects.json` - project metadata for a version bucket.",
        "- `<version>/links/*.url` - Windows URL shortcuts to Modrinth pages.",
        "",
    ]
    return "\n".join(lines)


def write_outputs(
    user: dict[str, Any],
    projects: list[dict[str, Any]],
    buckets: dict[str, list[dict[str, Any]]],
    collection_urls: dict[str, str],
) -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)

    for key, meta in TARGETS.items():
        folder = OUT_DIR / meta["folder"]
        links = folder / "links"
        folder.mkdir(parents=True, exist_ok=True)
        links.mkdir(exist_ok=True)

        for old in links.glob("*.url"):
            old.unlink()

        sorted_projects = sorted(buckets[key], key=lambda p: (p.get("title") or p.get("slug") or p["id"]).lower())
        for p in sorted_projects:
            write_url_file(links / f"{safe_name(p.get('title') or p.get('slug') or p['id'])}.url", project_url(p))

        (folder / "projects.json").write_text(
            json.dumps(sorted_projects, indent=2, ensure_ascii=False),
            encoding="utf-8",
        )
        (folder / "MODS.md").write_text(render_target_md(key, sorted_projects), encoding="utf-8")

    (OUT_DIR / "MODS_1.21.1.md").write_text(
        render_target_md("1.21.1", sorted(buckets["1.21.1"], key=lambda p: (p.get("title") or p.get("slug") or p["id"]).lower())),
        encoding="utf-8",
    )
    (OUT_DIR / "README.md").write_text(render_readme(user, projects, buckets, collection_urls), encoding="utf-8")
    (OUT_DIR / "sort_summary.json").write_text(
        json.dumps(
            {
                "generated_at": datetime.now(timezone.utc).isoformat(),
                "source": "Modrinth followed projects",
                "user": {"id": user.get("id"), "username": user.get("username")},
                "total_followed": len(projects),
                "counts": {k: len(v) for k, v in buckets.items()},
                "type_counts": dict(sorted((p.get("project_type", "unknown"), 0) for p in [])),
                "collections": collection_urls,
            },
            indent=2,
            ensure_ascii=False,
        ),
        encoding="utf-8",
    )

    summary = json.loads((OUT_DIR / "sort_summary.json").read_text(encoding="utf-8"))
    type_counts = defaultdict(int)
    for p in projects:
        type_counts[p.get("project_type", "unknown")] += 1
    summary["type_counts"] = dict(sorted(type_counts.items()))
    (OUT_DIR / "sort_summary.json").write_text(json.dumps(summary, indent=2, ensure_ascii=False), encoding="utf-8")


def existing_collections(token: str, username: str) -> dict[str, dict[str, Any]]:
    data = request_json("GET", f"{API_V3}/user/{quote(username)}/collections", token)
    if not isinstance(data, list):
        return {}
    return {c.get("name", ""): c for c in data}


def create_collections(
    token: str,
    username: str,
    buckets: dict[str, list[dict[str, Any]]],
    dry_run: bool,
) -> dict[str, str]:
    existing = existing_collections(token, username)
    urls: dict[str, str] = {}

    for key, projects in buckets.items():
        title = TARGETS[key]["title"]
        name = f"Followed projects - {title}"
        if name in existing:
            cid = existing[name].get("id")
            if cid:
                urls[key] = f"https://modrinth.com/collection/{cid}"
            continue

        if dry_run or not projects:
            continue

        body = {
            "name": name,
            "description": f"All @m-fedurin followed Modrinth projects that support Minecraft {title}. Generated by Codex.",
            "projects": sorted({p["id"] for p in projects}),
        }
        created = request_json("POST", f"{API_V3}/collection", token, json=body)
        cid = created.get("id")
        if cid:
            urls[key] = f"https://modrinth.com/collection/{cid}"
        time.sleep(0.35)

    return urls


def main() -> int:
    parser = argparse.ArgumentParser(description="Sort all Modrinth followed projects by Minecraft version")
    parser.add_argument("--no-modrinth-write", action="store_true", help="Do not create Modrinth collections")
    parser.add_argument("--username", default="m-fedurin", help="Username for collection lookup")
    args = parser.parse_args()

    token = token_from_env()
    if not token:
        print("MODRINTH_TOKEN is not set.", file=sys.stderr)
        return 2

    user, projects = fetch_followed(token)
    buckets = bucket_projects(projects)
    collection_urls = create_collections(token, args.username, buckets, args.no_modrinth_write)
    write_outputs(user, projects, buckets, collection_urls)

    print(f"Authenticated as {user.get('username')} ({user.get('id')})")
    print(f"Followed projects: {len(projects)}")
    for key, items in buckets.items():
        print(f"  {TARGETS[key]['title']}: {len(items)}")
    if collection_urls:
        print("Collections:")
        for key, url in collection_urls.items():
            print(f"  {TARGETS[key]['title']}: {url}")
    print(f"Output: {OUT_DIR}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
