# Porting Playbook

<!-- tags: playbook, porting, mods, neoforge, mc-1.21.1, mixin, java -->

This is the default workflow for moving 1.20.1 Forge/Fabric mods to NeoForge 1.21.1.

## Phase 1: Intake

1. Collect repo links or jar/source zip.
2. Identify mod ID, package names, loader, Minecraft version, license, and dependencies.
3. List the features the pack actually needs.
4. Decide whether this is a native port, a minimal feature extraction, or a Connector candidate.

## Phase 2: Compare Sources

If both Forge and Fabric repos exist:

- Prefer Forge for event lifecycle, config shape, and registry intent.
- Prefer Fabric for newer resources, datagen output, cleaner worldgen JSON, and mixin clues.
- Prefer neither blindly. Use the one closest to the feature we need.

For worldgen mods:

- Usually copy generated JSON/resources from the newest or cleanest source.
- Port only the Java registries and custom feature/structure codecs needed by those JSON files.
- Avoid client fog/rendering/mixin code unless it is part of the requested feature.

## Phase 3: Build Target Skeleton

1. Create `<modid>-NEOFORGE-1.21.1` under `ports/` or next to source repos.
2. Use Java 21 and NeoForge 1.21.1.
3. Set `mod_id`, version, display name, icon, and dependencies.
4. Add TerraBlender only when biome injection needs it.
5. Keep the first build as small as possible.

## Phase 4: Port Code

Port in this order:

1. Main mod class.
2. Config.
3. Deferred registers.
4. Registry keys.
5. Custom codecs/features/structures.
6. Events.
7. Client-only code.
8. Optional mechanics.

Avoid carrying old mixins until there is a clear reason. A missing fancy visual is better than an unstable port.

## Phase 5: Port Resources

Move only resources that are referenced by active code or active JSON:

- `assets/<modid>/`
- `data/<modid>/worldgen/`
- `data/<modid>/tags/`
- structure NBT files
- recipes/loot/tags if relevant

Then search for old namespaces, removed block IDs, and loader-only files.

## Phase 6: Verify

Minimum:

1. `gradlew build -x test`
2. `gradlew runServer`
3. Confirm no registry/datapack errors.
4. Confirm world creation.

For worldgen:

1. `/locate biome <modid>:<biome>`
2. `/locate structure <modid>:<structure>`
3. Generate chunks around features.
4. Check logs for feature codec or placement crashes.

## Phase 7: Deliver

1. Put final jar path in final answer.
2. Mention what was kept and removed.
3. Mention test results.
4. Mention config changes or old config reset needs.

