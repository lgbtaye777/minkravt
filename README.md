<!-- tags: workspace, minecraft, mc-1.21.1, neoforge, setup, github, resourcepack, datapack, mod, config -->

# dsds Minecraft workshop

Рабочая мастерская для Minecraft `1.21.1` на NeoForge `21.1.234`.

Главный контекст, правила работы и карта папок лежат в `AGENTS.md`. Короткая история изменений лежит в `DEV_LOG.md`.

## Быстрый старт на другом ПК

1. Склонировать репозиторий:

   ```powershell
   git clone git@github.com:lgbtaye777/minkravt.git
   ```

2. Открыть папку `minkravt` как мастерскую.

3. Для готовых артефактов использовать стабильные выходные папки:

   - `jars/` -> `minecraft/mods/`
   - `resoursepacks/` -> `minecraft/resourcepacks/`
   - `datapacks/` -> `minecraft/datapacks/`
   - `конфиги_для_configuredefaults/` -> дефолтные конфиги/датапаки сборки через ConfiguredDefaults/Paxi

4. Временные Gradle/build/Spark/log/cache-папки в репозиторий не входят. Они пересоздаются локально при сборке, запуске или диагностике.

## Важно

Токены и локальные секреты не хранятся в репозитории. Для Modrinth используется пользовательская переменная окружения `MODRINTH_TOKEN`.
