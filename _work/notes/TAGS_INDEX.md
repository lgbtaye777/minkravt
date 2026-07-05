# Tags Index

<!-- tags: notes, tags, index, search, workspace, documentation, mc-1.21.1, neoforge -->

Проверено: 2026-07-04

## Формат

Теги лежат в начале рабочих markdown-документов:

```md
<!-- tags: mc-1.21.1, neoforge, mod:reactions, topic:compat -->
```

В `DEV_LOG.md` каждая датированная запись дополнительно содержит строку:

```md
- Теги: devlog, mc-1.21.1, neoforge, ...
```

## Быстрый поиск

```powershell
rg "mod:reactions|fresh-animations|better-combat" C:\Users\godbless\Desktop\dsds
rg "mod:streamsreflowing|waterfall-particles|particles" C:\Users\godbless\Desktop\dsds
rg "mod:subtle-effects|waterfallsEnabled|waterfall-particles" C:\Users\godbless\Desktop\dsds
rg "mod:handycam|camera-overhaul|mod:auto-third-person" C:\Users\godbless\Desktop\dsds
rg "spark|profiler|performance" C:\Users\godbless\Desktop\dsds
rg "resourcepack-compat|entity-texture-features|fresh-animations" C:\Users\godbless\Desktop\dsds
```

## Базовые теги

- `mc-1.21.1`, `neoforge` - текущий целевой инстанс.
- `devlog`, `notes`, `patch-notes`, `archive` - тип документа.
- `mod:<id>`, `rp:<name>`, `datapack:<name>`, `tool:<name>` - конкретный объект.
- `config`, `defaults`, `resourcepack`, `datapack`, `worldgen`, `performance`, `spark`, `particles`, `camera`, `sound`, `fog`, `clouds` - область.
- `issue:<name>`, `fix:<name>`, `topic:<name>`, `perf:<name>` - проблема, решение или тема.

## Частые связки

- Общие модовые заметки: `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md` - `mod-notes`, `mod:handycam`, `mod:reactions`, `mod:auto-third-person`.
- Streams Reflowing particles: `mod:streamsreflowing`, `streams-reflowing`, `water`, `particles`, `waterfall-particles`, `spark`, `performance`.
- SubtleEffects waterfall particles: `mod:subtle-effects`, `particles`, `waterfall-particles`, `waterfallsEnabled`, `optimizedfpsmenu`.
- Reactions / Fresh Animations: `mod:reactions`, `fresh-animations`, `better-combat`, `entity-texture-features`, `resourcepack-compat`, `player-expressions`.
- Handycam / Camera Overhaul: `mod:handycam`, `camera`, `camera-shake`, `camera-overhaul`, `mod:auto-third-person`.
- Spark diagnostics: `spark`, `profiler`, `performance`, `tps`, `mspt`, `gc`, `spark-profile`.
- Porting: `porting`, `neoforge`, `mc-1.21.1`, `mixin`, `fabric-to-neoforge`, `jar`.
- Resource packs: `resourcepack`, `polytone`, `ctm`, `whimscape`, `visual-effects`, `shaders`, `particles`.

## Правило для сторонних документов

Сторонние upstream/vendor-доки, лицензии и changelog не размечаются напрямую только ради тегов. Если по ним нужна навигация, делается наш рабочий индекс или заметка с тегами и ссылками на оригинальные файлы.
