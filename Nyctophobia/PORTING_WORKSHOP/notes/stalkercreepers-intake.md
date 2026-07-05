# Stalker Creepers Intake

<!-- tags: notes, mod:stalker-creepers, stalker-creepers, creeper, porting, neoforge, mc-1.21.1 -->

## Basic Info

- Mod name: Stalker Creepers
- Mod ID: stalkercreepers
- Target loader: NeoForge 1.21.1
- Source loader: NeoForge
- Source Minecraft version: 1.21.1
- Links: https://github.com/AtomicStryker/atomicstrykers-minecraft-mods
- Source repo path: `PORTING_WORKSHOP/ports/StalkerCreepers-NEOFORGE-1.21.1/StalkerCreepers`
- Jar path: `PORTING_WORKSHOP/dist/stalkercreepers-1.21.1.1NF-patched.jar`

## Goal

- Must keep: creepers only enter stalker swelling behavior when the victim is looking at them.
- Nice to keep: remove third-person camera exploit without making creepers instantly explode from far away.
- Can remove: no feature removal planned.
- Client-only visuals needed: none.
- Server/worldgen/data needed: none.

## First Pass Decision

- Native NeoForge port: already available upstream, patch directly.
- Fabric 1.21.1 + Sinytra Connector: not needed.
- Minimal rewrite: chosen, small networking + goal behavior patch.
- Data-only extraction: not applicable.

## Risk Scan

- Mixins: none.
- Access transformers / access wideners: none spotted.
- Custom registries: none.
- Worldgen: none.
- Networking: added optional client-to-server perspective packet.
- Config system: none.
- Client rendering: none.
- Dependencies: NeoForge only.
- License concerns: upstream repo is author-owned; local patched jar is for personal use unless license permissions are confirmed.

## Test Plan

- `gradlew build -x test`
- `gradlew runServer`
- `gradlew runClient`
- New world creation: spawn creepers and test first-person vs third-person behavior.
- Commands to run: `/summon minecraft:creeper`.
- In-game places/features to inspect: creep behind/near player, switch camera modes with F5.

## Result

- Final jar: `PORTING_WORKSHOP/dist/stalkercreepers-1.21.1.1NF-patched.jar`
- Known limitations: third-person state requires the patched client-side mod to be present; without it, server keeps original behavior.
- Follow-up ideas: optional config toggle for third-person handling mode.
