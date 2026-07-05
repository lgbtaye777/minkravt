# Spark Docs Mirror

<!-- tags: tools, spark, performance, profiler, diagnostics, mc-1.21.1, neoforge -->

Локальное зеркало официальной документации Spark для диагностики Minecraft `1.21.1` / NeoForge сборки.

## Источники

- `spark-docs/` - актуальные Markdown/MDX-доки сайта Spark: https://github.com/lucko/spark-docs
- `spark-wiki/` - старая GitHub wiki Spark, сохранена как архивный источник: https://github.com/lucko/spark/wiki
- `../spark2json/` - конвертер raw Spark-профилей в JSON: https://github.com/lucko/spark2json
- `../spark_profile_bridge/` - локальная обвязка мастерской для `.sparkprofile -> JSON`

## Главные файлы для чтения

- `spark-docs/docs/commands.mdx` - все команды Spark и флаги profiler/tickmonitor/gc/heap.
- `spark-docs/docs/guides/finding-lag-spikes.md` - как ловить редкие лаг-спайки через `tickmonitor` и `--only-ticks-over`.
- `spark-docs/docs/guides/tps-and-mspt.md` - как читать TPS/MSPT.
- `spark-docs/docs/guides/tick-loop.md` - как понимать tick loop, sleep и server thread.
- `spark-docs/docs/using-the-viewer.md` - как читать дерево, flat view, sources view и flame graph.
- `spark-docs/docs/misc/spark-raw-data.md` - raw JSON/protobuf, bytebin и `spark2json`.
- `spark-docs/docs/misc/using-async-profiler.md` - ограничения async-profiler.
- `SPARK_DIAGNOSTIC_PLAYBOOK.md` - русская карта решений для этой мастерской.
- `CURRENT_BUILD_SPARK_NOTES.md` - подсказки по текущим модам сборки и связанным Spark-потокам.

## Обновление зеркала

```powershell
git -C "C:\Users\godbless\Desktop\dsds\_work\tools\spark_docs\spark-docs" pull
git -C "C:\Users\godbless\Desktop\dsds\_work\tools\spark_docs\spark-wiki" pull
```

После обновления проверь `SPARK_DIAGNOSTIC_PLAYBOOK.md`: если в Spark появились новые флаги, добавь их туда.
