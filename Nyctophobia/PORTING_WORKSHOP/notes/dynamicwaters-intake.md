# Dynamic Waters 11.0.0 Intake

<!-- tags: notes, mod:dynamic-waters, dynamic-waters, water, porting, neoforge, mc-1.21.1 -->

Source jar: `PORTING_WORKSHOP/dist/dynamicwaters-11.0.0.jar`

## Verdict

Native NeoForge 1.21.1 port feasibility: about 60%.

This is possible, but it is a high-risk worldgen/fluid port, not a small loader migration. The mod is already Forge 1.20.1, so registries, config, packets, commands, resources, particles, sounds, and data packs are mostly mechanical to move to NeoForge. The hard part is that the main behavior depends on many mixins into fragile Minecraft internals.

If the target is a trimmed vanilla-world-only build without optional Modern Beta/Tectonic/Lithosphere/Larion compatibility, feasibility is closer to 65%. A faithful full behavior port with all compat preserved is closer to 50-55%.

## What The Jar Contains

- Forge 1.20.1 metadata, `javafml` loader `[47,)`, Minecraft `[1.20.1,1.21)`.
- Mod id: `dynamicwaters`.
- License in metadata: `All Rights Reserved`.
- Core river algorithm in `HydrologyManager` and path/noise classes.
- Custom river water fluid/block, flow property, particles, sound, commands, packet sync.
- Built-in resource packs for vanilla and compat terrain density functions.
- Forge biome modifier for fish spawns.

## Major Risk Points

- `NoiseChunkGeneratorMixin` injects into surface building and carver phases, then rewrites terrain, water, riverbeds, and structure protection. This is the highest-risk 1.21.1 port area.
- `ModernBetaChunkGeneratorMixin` is optional compat and should be deferred or removed in a first port.
- `FlowingFluidMixin` changes water flow vector behavior. This is central to the mod and likely needs careful remapping.
- `EntityMixin`, `LivingEntityMixin`, and `ItemEntityMixin` push entities/items/boats with river current.
- `NoiseGeneratorSettingsMixin` rewrites ridge density functions/noise router behavior.
- `WorldCarverMixin` and `CanyonCarverMixin` protect generated rivers from cave/canyon carving. The canyon mixin currently cancels canyon carving outright.
- `StructureMixin` cancels structures too close to rivers.
- `TreeFeatureMixin` blocks trees inside river paths.
- `WaterParticleMixin` adds client river particles and ambient sound.

## Recommended Port Path

1. Create a clean NeoForge 1.21.1 project.
2. Port metadata, registries, config, commands, packets, sounds, particles, tags, and data resources.
3. Port `HydrologyManager` and river path/noise classes with Mojang 1.21.1 mappings.
4. Get a no-mixin boot first where the mod loads and commands/config exist.
5. Add river water fluid/block and tags.
6. Add low-risk mixins/events: item/entity pushing, client particles/sound, tree blocking.
7. Add `FlowingFluidMixin`.
8. Add terrain generation mixins last: `NoiseChunkGeneratorMixin`, carver protection, structure protection, noise router edits.
9. Only after vanilla worldgen is stable, revisit optional compat packs and `ModernBetaChunkGeneratorMixin`.

## Test Focus

- Game boots to menu.
- Dedicated server boots.
- New Overworld creates without registry/datapack errors.
- New chunks generate without crash while flying/pregenerating.
- Rivers carve correctly at multiple distances from spawn.
- Fluids push player/items/mobs consistently.
- Structures and trees do not generate inside river paths.
- Optional compat should be tested separately, not mixed into the first validation pass.
