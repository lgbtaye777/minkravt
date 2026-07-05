# Sodium Core Shader Support Local Docs

Source repository: https://github.com/lni-dev/SodiumCoreShaderSupport

This folder contains local reference material for Sodium Core Shader Support, focused on resource packs that replace Sodium core shaders.

## What Was Downloaded

- A full upstream git clone is stored at `.upstream/SodiumCoreShaderSupport`.
- Current upstream documentation is copied into `upstream-current/`.
- Version-specific snapshots for `1.3.4-sodium0.6.13-neoforge` are stored in `version-1.3.4-sodium0.6.13-neoforge/`.
- The GitHub Wiki clone URL was checked, but the repository has no public/available Wiki git repository. See `WIKI_STATUS.md`.

## Current Upstream Docs

Read these for the latest upstream wording, but do not assume every feature applies to `1.3.4`.

- `upstream-current/README.md`
- `upstream-current/DEV.md`
- `upstream-current/CHANGELOG.md`
- `upstream-current/LICENSE`
- `upstream-current/NOTICE`

Current upstream HEAD at download time:

- Branch: `26.1`
- Commit: `8373d96956bd77e78492271c47271a6d4cd3d23d`
- Commit date: `2026-06-17`
- Subject: `updated to sodium 0.9.0-beta.1`

## Target Version Snapshots

The upstream repo has no tags and no GitHub Releases. These snapshots were selected from commits whose `gradle.properties` says `mod_version=1.3.4` and `mod_changelog=- updated to sodium 0.6.13`.

| Folder | Minecraft | Commit | NeoForge | Sodium dependency |
| --- | --- | --- | --- | --- |
| `version-1.3.4-sodium0.6.13-neoforge/mc1.21.1/` | `1.21.1` | `8ecd9203d6ecd585e2a695ee2bc6b251c4f09b48` | `21.1.145` | `mc1.21.1-0.6.13` |
| `version-1.3.4-sodium0.6.13-neoforge/mc1.21.3/` | `1.21.3` | `1aa17db7d5bd9c9625299a6fbe33639c15a24c3d` | `21.3.66` | `mc1.21.3-0.6.13` |
| `version-1.3.4-sodium0.6.13-neoforge/mc1.21.4/` | `1.21.4` | `1544bdfb562631d3cdfbc843a30128a5da0b0924` | `21.4.124` | `mc1.21.4-0.6.13` |
| `version-1.3.4-sodium0.6.13-neoforge/mc1.21.5/` | `1.21.5` | `0e0faab1178a7d1a1582cb881a72e9f0e5f97590` | `21.5.26-beta` | `mc1.21.5-0.6.13` |

Each snapshot includes:

- `README.md`
- `DEV.md`
- `gradle.properties`
- `common/src/main/java/de/linusdev/sodiumcoreshadersupport/CommonClass.java`
- `common/src/main/java/de/linusdev/sodiumcoreshadersupport/mixin/MixinChunkShaderOptions.java`
- `common/src/main/java/de/linusdev/sodiumcoreshadersupport/mixin/MixinShaderLoader.java`
- `common/src/main/java/de/linusdev/sodiumcoreshadersupport/mixin/MixinGLProgram.java`

## Fast Path For Resource-Pack Work

Use `RESOURCEPACK_GUIDE_1.3.4.md` first. Then open the matching Minecraft snapshot README and source files if behavior details matter.

