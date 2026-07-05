# Resource-Pack Guide For Sodium Core Shader Support 1.3.4

This note is scoped to `1.3.4-sodium0.6.13-neoforge`.

## Main Idea

Sodium Core Shader Support lets resource packs replace Sodium's own shaders through resource-pack files. It does not automatically make vanilla core-shader packs compatible with Sodium. A pack must include Sodium shader files and should declare the Sodium/Minecraft versions it supports.

## Shader Paths

Sodium shader overrides belong under:

```text
assets/sodium/shaders/
```

Common files from Sodium's shader tree:

```text
assets/sodium/shaders/clouds.fsh
assets/sodium/shaders/clouds.vsh
assets/sodium/shaders/blocks/block_layer_opaque.fsh
assets/sodium/shaders/blocks/block_layer_opaque.vsh
assets/sodium/shaders/include/fog.glsl
assets/sodium/shaders/include/chunk_material.glsl
assets/sodium/shaders/include/chunk_matrices.glsl
assets/sodium/shaders/include/chunk_vertex.glsl
```

For block and block-entity visuals, `blocks/block_layer_opaque.vsh` and `blocks/block_layer_opaque.fsh` are usually the key files.

## Render-Pass Defines In 1.3.4

The `1.3.4` code adds these defines to `block_layer_opaque` shader constants depending on Sodium's terrain render pass:

```glsl
#ifdef RENDER_PASS_SOLID
    // solid blocks
#endif

#ifdef RENDER_PASS_CUTOUT
    // leaves, grass, glass-like cutouts
#endif

#ifdef RENDER_PASS_TRANSLUCENT
    // water, honey, slime, real transparency
#endif
```

Do not rely on the global `SODIUM_CORE_SHADER_SUPPORT` define for this version. Upstream documents it as available from `1.3.8` for Minecraft `>= 1.21.2`.

## Compatibility File

Put the compatibility declaration here:

```text
assets/sodiumcoreshadersupport/versions.json
```

Shape:

```json
{
  "supported-versions": {
    "1.21.4": ["<exact Sodium mod version string>"]
  }
}
```

Important: the mod compares strings exactly against the installed Sodium mod version reported by the loader. The dependency coordinates in `gradle.properties` look like `mc1.21.4-0.6.13`, but that is not guaranteed to be the runtime mod version string used in `versions.json`. Verify the exact value from the installed Sodium jar metadata or game logs before shipping a pack.

## What Happens Without Valid Compatibility Info

From the `1.3.4` source behavior:

- If Sodium is not installed, the pack is considered compatible.
- If the resource pack does not contain `assets/minecraft/shaders`, it is considered compatible.
- If the pack contains vanilla shader overrides but no `assets/sodiumcoreshadersupport/versions.json`, the user gets a warning and can enable anyway.
- If `versions.json` is malformed, the user gets a warning and can enable anyway.
- If `versions.json` exists but does not match the current Minecraft and Sodium version, the user gets a compatibility warning and can enable anyway.

## Imports

Sodium shaders can import shared logic from `assets/minecraft/shaders`:

```glsl
#import <minecraft:include/test.glsl>
```

This is useful for sharing GLSL logic between vanilla core shaders and Sodium shader replacements.

## Features Not In 1.3.4

Avoid these unless the mod is upgraded:

- `SODIUM_CORE_SHADER_SUPPORT` define: `1.3.8+`.
- `u_GameTime` in Sodium chunk shaders: `1.4.0+`.
- `u_SunAngle` and culling toggles in `versions.json`: `1.5.0+`.

