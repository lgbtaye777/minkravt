# Project Agent Notes

This workspace is a local reference pack for working with resource packs that replace Minecraft/Sodium core shaders through Sodium Core Shader Support.

## Primary Local References

- Upstream full git clone: `.upstream/SodiumCoreShaderSupport`
- Local documentation index: `docs/vendor/SodiumCoreShaderSupport/INDEX.md`
- Upstream current docs snapshot: `docs/vendor/SodiumCoreShaderSupport/upstream-current/`
- Target version docs and source snapshots: `docs/vendor/SodiumCoreShaderSupport/version-1.3.4-sodium0.6.13-neoforge/`
- Target resource-pack notes: `docs/vendor/SodiumCoreShaderSupport/RESOURCEPACK_GUIDE_1.3.4.md`
- Wiki status: `docs/vendor/SodiumCoreShaderSupport/WIKI_STATUS.md`

## User Target Version

The user said they use `1.3.4-sodium0.6.13-neoforge`.

Treat this as the `mod_version=1.3.4` generation that targets Sodium `0.6.13` on NeoForge. The upstream repository has no git tags or GitHub Releases, so use the commit snapshots below instead of assuming branch HEAD is still the user's version.

| Minecraft | Upstream branch | Commit | NeoForge | Sodium dependency |
| --- | --- | --- | --- | --- |
| 1.21.1 | `origin/1.21.1-multiloader` | `8ecd9203d6ecd585e2a695ee2bc6b251c4f09b48` | `21.1.145` | `mc1.21.1-0.6.13` |
| 1.21.3 | `origin/1.21.3-multiloader` | `1aa17db7d5bd9c9625299a6fbe33639c15a24c3d` | `21.3.66` | `mc1.21.3-0.6.13` |
| 1.21.4 | `origin/1.21.4-multiloader` | `1544bdfb562631d3cdfbc843a30128a5da0b0924` | `21.4.124` | `mc1.21.4-0.6.13` |
| 1.21.5 | `origin/1.21.5-multiloader` | `0e0faab1178a7d1a1582cb881a72e9f0e5f97590` | `21.5.26-beta` | `mc1.21.5-0.6.13` |

If a task depends on the exact Minecraft version and the user has not specified it, ask or infer from their resource pack/modpack files before changing shader compatibility data.

## Version Pitfalls

- Do not rely on current branch HEAD for `1.3.4-sodium0.6.13-neoforge`; some branches have moved to newer Sodium versions.
- The current upstream README documents newer features that are not in `1.3.4`.
- For `1.3.4`, only the render-pass defines below are added to Sodium's block shader constants:
  - `RENDER_PASS_SOLID`
  - `RENDER_PASS_CUTOUT`
  - `RENDER_PASS_TRANSLUCENT`
- Do not use these newer features unless the user upgrades:
  - `SODIUM_CORE_SHADER_SUPPORT` global define: introduced in `1.3.8` for Minecraft `>= 1.21.2`.
  - `u_GameTime`: introduced in `1.4.0`.
  - `u_SunAngle` and culling flags in `versions.json`: introduced in `1.5.0`.

## Resource-Pack Rules For This Mod

- Sodium shader overrides live under `assets/sodium/shaders/`.
- The most important block shaders are usually:
  - `assets/sodium/shaders/blocks/block_layer_opaque.vsh`
  - `assets/sodium/shaders/blocks/block_layer_opaque.fsh`
- Sodium also has:
  - `assets/sodium/shaders/clouds.vsh`
  - `assets/sodium/shaders/clouds.fsh`
  - `assets/sodium/shaders/include/fog.glsl`
  - `assets/sodium/shaders/include/chunk_material.glsl`
  - `assets/sodium/shaders/include/chunk_matrices.glsl`
  - `assets/sodium/shaders/include/chunk_vertex.glsl`
- Packs that overwrite vanilla shaders under `assets/minecraft/shaders` need `assets/sodiumcoreshadersupport/versions.json` if they want to avoid the compatibility warning.
- `versions.json` must contain a top-level object with `supported-versions`, mapping Minecraft version strings to arrays of Sodium version strings.
- The Sodium version strings must match the installed Sodium mod version reported at runtime. Do not guess from Maven artifact names alone; verify in logs, mod metadata, or the Sodium jar when precision matters.

Minimal shape:

```json
{
  "supported-versions": {
    "1.21.4": ["<exact Sodium mod version string>"]
  }
}
```

## How To Work In This Workspace

1. Start with `docs/vendor/SodiumCoreShaderSupport/INDEX.md`.
2. If the task is for the user's installed version, prefer `docs/vendor/SodiumCoreShaderSupport/version-1.3.4-sodium0.6.13-neoforge/<mc-version>/README.md`.
3. For actual behavior, inspect the matching snapshot's `CommonClass.java`, `MixinChunkShaderOptions.java`, `MixinShaderLoader.java`, and `MixinGLProgram.java`.
4. Use `.upstream/SodiumCoreShaderSupport` only when a full upstream history lookup is needed.
5. Keep notes and resource-pack guidance version-scoped. Avoid mixing current upstream-only features into `1.3.4` answers.

