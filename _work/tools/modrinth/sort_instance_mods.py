#!/usr/bin/env python3
"""
Sort current instance mods by Minecraft version support.

The script:
- hashes active local .jar files from the current instance;
- resolves matching Modrinth versions via /v2/version_files;
- checks project version support for 1.21.1, 1.20.1, and 1.21.2+;
- writes local catalog folders under _work/mods/modrinth_version_sort;
- optionally creates Modrinth collections for matched projects.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import sys
import time
from collections import defaultdict
from dataclasses import dataclass, asdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any
from urllib.parse import quote

import requests


ROOT = Path(r"C:\Users\godbless\Desktop\dsds")
INSTANCE_MODS = Path(
    r"C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods"
)
OUT_DIR = ROOT / "_work" / "mods" / "modrinth_version_sort"
API_V2 = "https://api.modrinth.com/v2"
API_V3 = "https://api.modrinth.com/v3"
UA = "Codex-dsds-modrinth-version-sort/1.0 (m-fedurin)"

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


@dataclass
class LocalJar:
    file_name: str
    path: str
    size: int
    sha512: str


def token_from_env() -> str:
    token = os.environ.get("MODRINTH_TOKEN", "")
    return token.strip()


def headers(token: str = "") -> dict[str, str]:
    h = {"User-Agent": UA}
    if token:
        h["Authorization"] = token
    return h


def request_json(method: str, url: str, token: str = "", **kwargs: Any) -> Any:
    response = requests.request(method, url, headers=headers(token), timeout=30, **kwargs)
    response.raise_for_status()
    if response.content:
        return response.json()
    return None


def parse_mc_version(value: str) -> tuple[int, int, int] | None:
    match = re.fullmatch(r"(\d+)\.(\d+)(?:\.(\d+))?", value)
    if not match:
        return None
    return (int(match.group(1)), int(match.group(2)), int(match.group(3) or 0))


def version_hits_target(game_versions: list[str], target_key: str) -> bool:
    target = TARGETS[target_key]
    target_version = target["version"]
    for raw in game_versions:
        parsed = parse_mc_version(raw)
        if parsed is None:
            continue
        if target["kind"] == "exact" and parsed == target_version:
            return True
        if target["kind"] == "min" and parsed >= target_version:
            return True
    return False


def latest_matching_version(
    versions: list[dict[str, Any]], target_key: str, preferred_loaders: set[str] | None = None
) -> dict[str, Any] | None:
    matched = [v for v in versions if version_hits_target(v.get("game_versions", []), target_key)]
    if not matched:
        return None
    if preferred_loaders:
        preferred = [v for v in matched if preferred_loaders & set(v.get("loaders") or [])]
        if preferred:
            matched = preferred
    matched.sort(key=lambda v: v.get("date_published", ""), reverse=True)
    return matched[0]


def safe_name(value: str) -> str:
    value = re.sub(r'[<>:"/\\|?*\x00-\x1f]', "_", value)
    value = re.sub(r"\s+", " ", value).strip()
    return value[:120] or "project"


def sha512_file(path: Path) -> str:
    digest = hashlib.sha512()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def active_jars() -> list[LocalJar]:
    result = []
    for path in sorted(INSTANCE_MODS.glob("*.jar"), key=lambda p: p.name.lower()):
        result.append(
            LocalJar(
                file_name=path.name,
                path=str(path),
                size=path.stat().st_size,
                sha512=sha512_file(path),
            )
        )
    return result


def disabled_files() -> list[str]:
    return sorted(p.name for p in INSTANCE_MODS.glob("*.disabled"))


def resolve_hashes(jars: list[LocalJar], token: str) -> dict[str, dict[str, Any]]:
    resolved: dict[str, dict[str, Any]] = {}
    hashes = [j.sha512 for j in jars]
    for i in range(0, len(hashes), 80):
        chunk = hashes[i : i + 80]
        body = {"hashes": chunk, "algorithm": "sha512"}
        data = request_json("POST", f"{API_V2}/version_files", token, json=body)
        if isinstance(data, dict):
            resolved.update(data)
        time.sleep(0.15)
    return resolved


def fetch_project(project_id: str, token: str) -> dict[str, Any]:
    return request_json("GET", f"{API_V2}/project/{project_id}", token)


def fetch_versions(project_id: str, token: str) -> list[dict[str, Any]]:
    data = request_json("GET", f"{API_V2}/project/{project_id}/version", token)
    return data if isinstance(data, list) else []


def first_file_url(version: dict[str, Any]) -> str:
    files = version.get("files") or []
    primary = [f for f in files if f.get("primary")]
    pick = (primary or files or [{}])[0]
    return pick.get("url", "")


def project_url(project: dict[str, Any]) -> str:
    ptype = project.get("project_type") or "mod"
    slug = project.get("slug") or project.get("id")
    return f"https://modrinth.com/{ptype}/{slug}"


def write_url_file(path: Path, url: str) -> None:
    path.write_text(f"[InternetShortcut]\nURL={url}\n", encoding="utf-8")


def render_target_md(target_key: str, entries: list[dict[str, Any]], unmatched: list[LocalJar]) -> str:
    target = TARGETS[target_key]["title"]
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    lines = [
        f"# dsds mods for Minecraft {target}",
        "",
        f"> Generated {now} from the active local instance and Modrinth metadata.",
        "",
        "| Mod | Local jar | Latest matching Modrinth version | Loaders | Client | Server | Link |",
        "|---|---|---|---|---|---|---|",
    ]
    for entry in entries:
        project = entry["project"]
        local = entry["local"]
        version = entry["targets"][target_key]["version"]
        title = project.get("title") or project.get("slug") or project.get("id")
        loaders = ", ".join(version.get("loaders") or [])
        version_label = version.get("version_number") or version.get("name") or version.get("id")
        lines.append(
            "| {title} | `{jar}` | `{version}` | {loaders} | {client} | {server} | [Modrinth]({url}) |".format(
                title=title.replace("|", "\\|"),
                jar=local["file_name"],
                version=str(version_label).replace("|", "\\|"),
                loaders=loaders.replace("|", "\\|") or "-",
                client=project.get("client_side", "unknown"),
                server=project.get("server_side", "unknown"),
                url=project_url(project),
            )
        )

    if target_key == "1.21.1" and unmatched:
        lines += [
            "",
            "## Local jars without Modrinth hash match",
            "",
            "These are present in the current 1.21.1 instance but were not matched to a Modrinth version by SHA-512.",
            "",
            "| Local jar | Size |",
            "|---|---:|",
        ]
        for jar in unmatched:
            lines.append(f"| `{jar.file_name}` | {jar.size} |")

    lines.append("")
    return "\n".join(lines)


def render_main_md(
    by_target: dict[str, list[dict[str, Any]]],
    unmatched: list[LocalJar],
    disabled: list[str],
    collection_urls: dict[str, str],
) -> str:
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    lines = [
        "# dsds Modrinth version sort",
        "",
        f"> Generated {now}. Source: active jars in `{INSTANCE_MODS}`.",
        "",
        "## Summary",
        "",
        "| Bucket | Matched Modrinth projects | Modrinth collection | Local folder |",
        "|---|---:|---|---|",
    ]
    for key, target in TARGETS.items():
        url = collection_urls.get(key, "")
        url_text = f"[collection]({url})" if url else "-"
        folder = OUT_DIR / target["folder"]
        lines.append(f"| {target['title']} | {len(by_target[key])} | {url_text} | `{folder}` |")

    lines += [
        "",
        f"- Active local jars: `{sum(1 for _ in INSTANCE_MODS.glob('*.jar'))}`",
        f"- Unmatched active jars: `{len(unmatched)}`",
        f"- Disabled/rollback files not sorted: `{len(disabled)}`",
        "",
        "## 1.21.1 Full List",
        "",
        "See also: `MODS_1.21.1.md`.",
        "",
    ]

    for entry in by_target["1.21.1"]:
        project = entry["project"]
        local = entry["local"]
        version = entry["targets"]["1.21.1"]["version"]
        title = project.get("title") or project.get("slug") or project.get("id")
        lines.append(
            f"- [{title}]({project_url(project)}) - `{local['file_name']}` - `{version.get('version_number') or version.get('id')}`"
        )

    if unmatched:
        lines += [
            "",
            "### Local-only / unmatched in 1.21.1",
            "",
        ]
        for jar in unmatched:
            lines.append(f"- `{jar.file_name}`")

    if disabled:
        lines += [
            "",
            "## Disabled Files",
            "",
        ]
        for name in disabled:
            lines.append(f"- `{name}`")

    lines.append("")
    return "\n".join(lines)


def write_catalogs(
    entries: list[dict[str, Any]],
    unmatched: list[LocalJar],
    disabled: list[str],
    collection_urls: dict[str, str],
) -> dict[str, list[dict[str, Any]]]:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    by_target: dict[str, list[dict[str, Any]]] = {}

    for key, target in TARGETS.items():
        target_entries = [e for e in entries if key in e["targets"]]
        target_entries.sort(key=lambda e: (e["project"].get("title") or e["local"]["file_name"]).lower())
        by_target[key] = target_entries

        folder = OUT_DIR / target["folder"]
        links = folder / "links"
        local_jars = folder / "local_jars"
        folder.mkdir(parents=True, exist_ok=True)
        links.mkdir(exist_ok=True)
        local_jars.mkdir(exist_ok=True)

        for old in links.glob("*.url"):
            old.unlink()
        for old in local_jars.glob("*.jar"):
            old.unlink()

        for entry in target_entries:
            project = entry["project"]
            title = project.get("title") or project.get("slug") or project.get("id")
            link_path = links / f"{safe_name(title)}.url"
            write_url_file(link_path, project_url(project))

            local_version = entry.get("local_version") or {}
            if version_hits_target(local_version.get("game_versions", []), key):
                src = Path(entry["local"]["path"])
                if src.exists():
                    shutil.copy2(src, local_jars / src.name)

        (folder / "projects.json").write_text(
            json.dumps(
                [
                    {
                        "project_id": e["project"]["id"],
                        "slug": e["project"].get("slug"),
                        "title": e["project"].get("title"),
                        "local_jar": e["local"]["file_name"],
                        "modrinth": project_url(e["project"]),
                        "latest_matching_version": e["targets"][key]["version"].get("version_number"),
                        "latest_matching_file_url": first_file_url(e["targets"][key]["version"]),
                        "loaders": e["targets"][key]["version"].get("loaders", []),
                        "game_versions": e["targets"][key]["version"].get("game_versions", []),
                    }
                    for e in target_entries
                ],
                indent=2,
                ensure_ascii=False,
            ),
            encoding="utf-8",
        )

        (folder / "MODS.md").write_text(render_target_md(key, target_entries, unmatched), encoding="utf-8")

    (OUT_DIR / "MODS_1.21.1.md").write_text(
        render_target_md("1.21.1", by_target["1.21.1"], unmatched), encoding="utf-8"
    )
    (OUT_DIR / "sort_summary.json").write_text(
        json.dumps(
            {
                "generated_at": datetime.now(timezone.utc).isoformat(),
                "source_mods": str(INSTANCE_MODS),
                "counts": {k: len(v) for k, v in by_target.items()},
                "unmatched": [asdict(j) for j in unmatched],
                "disabled": disabled,
                "collections": collection_urls,
            },
            indent=2,
            ensure_ascii=False,
        ),
        encoding="utf-8",
    )
    (OUT_DIR / "README.md").write_text(render_main_md(by_target, unmatched, disabled, collection_urls), encoding="utf-8")

    return by_target


def existing_collections(token: str, username: str) -> dict[str, dict[str, Any]]:
    data = request_json("GET", f"{API_V3}/user/{quote(username)}/collections", token)
    if not isinstance(data, list):
        return {}
    return {c.get("name", ""): c for c in data}


def create_collections(
    by_target: dict[str, list[dict[str, Any]]],
    token: str,
    username: str,
    dry_run: bool,
) -> dict[str, str]:
    if not token:
        return {}

    existing = existing_collections(token, username)
    urls: dict[str, str] = {}
    for key, entries in by_target.items():
        if not entries:
            continue
        title = TARGETS[key]["title"]
        name = f"dsds active mods - {title}"
        project_ids = sorted({e["project"]["id"] for e in entries})

        if name in existing:
            cid = existing[name].get("id")
            urls[key] = f"https://modrinth.com/collection/{cid}"
            continue

        if dry_run:
            continue

        body = {
            "name": name,
            "description": f"Active dsds local instance mods that have Modrinth project support for Minecraft {title}. Generated by Codex.",
            "projects": project_ids,
        }
        created = request_json("POST", f"{API_V3}/collection", token, json=body)
        cid = created.get("id")
        if cid:
            urls[key] = f"https://modrinth.com/collection/{cid}"
        time.sleep(0.35)

    return urls


def build_entries(token: str) -> tuple[list[dict[str, Any]], list[LocalJar], list[str]]:
    jars = active_jars()
    hash_matches = resolve_hashes(jars, token)

    projects: dict[str, dict[str, Any]] = {}
    versions_by_project: dict[str, list[dict[str, Any]]] = {}
    entries: list[dict[str, Any]] = []
    unmatched: list[LocalJar] = []

    for jar in jars:
        local_version = hash_matches.get(jar.sha512)
        if not local_version:
            unmatched.append(jar)
            continue

        project_id = local_version["project_id"]
        if project_id not in projects:
            projects[project_id] = fetch_project(project_id, token)
            versions_by_project[project_id] = fetch_versions(project_id, token)
            time.sleep(0.12)

        target_info: dict[str, dict[str, Any]] = {}
        preferred_loaders = set(local_version.get("loaders") or [])
        for key in TARGETS:
            version = latest_matching_version(versions_by_project[project_id], key, preferred_loaders)
            if version:
                target_info[key] = {"version": version}

        if target_info:
            entries.append(
                {
                    "local": asdict(jar),
                    "local_version": local_version,
                    "project": projects[project_id],
                    "targets": target_info,
                }
            )

    entries.sort(key=lambda e: (e["project"].get("title") or e["local"]["file_name"]).lower())
    return entries, unmatched, disabled_files()


def main() -> int:
    parser = argparse.ArgumentParser(description="Sort current local mods by Modrinth version support")
    parser.add_argument("--no-modrinth-write", action="store_true", help="Do not create collections on Modrinth")
    parser.add_argument("--username", default="m-fedurin", help="Modrinth username for collection lookup")
    args = parser.parse_args()

    token = token_from_env()
    if not token:
        print("MODRINTH_TOKEN is not set in this process.", file=sys.stderr)
        return 2

    user = request_json("GET", f"{API_V2}/user", token)
    print(f"Authenticated as {user.get('username')} ({user.get('id')})")

    entries, unmatched, disabled = build_entries(token)
    print(f"Matched active jars to Modrinth: {len(entries)}")
    print(f"Unmatched active jars: {len(unmatched)}")

    empty_urls = {k: "" for k in TARGETS}
    by_target = write_catalogs(entries, unmatched, disabled, empty_urls)
    collection_urls = create_collections(
        by_target=by_target,
        token=token,
        username=args.username,
        dry_run=args.no_modrinth_write,
    )
    write_catalogs(entries, unmatched, disabled, collection_urls)

    print("Buckets:")
    for key, items in by_target.items():
        print(f"  {TARGETS[key]['title']}: {len(items)}")
    if collection_urls:
        print("Collections:")
        for key, url in collection_urls.items():
            print(f"  {TARGETS[key]['title']}: {url}")
    print(f"Output: {OUT_DIR}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
