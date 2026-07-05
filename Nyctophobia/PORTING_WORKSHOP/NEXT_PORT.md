# Next Port

<!-- tags: notes, porting, next-port, mods, neoforge, mc-1.21.1 -->

Use this file when you want to queue the next mod.

## Drop Here

- Mod name:
- Repo link:
- Jar/source path:
- Source Minecraft version:
- Source loader:
- What you need from the mod:
- What can be removed:
- Target: NeoForge 1.21.1

## Default Instructions For Codex

When a new mod is added:

1. Read `README.md`.
2. Fill `notes/<modid>-intake.md` using `MOD_INTAKE_TEMPLATE.md`.
3. Use `docs/DECISION_TREE.md` to pick native NeoForge, minimal rewrite, or Fabric + Connector.
4. Write a port plan from `templates/neoforge-1.21.1-port-plan.md`.
5. Implement in `ports/<modid>-NEOFORGE-1.21.1`.
6. Put finished jars in `dist/`.
7. Report tests and known limitations.

