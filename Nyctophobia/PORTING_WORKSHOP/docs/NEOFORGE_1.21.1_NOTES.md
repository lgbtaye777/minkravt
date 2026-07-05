# NeoForge 1.21.1 Notes

<!-- tags: notes, neoforge, mc-1.21.1, porting, mods, java -->

These are practical notes from the Nyctophobia port and should be reused for future ports.

## Registries

Use vanilla registry keys with NeoForge deferred registers:

```java
DeferredRegister.create(Registries.FEATURE, MOD_ID);
DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, MOD_ID);
DeferredRegister.create(Registries.STRUCTURE_TYPE, MOD_ID);
```

NeoForge commonly uses `DeferredHolder<R, T>` instead of old Forge `RegistryObject<T>`.

## Resource Locations

Do not use old public constructors:

```java
ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
```

## Codecs

Several worldgen registry types expect `MapCodec` in 1.21.1:

- `StructureType#codec()`
- `TrunkPlacerType`
- many vanilla worldgen internals

If old 1.20.1 code exposes `Codec<T>`, check whether 1.21.1 wants `MapCodec<T>`.

## Jigsaw Structures

`JigsawPlacement.addPieces` in 1.21.1 needs extra arguments:

```java
PoolAliasLookup.EMPTY,
DimensionPadding.ZERO,
LiquidSettings.APPLY_WATERLOGGING
```

## Common 1.20.1 To 1.21.1 JSON Fixes

- `minecraft:grass` block is now usually `minecraft:short_grass`.
- Custom registry references must include the mod namespace.
- Old generated JSON may reference removed vanilla IDs.

## TerraBlender Patterns

For replacement-style ports:

```java
addModifiedVanillaOverworldBiomes(mapper, builder -> builder.replaceBiome(...));
```

For additive biome generation, avoid `replaceBiome` and emit climate points directly:

```java
mapper.accept(Pair.of(Climate.parameters(...), MOD_BIOME_KEY));
```

Replacement is more predictable but overwrites vanilla slots. Additive generation keeps vanilla biomes present but requires careful tuning of climate ranges and weight.

## Config

Use NeoForge:

```java
ModConfigSpec
modContainer.registerConfig(ModConfig.Type.COMMON, SPEC);
```

When config fields are removed, old generated config files may be auto-corrected on next launch. If the user is testing in a pack, ask them to delete the old mod config when the UI still shows removed fields.

