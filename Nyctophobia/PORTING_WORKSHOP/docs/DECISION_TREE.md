# Decision Tree

<!-- tags: decision-tree, porting, mods, neoforge, mc-1.21.1 -->

## Choose Native NeoForge When

- The mod has a Forge version.
- The mod uses common Forge-style events/registries.
- The desired feature is server-side, worldgen, item/block, recipe, loot, or config.
- The Fabric version mostly differs by loader glue.
- The modpack should avoid Connector dependency risk.

## Choose Minimal NeoForge Rewrite When

- The original mod has many unrelated systems.
- The user only needs one feature family.
- The old code is mixin-heavy but the needed behavior is data-driven.
- Worldgen JSON/assets can be reused.

Nyctophobia followed this path: preserve worldgen, skip fog/mixins.

## Choose Fabric 1.21.1 + Sinytra Connector When

- The mod is deeply Fabric-only.
- The mod depends on Fabric APIs with no clean NeoForge equivalent.
- The port budget is small.
- The user accepts an extra compatibility layer.

## Choose Jar-Only Extraction When

- No source repo exists.
- The jar contains mostly datapack/resource content.
- License and redistribution are acceptable.
- Java code is small enough to reconstruct or unnecessary.

## Stop And Re-scope When

- The mod is closed-source and license is unclear.
- Core logic depends on heavy mixins into changed Minecraft internals.
- Required dependencies do not exist on 1.21.1.
- The port would be larger than the value of the feature.

