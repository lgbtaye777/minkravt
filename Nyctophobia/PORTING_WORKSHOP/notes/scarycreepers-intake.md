# Scary Creepers Intake

<!-- tags: notes, mod:scary-creepers, scary-creepers, creeper, porting, neoforge, mc-1.21.1 -->

## Basic Info

- Mod name: Scary Creepers
- Mod ID: scarycreepers
- Target loader: NeoForge 1.21.1
- Source loader: Fabric
- Source Minecraft version: 1.20.4
- Links: https://github.com/Tektonikal/ScaryCreepers
- Source repo path: `PORTING_WORKSHOP/incoming/ScaryCreepers`
- Jar path: `PORTING_WORKSHOP/dist/scary-creepers-1.21.1-1.0.0-neoforge.jar`

## Goal

- Must keep: mobs flee from nearby creepers, similar to creepers avoiding cats/ocelots.
- Nice to keep: config for enabled, flee speed, and flee distance.
- Can remove: Fabric mixin, access widener, Fabric gamerule API.
- Client-only visuals needed: none.
- Server/worldgen/data needed: none.

## First Pass Decision

- Native NeoForge port: chosen.
- Fabric 1.21.1 + Sinytra Connector: not needed; the mod is tiny and server-side.
- Minimal rewrite: chosen; replace mixin injection with `EntityJoinLevelEvent`.
- Data-only extraction: not applicable.

## Risk Scan

- Mixins: Fabric constructor mixin removed.
- Access transformers / access wideners: removed; creeper fuse is approximated with `getSwelling(1.0F)`.
- Custom registries: none.
- Worldgen: none.
- Networking: none.
- Config system: NeoForge common config.
- Client rendering: none.
- Dependencies: NeoForge only.
- License concerns: source LICENSE is LGPL-2.1; Fabric metadata says LGPL-3.0, keep local notes before redistribution.

## Test Plan

- `gradlew build -x test`
- `gradlew runServer`
- `gradlew runClient`
- New world creation: spawn creeper and several mobs near it.
- Commands to run: `/summon minecraft:creeper`, `/summon minecraft:villager`, `/summon minecraft:zombie`, `/summon minecraft:spider`, `/summon minecraft:pillager`.
- In-game places/features to inspect: villagers/animals/raiders flee from nearby creepers; zombies/skeletons/spiders do not.

## Result

- Final jar: `PORTING_WORKSHOP/dist/scary-creepers-1.21.1-1.0.0-neoforge.jar`
- Known limitations: this patched behavior reacts to any nearby live creeper, not only a primed/exploding creeper.
- Follow-up ideas: add configurable entity tag allowlist/denylist if a modpack needs finer control.
