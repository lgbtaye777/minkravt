# Nyctophobia NeoForge 1.21.1 porting plan

Chosen path: native NeoForge worldgen port.

Why this path:

- The target is only biome/worldgen content.
- Fog, client events, Fabric mixins, access transformers, and Connector are unnecessary for the first playable build.
- TerraBlender has a NeoForge 1.21.1 build: `1.21.1-4.1.0.8`.
- Native NeoForge keeps the modpack surface smaller than Fabric-through-Connector.

Initial scope:

- `haunted_forest`
- `eroded_haunted_forest`
- `haunted_lakes`

Deferred on purpose:

- custom fog;
- Fabric mixins;
- bone meal behavior mixin;
- ancient dead coral reef;
- deep dark forest;
- old Forge access transformer logic.

Next implementation steps:

1. Add NeoForge deferred registers for custom `Feature`, `StructureType`, and trunk placer types that the three selected biomes need.
2. Port configured and placed features from the Fabric 1.20.1 branch, but only the subset referenced by the three selected biomes.
3. Add TerraBlender region registration for the three biomes.
4. Copy and validate the three biome JSONs plus only their required feature/noise JSONs.
5. Run `gradlew build`, then `gradlew runClient` and generate a test world.
6. Only after stable generation, decide whether to add the remaining two biomes.

Fallback:

- Sinytra Connector exists for NeoForge 1.21.1, but current 1.21.1 builds are beta. Keep it as a comparison/debug route, not the main port.
