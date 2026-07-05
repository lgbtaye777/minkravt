# Mod Porting Workshop

<!-- tags: workspace, porting, mods, neoforge, mc-1.21.1, nyctophobia, creeper-mods -->

This folder is the shared workspace for future Minecraft mod ports to NeoForge 1.21.1.

## How We Use It

Drop new source repos, links, jars, notes, or screenshots into this folder or send them in chat. I will use this workspace to analyze the mod, choose the best porting path, implement the port, build it, and leave the finished jar in `dist/`.

## Folder Layout

- `incoming/` - raw source zips, jars, links notes, or untouched cloned repos.
- `ports/` - active working projects, usually `<modid>-NEOFORGE-1.21.1`.
- `dist/` - finished jars ready to test in a modpack.
- `notes/` - per-mod investigation notes and test results.
- `templates/` - reusable plans and report templates.
- `docs/` - stable workflow/checklist documents.

## Preferred Porting Strategy

1. Native NeoForge 1.21.1 port.
2. If native NeoForge is too expensive, update the Fabric mod to 1.21.1 and consider Sinytra Connector.
3. If the mod is tiny or data-driven, rebuild the smallest working subset instead of copying every old mechanic.
4. Keep gameplay scope explicit: preserve what the modpack actually needs, cut old mixins/client effects when they are not important.

## What To Send Me For A New Mod

Best case:

- GitHub link to Fabric repo.
- GitHub link to Forge repo, if it exists.
- CurseForge/Modrinth page.
- The exact source Minecraft version.
- Which parts you need in your pack.

Also fine:

- A `.jar` only.
- A zip of source.
- A rough mod name and what feature you care about.

I will fill out `MOD_INTAKE_TEMPLATE.md` for each new port.

