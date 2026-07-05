# Mod Intake Template

<!-- tags: template, porting, mod-intake, mods, neoforge, mc-1.21.1 -->

Copy this file into `notes/<modid>-intake.md` for every new port.

## Basic Info

- Mod name:
- Mod ID:
- Target loader: NeoForge 1.21.1
- Source loader:
- Source Minecraft version:
- Links:
- Source repo path:
- Jar path:

## Goal

- Must keep:
- Nice to keep:
- Can remove:
- Client-only visuals needed:
- Server/worldgen/data needed:

## First Pass Decision

- Native NeoForge port:
- Fabric 1.21.1 + Sinytra Connector:
- Minimal rewrite:
- Data-only extraction:

## Risk Scan

- Mixins:
- Access transformers / access wideners:
- Custom registries:
- Worldgen:
- Networking:
- Config system:
- Client rendering:
- Dependencies:
- License concerns:

## Test Plan

- `gradlew build -x test`
- `gradlew runServer`
- `gradlew runClient`
- New world creation:
- Commands to run:
- In-game places/features to inspect:

## Result

- Final jar:
- Known limitations:
- Follow-up ideas:

