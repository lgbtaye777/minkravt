# Checklists

<!-- tags: checklist, porting, mods, neoforge, mc-1.21.1, verification -->

## Native NeoForge Port Checklist

- [ ] Identify mod ID and package name.
- [ ] Create NeoForge 1.21.1 project.
- [ ] Configure Java 21.
- [ ] Update `neoforge.mods.toml`.
- [ ] Register dependencies.
- [ ] Port main mod initializer.
- [ ] Port configs to `ModConfigSpec`.
- [ ] Port `DeferredRegister` usage.
- [ ] Replace old `ResourceLocation` constructors.
- [ ] Replace Forge imports with `net.neoforged.*`.
- [ ] Replace `RegistryObject` with `DeferredHolder` where needed.
- [ ] Port custom codecs to `MapCodec` where 1.21.1 expects it.
- [ ] Remove unused mixins/access transformers.
- [ ] Copy active resources.
- [ ] Fix namespace changes.
- [ ] Build.
- [ ] Server-load datapacks.
- [ ] Client smoke test.

## Forge 1.20.1 To NeoForge 1.21.1 Notes

- `net.minecraftforge.*` becomes `net.neoforged.neoforge.*` in most cases.
- `ForgeRegistries` often becomes vanilla `Registries` with NeoForge `DeferredRegister`.
- `RegistryObject` often becomes `DeferredHolder`.
- Old event names and buses may need API checks.
- Access transformers should be avoided unless still truly needed.
- Data generation can often be skipped if generated JSON already exists.

## Fabric 1.20.1 To NeoForge 1.21.1 Notes

- Fabric initializers become NeoForge `@Mod` class.
- Fabric registry calls become NeoForge deferred registers.
- Fabric config libraries should usually be replaced with `ModConfigSpec`.
- Fabric mixins need a separate decision:
  - remove if cosmetic or unnecessary,
  - port to events/hooks if possible,
  - keep as a last resort only if the NeoForge toolchain supports it cleanly.
- Access wideners do not transfer directly.
- Generated resources are often very useful.

## Fabric 1.20.1 To Fabric 1.21.1 Connector Candidate

Use this path when:

- Native NeoForge port is too large.
- The mod is heavily Fabric-specific.
- The feature is not critical enough to justify a full rewrite.
- Sinytra Connector compatibility looks likely.

Still update and test:

- Fabric Loader / Fabric API versions.
- Yarn mapping changes.
- Registries and codecs.
- Mixins against changed Minecraft methods.
- Client/server entrypoints.

## Jar-Only Port Checklist

- [ ] Decompile jar into `incoming/<modid>-decompiled/`.
- [ ] Identify license and whether redistribution is okay.
- [ ] Extract `fabric.mod.json` or `mods.toml`.
- [ ] Extract `assets/` and `data/`.
- [ ] List mixins/access files.
- [ ] List dependencies.
- [ ] Decide whether source reconstruction is reasonable.
- [ ] Prefer data-only extraction if the jar is mostly datapack assets.

## Worldgen-Specific Checklist

- [ ] Biome JSON loads.
- [ ] Configured features load.
- [ ] Placed features load.
- [ ] Custom feature types registered.
- [ ] Custom trunk/foliage/tree decorators registered.
- [ ] Structure types registered.
- [ ] Template pools and NBT paths valid.
- [ ] Biome tags valid.
- [ ] Vanilla block IDs updated for 1.21.1.
- [ ] TerraBlender region adds biomes without unwanted replacement.
- [ ] `/locate biome` works.
- [ ] `/locate structure` works.
- [ ] Chunk generation does not crash.

