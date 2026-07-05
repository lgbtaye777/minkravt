# Nyctophobia -> NeoForge 1.21.1: port analysis

<!-- tags: notes, mod:nyctophobia, nyctophobia, porting, neoforge, mc-1.21.1, mixin, fabric-to-neoforge -->

## Local copies

- `Nyctophobia-FABRIC` cloned from `https://github.com/finallion/Nyctophobia-FABRIC.git`
- `Nyctophobia-FORGE` cloned from `https://github.com/finallion/Nyctophobia-FORGE.git`

## Source versions

- Fabric branch: Minecraft `1.20.1`, Fabric Loader `0.14.21`, Fabric API `0.83.1+1.20.1`, TerraBlender Fabric `3.0.0.164`.
- Forge branch: Minecraft/Forge dependency `1.19.3-44.0.30`, TerraBlender Forge `1.19.3-2.1.0.134`.

## Size and coupling

Fabric branch:

- 52 Java files, about 3788 Java lines.
- 13 Fabric-specific import hits.
- 5 TerraBlender import hits.
- 7 mixin-related hits.
- Direct registry/worldgen usage is heavy.

Forge branch:

- 47 Java files, about 3446 Java lines.
- 49 Forge-specific import hits.
- 4 TerraBlender import hits.
- 105 DeferredRegister / RegistryObject hits.
- 174 obfuscated `m_...` / `f_...` references.

## Build check

Both original builds currently stop before compiling code because the workspace has Java 21, while the repositories use old Gradle 7.3.x wrappers that cannot run on Java 21.

For a NeoForge 1.21.1 port, this is expected to be rewritten anyway:

- update Gradle wrapper and NeoForge Gradle plugin;
- move metadata to `META-INF/neoforge.mods.toml`;
- use Java 21 toolchain;
- update TerraBlender to a NeoForge 1.21.1-compatible build.

## Which branch is closer?

The Forge branch is closer to NeoForge structurally:

- already has Forge-style mod entrypoint with `@Mod`;
- already uses `DeferredRegister`, `RegistryObject`, `ForgeConfigSpec`;
- already replaced the Fabric fog mixin with a Forge client event;
- already uses a Forge-style biome modifier concept.

But it is not clean enough to port blindly:

- it is older, targeting 1.19.3 instead of Fabric branch's 1.20.1;
- it contains many obfuscated method/field names;
- it has an access transformer for old structure internals;
- some code looks partially decompiled or mid-port.

Best practical route:

1. Start from the Forge branch's NeoForge/Forge architecture.
2. Borrow newer worldgen definitions, biome code, and resources from the Fabric 1.20.1 branch where they are cleaner/newer.
3. Rebuild the project as a fresh NeoForge 1.21.1 project instead of incrementally patching the old Gradle files.

## Estimated chance of success

Recommended combined approach: about 70-75%.

Using only the Forge branch: about 62-68%.

Using only the Fabric branch: about 55-62%.

These estimates mean "successful playable port with the main biome/worldgen/fog functionality working", not "drop-in compile after changing versions". The mod is mostly worldgen/biome/features, so it is very portable in principle, but the 1.21.1 jump touches exactly the fragile areas: registries, bootstrap/datagen, biome modifiers, TerraBlender integration, and client fog hooks.

## Main risk areas

- Worldgen registries and bootstrap code need a 1.21.1 rewrite.
- TerraBlender API integration must be updated to the NeoForge artifact/version.
- Forge imports must become NeoForge imports.
- `mods.toml` must become NeoForge metadata.
- Obfuscated Forge code must be replaced with named 1.21.1 API calls.
- Fabric-only OmegaConfig must not be carried over; the Forge branch's `ForgeConfigSpec` style is a better base.
- Fabric mixins should be avoided where NeoForge events exist, especially fog.
- Structure registration and access transformer logic should be rechecked because 1.21.1 worldgen internals changed.

## Bottom line

Use the Forge repository as the base, but treat it as an architectural reference rather than a clean source tree. The safest port is a fresh NeoForge 1.21.1 project with selected Forge-side systems copied in, then worldgen/content refreshed from the newer Fabric branch.
