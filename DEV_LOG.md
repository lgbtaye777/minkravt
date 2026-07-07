# Dev Log: dsds Codex Workshop

<!-- tags: devlog, task-log, minecraft, mc-1.21.1, neoforge, workspace, notes, tags -->

## 2026-07-08 - Instance mods archive on GitHub

- Теги: devlog, mc-1.21.1, neoforge, github, git-lfs, mod-list, mods, archive, instance:optimized-fps, backup, portability
- Цель: заархивировать текущую папку `minecraft\mods` инстанса `Optimized fps(1)` и запушить её в GitHub; при невозможности загрузки архива сохранить хотя бы мод-лист.
- Изменено: создана папка `exports/instance-mods`; собран архив `optimized-fps-1.21.1-mods-20260708.zip` с корневой папкой `mods/`; создан markdown-мод-лист `optimized-fps-1.21.1-mods-20260708.md` с размерами и SHA-256 каждого файла; для `exports/instance-mods/*.zip` включён Git LFS.
- Артефакты: `C:\Users\godbless\Desktop\dsds\exports\instance-mods\optimized-fps-1.21.1-mods-20260708.zip`; `C:\Users\godbless\Desktop\dsds\exports\instance-mods\optimized-fps-1.21.1-mods-20260708.md`.
- Скопировано в инстанс: не требуется, исходником была активная папка `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods`.
- Проверка: исходная папка содержит 205 файлов, из них 112 активных `.jar` и 19 `.disabled`; размер файлов папки 161.92 MB; zip весит 153.26 MB и имеет SHA-256 `0F85CC7233127D54F9ACC9468560211F38AC40B37C5A3362ACD5CD67266618C6`; `tar -tf` показывает корневую папку `mods/` и 209 записей.
- Заметки/следующий шаг: запушить коммит в `origin/main`; из-за размера архива загрузка идёт через Git LFS, а мод-лист остаётся обычным текстовым fallback.

## 2026-07-05 - GitHub workshop bootstrap

- Теги: devlog, workspace, github, git, mc-1.21.1, neoforge, repository, setup, backup, ignore-rules, portability
- Цель: подготовить мастерскую `dsds` к загрузке в `git@github.com:lgbtaye777/minkravt.git`, чтобы её можно было скачать на другом ПК как рабочий снимок.
- Изменено: создан корневой git-репозиторий на ветке `main`; добавлены `README.md`, `.gitignore` и `.gitattributes`; временные build/cache/log/Spark-профили, `.class`, `.lnk`, локальные секреты и служебные `.git.local-backup` исключены из индекса; 20 вложенных `.git` папок скачанных upstream-проектов переименованы в `.git.local-backup`, чтобы файлы попали в репозиторий обычным снимком, а не submodule-ссылками.
- Артефакты: `C:\Users\godbless\Desktop\dsds\README.md`; `C:\Users\godbless\Desktop\dsds\.gitignore`; `C:\Users\godbless\Desktop\dsds\.gitattributes`; удалённый репозиторий `git@github.com:lgbtaye777/minkravt.git`.
- Скопировано в инстанс: не требуется.
- Проверка: `git ls-remote` к GitHub-репозиторию проходит; staged-набор содержит около 79 748 файлов и примерно 520 МБ рабочей копии; проверено, что в индекс не попали `.git.local-backup`, `.gradle`, `build`, `run`, `logs`, `backup/backups`, `junk/tmp/temp`, `.class` и `.lnk`; явные приватные ключи/GitHub-токены не найдены, сработки `token=` относятся к публичным URL и скриптам чтения переменных окружения.
- Заметки/следующий шаг: после коммита запушить ветку `main` в `origin`; на другом ПК клонировать репозиторий и использовать `README.md` вместе с `AGENTS.md`.

## 2026-07-05 - Soft Imprints in particle preset menu

- Теги: devlog, mc-1.21.1, neoforge, mod:optimizedfpsmenu, mod:softimprints, sodium-options, config-menu, particles, soft-imprints, performance, client-config
- Цель: добавить `Soft Imprints` в кастомное Sodium-меню в настройку `Частицы: количество эффектов`, чтобы следы работали только в пресете `Стандартно`, а в `Меньше` и `Выкл` отключались.
- Изменено: `optimizedfpsmenu` обновлён до `0.1.10`; в `ParticlePresetOptionStorage` добавлена работа с `config\softimprints\softimprints-client.toml`: `enable_imprints = true` пишется только для `STANDARD`, для `LESS` и `OFF` пишется `false`; детектор пресета учитывает выключенный Soft Imprints как `LESS`, чтобы режим `Меньше` не отображался как `Выкл`; tooltip `particles.amount` в `en_us`/`ru_ru` обновлён; в metadata добавлена зависимость `softimprints`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.10-neoforge-1.21.1.jar`; исходники `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.10-neoforge-1.21.1.jar`; старый `optimizedfps-sodium-menu-0.1.9-neoforge-1.21.1.jar` переименован в `.disabled`.
- Проверка: `javac @build\javac-args.txt` прошёл с прежними внешними Kotlin annotation warnings; jar metadata показывает `version = "0.1.10"` и `modId = "softimprints"`; `javap` подтверждает обращения к `softimprints-client.toml`, `enable_imprints`, `readSoftImprintsEnabled`, `writeSoftImprintsEnabled`; SHA-256 jar в `build`, `jars` и инстансе совпадает `84A146FF3737263FCADB1E8A9480FA75210D02016B54F18E69B5342819A2CB74`; активный Soft Imprints config сейчас валиден и оставлен `enable_imprints = true`.
- Заметки/следующий шаг: нужен перезапуск клиента для загрузки нового jar; после запуска проверить в Sodium Options страницу `Optimized FPS` -> `Частицы: количество эффектов`: `Стандартно` включает Soft Imprints, `Меньше` и `Выкл` выключают следы.

## 2026-07-05 - Soft Imprints Whimscape visual patch

- Теги: devlog, mc-1.21.1, neoforge, resourcepack, rp:whimscape, mod:softimprints, soft-imprints, snow-imprints, config, visual-effects, textures, footprints
- Цель: сделать следы Soft Imprints визуально совместимыми с Whimscape, усилить читаемость следов на ярком снегу и контекстно добавить мягкие поверхности, где отпечатки выглядят уместно.
- Изменено: собран ресурспак `Soft Imprints Whimscape Patch.zip`; встроенные профили `softimprints:snow`, `softimprints:sand`, `softimprints:red_sand` переопределены на Whimscape-стилизованные слои; снег получил более заметные холодные серо-голубые слои; добавлены профили `softimprints_whimscape:mud`, `dirt`, `gravel`, `clay`, `soul` для `powder_snow`, `mud`, `muddy_mangrove_roots`, `dirt_path`, `coarse_dirt`, `rooted_dirt`, `gravel`, `clay`, `soul_sand`, `soul_soil`; локальный override `config\softimprints\profiles\softimprints\sand.json` переключён со встроенного `warm` набора на `whimscape`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\resoursepacks\Soft Imprints Whimscape Patch.zip`; рабочая папка `C:\Users\godbless\Desktop\dsds\_work\resourcepacks\soft_imprints_whimscape_patch`; дефолт песочного override `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\softimprints\profiles\softimprints\sand.json`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\resourcepacks\Soft Imprints Whimscape Patch.zip`; в `options.txt` ресурспак добавлен последним после `Skeleton Physics.zip`; активный `config\softimprints\profiles\softimprints\sand.json` обновлён.
- Проверка: JSON профилей и `pack.mcmeta` валидны; PNG читаются; zip содержит `pack.mcmeta`, `pack.png` и `assets/` на верхнем уровне без лишней обёртки и с прямыми `/` путями; SHA-256 zip в `resoursepacks` и инстансе совпадает `75488A9F96BBB37EFA1E5565CD4EA1BB82F5AFFAF700FEF385A06BE309A9C5E4`; SHA-256 активного и дефолтного `sand.json` совпадает `6C92A0FD95A34103DEEBCE0AFA55F5F191B5CA0D208EC7D1A28FFBECF2E02BCF`.
- Заметки/следующий шаг: backup `options.txt` лежит в `minecraft\config\backups\resourcepacks\options.txt.20260705-001843.before-soft-imprints-whimscape-patch.bak`; backup старого песочного override лежит в `minecraft\config\softimprints\backups\profiles-softimprints-sand.json.20260705-002021.before-whimscape-imprint-patch.bak`; после запуска игры проверить снег, песок, грязь и soul sand вживую, при необходимости ослабить или усилить snow layer 2/3.

## 2026-07-05 - Soft Imprints balanced visual performance

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mod:softimprints, resourcepack:skeleton-physics, rp:whimscape, config, performance, client-render, visual-effects
- Цель: проверить `Soft Imprints` by Nine и настроить его так, чтобы немного снизить нагрузку без заметного убийства визуала; зафиксировать замену `Mob Dismemberment` на ресурспак `Skeleton Physics`.
- Изменено: в `minecraft\config\softimprints\softimprints-client.toml` оставлен качественный `imprint_model_contact = true`, но снижена фоновая стоимость: `imprint_step_distance` `0.15 -> 0.22`, `imprint_rotation_step_degrees` `10 -> 18`, `imprint_chunk_rebuild_tick_rate` `1 -> 2`, `imprint_write_check_tick_rate` `1 -> 2`, `clear_imprints_on_chunk_unload` `false -> true`, `max_track_entities` `101 -> 48`, `entities_track_range` `257 -> 64`, `max_cached_imprint_blocks` `4096 -> 1536`, `imprint_snapshot_interval` `12 -> 16`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\softimprints-neoforge-1.21.1-2.6.08.jar`; дефолт сборки `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\softimprints\softimprints-client.toml`.
- Скопировано в инстанс: активный конфиг обновлён в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\softimprints\softimprints-client.toml`; `Skeleton Physics.zip` уже лежит в `minecraft\resourcepacks`, старые jar `Mob Dismemberment` отключены как `.disabled`.
- Проверка: Modrinth/GitHub подтверждают клиентский мод `Soft Imprints` для Minecraft `1.21.1`/NeoForge; `latest.log` показывает `softimprints 2.6.08` как активный и `Skeleton Physics.zip` как загруженный ресурспак; TOML валиден; SHA-256 активного и дефолтного конфига совпадает `98036C58CF86784F88CCDA02AA12F9DECC333FF3669FFA62D04FD9E7292E7D5D`; SHA-256 jar в инстансе и `jars` совпадает `A7764F0388BF1823FC831EBBCEC2464B3DC4E1BB6BF7AC2AA0B0BC411477B0F3`.
- Заметки/следующий шаг: backup исходного конфига лежит в `minecraft\config\softimprints\backups\softimprints-client.toml.20260705-000337.before-balanced-performance.bak`; в `latest.log` Sodium предупреждает о менее быстрых vertex path у model-contact классов Soft Imprints, поэтому если просадки останутся, следующий более агрессивный тест - `imprint_model_contact = false` или Spark A/B-прогон, но это уже заметнее упростит форму следов.

## 2026-07-04 - Mob Dismemberment skeleton-only low impact

- Теги: devlog, mc-1.21.1, neoforge, curseforge, mod:mobdismemberment, mod:mobdismemberment-skeleton-filter, ragdoll, skeletons, config, mixin, performance
- Цель: проверить, можно ли исключать мобов в `Mob Dismemberment` by Astryxion, и настроить рэгдолл только для скелетных сущностей кроме лошади, снизив визуальный/производительный импакт.
- Изменено: выяснено, что штатный `mobdismemberment-client.toml` не имеет entity whitelist/blacklist и управляет только временем жизни частей, кровью, количеством частиц и толканием; собран отдельный клиентский NeoForge Mixin-аддон `mobdismemberment-skeleton-filter-0.1.0`, который разрешает рэгдолл только для `minecraft:skeleton`, `minecraft:wither_skeleton`, `minecraft:stray`, `minecraft:bogged`, не включая `minecraft:skeleton_horse`; активный конфиг снижен до `gibTime = 300`, `gibGroundTime = 40`, `blood = false`, `bloodCount = 12`, `gibPushing = false`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\mobdismemberment-skeleton-filter-0.1.0-neoforge-1.21.1.jar`; стабильная копия оригинала `C:\Users\godbless\Desktop\dsds\jars\mobdismembermentneoforge-1.21.1-1.2.0.jar`; исходники аддона `C:\Users\godbless\Desktop\dsds\_work\mods\mobdismemberment_skeleton_filter`; дефолт `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\mobdismemberment-client.toml`.
- Скопировано в инстанс: активны `minecraft\mods\mobdismembermentneoforge-1.21.1-1.2.0.jar`, `minecraft\mods\mobdismemberment-skeleton-filter-0.1.0-neoforge-1.21.1.jar` и обновлён `minecraft\config\mobdismemberment-client.toml`.
- Проверка: CurseForge-проект `1510502` имеет NeoForge `1.21.1` файл `1.2.0`; `javap` подтвердил отсутствие entity filter в оригинальном `Config` и общую обработку взрослых `LivingEntity`; аддон скомпилирован на Java 21, jar содержит `MixinConfigs: mobdismemberment_skeleton_filter.mixins.json`, metadata валидна; SHA-256 аддона в `jars` и инстансе совпадает `C6234A1630784F0EA66A499381EE594D98D1AD2EF659D4630337B86981AC6780`; активный и дефолтный TOML валидны и имеют SHA-256 `E2887170FA7260C6D63F708613B20761A11FC4791FD3E7A651E80810A4656496`.
- Заметки/следующий шаг: backup старого TOML лежит в `minecraft\config\backups\mobdismemberment\mobdismemberment-client.toml.20260704-233050.before-skeleton-filter-low-impact.bak`; требуется перезапуск клиента и короткий тест на смерти skeleton/stray/wither skeleton/bogged, zombie/creeper/skeleton horse.

## 2026-07-04 - DynamicRenderDistance prefers 20 chunks

- Теги: devlog, mc-1.21.1, neoforge, mod:dynamicrenderdistance, render-distance, fps, config, defaults, performance, target-165fps, prefer-20chunks
- Цель: исправить слишком агрессивное снижение DynamicRenderDistance до 12 чанков и ниже при большом запасе производительности; приоритет - держать 20 чанков, допуская 16-19 и снижаясь ниже только редко.
- Изменено: в `minecraft\config\dynamicrenderdistance.json` порог снижения опущен с 160 до 145 FPS, порог восстановления с 168 до 155 FPS, шаг снижения уменьшен с 4 до 1 чанка, интервал проверки увеличен до 10 секунд, cooldown до 20 секунд; `minecraft\options.txt` возвращён на `renderDistance:20`.
- Артефакты: обновлён дефолт сборки `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\dynamicrenderdistance.json`.
- Скопировано в инстанс: обновлены активные `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\dynamicrenderdistance.json` и `options.txt`.
- Проверка: активный и дефолтный JSON валидны и имеют одинаковый SHA-256 `08472E46541A43013B6D30BFD86D04BCAD713854D76665199DA8529E3EB83751`; `options.txt` показывает `maxFps:170`, `renderDistance:20`, `enableVsync:false`.
- Заметки/следующий шаг: backup перед правкой лежит в `minecraft\config\backups\dynamicrenderdistance`; пороги ниже целевого 165 FPS выбраны намеренно, чтобы мод не резал прорисовку при небольших колебаниях и возвращался вверх уже при стабильных 155+ FPS.

## 2026-07-04 - SubtleEffects sprint dust and item glow off

- Теги: devlog, mc-1.21.1, neoforge, mod:subtle-effects, mod:optimizedfps-sodium-menu, particles, sprint-dust, item-rarity, item-glow, config, defaults, sodium-options
- Цель: убрать облака пыли от спринта игрока и подсветку/частицы редкости выпавших предметов Subtle Effects, закрепив это как дефолт сборки и как неизменяемое поведение пресетов в кастомном Sodium-меню.
- Изменено: в `subtle_effects\entities.toml` выставлено `dustClouds.playerRunning = false`; в `subtle_effects\items.toml` выставлены `itemRarity.particlesDisplayType = "OFF"`, `useItemBorder = false`, `particleDensity = 0.0`; `optimizedfpsmenu` обновлён до `0.1.9`, а `applySubtleEffects()` теперь всегда оставляет выключенными waterfall spray, sprint dust игрока и dropped-item glow независимо от пресета `Выкл`/`Меньше`/`Стандартно`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.9-neoforge-1.21.1.jar`; добавлены/обновлены дефолты `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\subtle_effects\entities.toml` и `items.toml`; обновлены исходники `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: активны `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\subtle_effects\entities.toml`, `items.toml` и `mods\optimizedfps-sodium-menu-0.1.9-neoforge-1.21.1.jar`; `0.1.8` переименован в `.disabled`.
- Проверка: `javac @build\javac-args.txt` прошёл с прежними внешними Kotlin annotation warnings; TOML/JSON валидны; metadata jar показывает `0.1.9`; байткод содержит `DustCloudsConfig.playerRunning = false`, `DisplayType.OFF`, `useItemBorder = false`, `particleDensity = 0.0`; SHA256 jar в `jars` и инстансе совпадает `BE9A9C805EB510E5813217A3BCE4451F7899655B0F6D90FB9E0E60FBA1C31331`, SHA256 дефолтных и активных `entities.toml`/`items.toml` совпадают `9D7E47267D09B4DB1F089FF67471E1677ADC7953734DF6950D0EDEC160FD8E77` и `4A67313A498575EC659CAD6C239FCBDBEC72B9DA68E2B1045C263FE4FDC6B0AD`.
- Заметки/следующий шаг: backup перед правкой лежит в `minecraft\config\subtle_effects\backups\entities.toml.20260704-222056.before-sprint-dust-item-glow-off.bak` и `items.toml.20260704-222056.before-sprint-dust-item-glow-off.bak`; нужен перезапуск клиента, чтобы загрузилась новая версия меню.

## 2026-07-04 - DynamicRenderDistance 20 chunk quiet target

- Теги: devlog, mc-1.21.1, neoforge, mod:dynamicrenderdistance, render-distance, fps, config, defaults, performance, target-165fps, emergency-min1
- Цель: уточнить профиль `DynamicRenderDistance`: целевая прорисовка 20 чанков, целевой FPS 165, аварийное дно до 1 чанка при затяжной сильной просадке FPS.
- Изменено: в `minecraft\config\dynamicrenderdistance.json` максимум дальности снижен с 32 до 20 чанков, минимум снижен с 12 до 1 чанка, верхний FPS-порог выставлен 168 с учётом `maxFps:170`, проверка замедлена до 8 секунд, cooldown до 16 секунд; `minecraft\options.txt` выставлен на `renderDistance:20`.
- Артефакты: обновлён дефолт сборки `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\dynamicrenderdistance.json`.
- Скопировано в инстанс: обновлены активные `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\dynamicrenderdistance.json` и `options.txt`.
- Проверка: активный и дефолтный JSON валидны и имеют одинаковый SHA-256 `2E03AAD30F6E3F1CCFB50D54B4CEC7E7545E9DD5D84349FFA14506810F9D010A`; `options.txt` показывает `maxFps:170`, `renderDistance:20`, `enableVsync:false`.
- Заметки/следующий шаг: backup перед правкой лежит в `minecraft\config\backups\dynamicrenderdistance`; у мода нет отдельного порога "15-20 FPS -> 1 чанк сразу", поэтому аварийный минимум достигается ступенчато при сохраняющейся просадке.

## 2026-07-04 - DynamicRenderDistance 165 FPS tuning

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mod:dynamicrenderdistance, render-distance, fps, config, defaults, performance, target-165fps
- Цель: рассказать о `DynamicRenderDistance` и настроить его под тихое удержание около 165 FPS за счёт динамической дальности прорисовки.
- Изменено: активный `minecraft\config\dynamicrenderdistance.json` переведён с дефолтных 45-75 FPS на профиль 160-176 FPS; отключены сообщения, HUD оставлен выключенным, минимум дальности поднят до 12 чанков, максимум оставлен 32, шаг снижения выставлен 4 чанка, рост 1 чанк, проверка 6 секунд, cooldown 14 секунд.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\dynamicrenderdistance-neoforge-1.21.1-1.2.0-1.21.1.jar`; `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\dynamicrenderdistance.json`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\dynamicrenderdistance.json`; jar уже был установлен в `minecraft\mods`, стабильная копия добавлена в `jars`.
- Проверка: Modrinth API подтвердил последнюю подходящую NeoForge `1.21.1` версию `1.2.0` от 2026-05-27; SHA-512 локального jar совпал с Modrinth; активный и дефолтный JSON валидны и имеют одинаковый SHA-256 `D0207771E2400A1C5216B03862145331CD7075E5DFD1D3C1C590950DCE5A9FCC`.
- Заметки/следующий шаг: backup старого конфига лежит в `minecraft\config\backups\dynamicrenderdistance\dynamicrenderdistance.json.20260704-063945.before-165fps-tuning.bak`; после игрового прогона при желании можно сдвинуть пороги ближе к `165/180` или мягче к `155/172`.

## 2026-07-04 - Found dynamic render distance saved mods

- Теги: devlog, mc-1.21.1, neoforge, modrinth, followed-projects, mod:dynamicrenderdistance, mod:drd-dynamic-render-distance, render-distance, fps, lookup
- Цель: найти в Modrinth saved/followed projects мод для динамического регулирования дальности прорисовки.
- Изменено: файлы сборки и инстанса не менялись; выполнен read-only поиск по `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort` и проверка Modrinth API.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: найдены два saved-проекта: `[DRD] Dynamic Render Distance` (`drd-dynamic-render-distance`, Fabric-only) и `DynamicRenderDistance` (`dynamicrenderdistance`, Fabric/Forge/NeoForge, client-only); для текущей NeoForge `1.21.1` сборки подходит `DynamicRenderDistance`, последняя проверенная NeoForge `1.21.1` версия `1.2.0`.
- Заметки/следующий шаг: если пользователь попросит установить, брать `https://modrinth.com/mod/dynamicrenderdistance`, а не Fabric-only `[DRD]`, и перед установкой проверить зависимости/конфиг.

## 2026-07-04 - HandyCam shake preset in Sodium menu

- Теги: devlog, mc-1.21.1, neoforge, mod:handycam, mod:optimizedfps-sodium-menu, camera, config-menu, sodium-options-api, camera-shake
- Цель: добавить в меню `Optimized FPS` пункт `Камера: интенсивность тряски` с режимами `Выкл`, `Меньше`, `Стандартно`.
- Изменено: `optimizedfpsmenu` обновлён до `0.1.8`; в группу камеры добавлен CyclingControl для HandyCam, который управляет `HandycamConfig.effectsEnabled` и `HandycamConfig.masterIntensity`: `Выкл` = effects off/0.0, `Меньше` = effects on/1.0, `Стандартно` = effects on/2.0.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.8-neoforge-1.21.1.jar`; обновлены исходники `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: активен `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.8-neoforge-1.21.1.jar`; `0.1.7` переименован в `.disabled`.
- Проверка: `javac` сборка прошла с внешними Kotlin annotation warnings; `en_us.json` и `ru_ru.json` валидны; jar содержит `HandycamOptionStorage`, `CameraShakePreset`, metadata `0.1.8` и зависимость `handycam`; SHA256 jar в `jars` и в инстансе совпадает `B7B1D832E1E371E33EE4385097BB8570F18AED6365C6AE0257C9ED4C78CBB4F7`.
- Заметки/следующий шаг: нужен перезапуск клиента, чтобы загрузилась новая версия меню; после Apply значение сохраняется через `HandycamConfig.save(FMLPaths.CONFIGDIR.get())` в `config\handycam.json`.

## 2026-07-04 - HandyCam intensity menu feasibility

- Теги: devlog, mc-1.21.1, neoforge, mod:handycam, mod:optimizedfps-sodium-menu, camera, config-menu, sodium-options-api, feasibility
- Цель: проверить, что настраивает HandyCam и можно ли вынести в `Optimized FPS` регулировку силы укачивания/тряски камеры.
- Изменено: файлы инстанса и jar не менялись; выполнен read-only анализ `handycam-1.3.1-neoforge-1.21.1.jar`, `config\handycam.json`, lang-ключей и байткода config/screen/camera layers.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: подтверждено, что `HandycamConfig` имеет singleton `get()`, публичное поле `masterIntensity`, `load(Path)` и `save(Path)`; слои камеры читают `HandycamConfig.get()` во время расчета кадра, а штатный Cloth GUI использует слайдер `Global Intensity` 0-200% с базой `masterIntensity = 2.0`.
- Заметки/следующий шаг: для Sodium-меню лучше добавить слайдер `Камера: сила тряски HandyCam` 0-200%, который пишет `HandycamConfig.get().masterIntensity = percent / 100F * 2.0F` и вызывает `HandycamConfig.save(FMLPaths.CONFIGDIR.get())`; изменения должны применяться после Apply без перезапуска.

## 2026-07-04 - Optimized FPS Menu keeps waterfall spray off

- Теги: devlog, mc-1.21.1, neoforge, mod:optimizedfps-sodium-menu, mod:subtle-effects, particles, waterfall-particles, config-menu, defaults
- Цель: сделать так, чтобы пресет `Стандартно` в `Частицы: количество эффектов` не включал обратно водопадные брызги SubtleEffects.
- Изменено: `optimizedfpsmenu` обновлён до `0.1.7`; в `applySubtleEffects()` waterfall-блок теперь всегда пишет `false` для `waterfallsEnabled`, `smallWaterfallsEnabled`, `largeWaterfallsEnabled`, `forceSpawnMediumWaterfallParticles`, `forceSpawnLargeWaterfallParticles` и `0.0` для плотности medium/large waterfall particles; tooltip пункта частиц уточняет, что waterfall spray выключен во всех режимах.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.7-neoforge-1.21.1.jar`; обновлены исходники `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu` и общая заметка `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`.
- Скопировано в инстанс: активен `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.7-neoforge-1.21.1.jar`; `0.1.6` переименован в `.disabled`.
- Проверка: `javac` сборка прошла с внешними Kotlin annotation warnings; metadata jar показывает версию `0.1.7`; байткод содержит `false/0.0` для waterfall-полей SubtleEffects; SHA256 jar в `jars` и в инстансе совпадает `A873A9C15731D7868D91810D46BD77B5C8587FDF476C6F89901C4DA0563FE6F3`.
- Заметки/следующий шаг: нужен перезапуск клиента, чтобы загрузилась новая версия меню; после этого нажатие Apply в `Стандартно` больше не должно возвращать водопадные брызги.

## 2026-07-04 - SubtleEffects waterfall particles off

- Теги: devlog, mc-1.21.1, neoforge, mod:subtle-effects, particles, waterfall-particles, visual-effects, config, defaults, mod:streamsreflowing
- Цель: убрать оставшиеся водопадные брызги, которые оказались не Streams Reflowing, а другим particle-модом.
- Изменено: в `minecraft\config\subtle_effects\environment.toml` выключен блок SubtleEffects `[waterfalls]`: `waterfallsEnabled`, `smallWaterfallsEnabled`, `largeWaterfallsEnabled`, `forceSpawnMediumWaterfallParticles`, `forceSpawnLargeWaterfallParticles` выставлены в `false`.
- Артефакты: обновлён дефолт сборки `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\subtle_effects\environment.toml`; обновлены общие заметки `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md` и индекс `C:\Users\godbless\Desktop\dsds\_work\notes\TAGS_INDEX.md`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\subtle_effects\environment.toml`; backup: `minecraft\config\subtle_effects\backups\environment.toml.20260704-051808.before-waterfall-particles-off.bak`.
- Проверка: jar SubtleEffects содержит `WaterfallTicker`, `WaterfallCloud`, `WaterfallDroplet`, `WaterfallMist` и waterfall particle assets; активный и дефолтный TOML валидны и имеют одинаковый SHA256 `0BC935A7BCA4E0941B24689382C99F68504AF7E2EF3D72E78B91FD1B83CB050B`.
- Заметки/следующий шаг: нужен перезапуск клиента или как минимум перезагрузка конфига мода; если брызги останутся, следующий кандидат - не waterfall-блок, а splash-частицы SubtleEffects или `eg_particle_interactions` water splash.

## 2026-07-04 - Common mod notes

- Теги: devlog, mc-1.21.1, neoforge, notes, mod-notes, workspace, mod:handycam, mod:reactions, mod:auto-third-person
- Цель: убрать отдельные заметки на каждый мод и закрепить общий формат заметок.
- Изменено: в `AGENTS.md` правило заметок изменено на общие тематические файлы в `_work\notes`; заметки Handycam, Reactions и AutoThirdPerson перенесены в общий файл `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`; отдельные `NOTES*.md` в папках этих модов удалены.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`; обновлены `C:\Users\godbless\Desktop\dsds\_work\notes\TAGS_INDEX.md`, `C:\Users\godbless\Desktop\dsds\AGENTS.md` и `C:\Users\godbless\Desktop\dsds\DEV_LOG.md`.
- Скопировано в инстанс: ничего.
- Проверка: общий файл содержит теги и разделы по Handycam, Reactions и AutoThirdPerson; поиск по `mod:handycam`, `mod:reactions`, `mod:auto-third-person` ведет в общую заметку.
- Заметки/следующий шаг: новые заметки по модам добавлять в общий `MOD_NOTES_RU.md` или другой общий файл в `_work\notes`, а не в папку конкретного мода.

## 2026-07-04 - Handycam decision note

- Теги: devlog, mc-1.21.1, neoforge, mod:handycam, handycam, camera, camera-overhaul, notes
- Цель: зафиксировать решение использовать Handycam вместо Camera Overhaul в текущей клиентской сборке.
- Изменено: создана заметка по Handycam с автором, ссылками, metadata и причиной выбора Handycam; позднее перенесена в общий файл `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`.
- Скопировано в инстанс: ничего.
- Проверка: подтверждено, что `handycam-1.3.1-neoforge-1.21.1.jar` активен, а `CameraOverhaul-v2.1.1-neoforge+mc[1.21-1.21.1].jar.disabled` выключен; Modrinth/jar metadata сверены с Minecraft `1.21.1` и NeoForge.
- Заметки/следующий шаг: это решение по feel/impact, не строгий бенчмарк; если появятся жалобы на камеру, делать A/B Handycam vs Camera Overhaul на одинаковом маршруте.

## 2026-07-04 - Context tags for workspace docs

- Теги: devlog, mc-1.21.1, neoforge, tags, notes, workspace, documentation, search
- Цель: добавить правило контекстных тегов и разметить рабочие документы, заметки и patch notes для быстрого поиска.
- Изменено: в `AGENTS.md` добавлен раздел `Контекстные теги`; в шаблон `DEV_LOG.md` добавлена строка `- Теги: ...`; датированные записи DEV_LOG получили теги; рабочие markdown-документы получили верхний `<!-- tags: ... -->`.
- Артефакты: обновлены `C:\Users\godbless\Desktop\dsds\AGENTS.md`, `C:\Users\godbless\Desktop\dsds\DEV_LOG.md`, создан `C:\Users\godbless\Desktop\dsds\_work\notes\TAGS_INDEX.md`, размечены заметки в `_work\notes`, рабочие patch notes/README по Spark, Modrinth, Atmospherics, Nyctophobia, Polytone и связанным рабочим материалам.
- Скопировано в инстанс: ничего.
- Проверка: служебные markdown-файлы читаются как UTF-8; у выбранных рабочих документов есть верхний `tags`; у датированных записей DEV_LOG есть строка `- Теги:`.
- Заметки/следующий шаг: сторонние upstream/vendor-доки, лицензии и changelog не размечались напрямую, для них по правилу нужен наш тегированный индекс/заметка.

## 2026-07-04 - Note and DEV_LOG separation rule

- Теги: devlog, mc-1.21.1, neoforge, notes, tags
- Цель: развести по правилам долговременные заметки и короткий журнал работ.
- Изменено: в `AGENTS.md` добавлен раздел `Заметки и DEV_LOG`; в карту workspace добавлена `_work/notes/`; из `DEV_LOG.md` вынесены длинные справочные блоки.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\notes\filtered_import_from_old_devlog.md`; `C:\Users\godbless\Desktop\dsds\_work\notes\historical_devlogs_archive.md`; обновлён `C:\Users\godbless\Desktop\dsds\AGENTS.md`.
- Скопировано в инстанс: ничего.
- Проверка: в `DEV_LOG.md` больше нет нижнего раздела `Filtered Import`; старый импорт и исторические devlog-блоки доступны в `_work\notes`; старый блок `Импорт старого devlog без мусора` теперь ссылается на файл заметки.
- Заметки/следующий шаг: если пользователь просит "заметку" или диктует справочный контекст, полный текст класть в `NOTES*.md`, а в `DEV_LOG.md` оставлять только краткий факт работы и путь.

## 2026-07-04 - Streams Reflowing stream particles off and Reactions note

- Теги: devlog, mc-1.21.1, neoforge, mod:streamsreflowing, streams-reflowing, water, particles, visual-effects, mod:reactions, fresh-animations, better-combat, resourcepack-compat, notes
- Цель: добить оставшиеся водопадные/каскадные частицы Streams Reflowing со скриншота и зафиксировать заметку по Reactions 0.5.0.
- Изменено: в `minecraft\config\streamsreflowing-client.toml` выставлено `streamBubbles = 0`; `streamParticleScanRadius = 0` и `particlesOnVanillaWater = false` оставлены выключенными; создана заметка по Reactions, позднее перенесенная в общий файл `C:\Users\godbless\Desktop\dsds\_work\notes\MOD_NOTES_RU.md`.
- Артефакты: обновлена дефолтная копия `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\streamsreflowing-client.toml`; общая заметка по модам содержит Reactions с автором Tochuuu, Modrinth/GitHub/Issues ссылками и контекстом конфликта Fresh Animations Player Extension, FAPE Better Combat compat и ресурс-паковых эмоций глаз.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\streamsreflowing-client.toml`; backup: `minecraft\config\backups\streamsreflowing-client.toml.20260704-041419.before-all-stream-particles-off.bak`.
- Проверка: активный TOML валиден; SHA256 активного и дефолтного конфига совпадает `0090E742E86C7DB6B51C8D832FE9048FEE8E853CB6246973E5F0F5A14B120895`; заметка Reactions читается как UTF-8; в jar Streams Reflowing найдены `assets/streamsreflowing/particles/stream_bubble.json`, `stream_foam.json`, `stream_splash.json`, что совпадает с оставшимися bubble/splash частицами.
- Заметки/следующий шаг: в папке `minecraft\mods` Streams Reflowing сейчас лежит как `.disabled`; при повторном включении jar нужен перезапуск клиента, чтобы новый конфиг точно применился. Если частицы останутся даже при `streamBubbles = 0`, следующий кандидат на A/B-проверку - ванильные water particles через потоковый блок или сторонние визуальные моды `SubtleEffects`, `eg_particle_interactions`, `Particle Rain`, но по найденным ассетам и условию воспроизведения основной кандидат - Streams Reflowing.

## 2026-07-03 - Streams Reflowing waterfall spray off

- Теги: devlog, mc-1.21.1, neoforge, mod:streamsreflowing, streams-reflowing, water
- Цель: убрать неудачно выглядящие водопадные брызги/whitewater, создаваемые Streams Reflowing.
- Изменено: в `minecraft\config\streamsreflowing-client.toml` выставлено `streamBubbles = 1`, `streamParticleScanRadius = 0`, `particlesOnVanillaWater = false`; `streamDebris = true` оставлен включённым.
- Артефакты: создана дефолтная копия `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\streamsreflowing-client.toml`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\streamsreflowing-client.toml`; backup: `minecraft\config\backups\streamsreflowing-client.toml.20260703-220248.before-waterfall-spray-off.bak`.
- Проверка: TOML валиден; SHA256 активного и дефолтного конфига совпадает `1D75EFC41CD74CF7AA23F06007045D6113002C81787AE7238D0B5D0BE430C8A7`.
- Заметки/следующий шаг: в игре проверить водопады и текущие реки; если хочется убрать вообще все stream-пузырьки, следующим шагом поставить `streamBubbles = 0`.

## 2026-07-03 - Streams Reflowing Spark A/B profile read

- Теги: devlog, mc-1.21.1, neoforge, mod:streamsreflowing, streams-reflowing, water, spark, performance, profiler
- Цель: сравнить Spark-профили `streamsreflowing_on_allthreads` и `NONstreamsreflowing_on_allthreads`.
- Изменено: файлы инстанса не менялись; проанализированы JSON-конверсии Spark из `_work\profiles\spark\json`.
- Артефакты: использованы `20260703-202233_spark_profile-2026-07-03_20.22.30.json` и `20260703-202740_spark_profile-2026-07-03_20.27.36.json`.
- Скопировано в инстанс: ничего.
- Проверка: ON-профиль содержит `streamsreflowing_on_allthreads`, NON-профиль содержит `NONstreamsreflowing_on_allthreads`; прямые stack-node сэмплы `streamsreflowing` в ON около 13.5%, основная нагрузка в `streamsreflowing-sampler`, `streamsreflowing-prefetch` и `c2me-worker`; на `Server thread`, `Render thread` и `AsyncParticleTicker` вклад мода практически нулевой.
- Заметки/следующий шаг: текущий A/B показывает worldgen/prefetch-стоимость Streams Reflowing, а не постоянный runtime/FPS удар; для подтверждения спайков нужен отдельный `--only-ticks-over 120` во время генерации новых чанков.

## 2026-07-03 - Streams Reflowing profiling plan

- Теги: devlog, mc-1.21.1, neoforge, mod:streamsreflowing, streams-reflowing, water
- Цель: подобрать Spark-сценарий, чтобы оценить импакт Streams Reflowing на производительность.
- Изменено: файлы инстанса и конфиги не менялись; прочитаны локальные Spark-доки и свежий контекст мастерской.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: для текущего клиентского инстанса нужен `/sparkc`; для Streams Reflowing следует разделять профили worldgen/chunk workers, `Server thread` runtime-течение воды и клиентские particles/render.
- Заметки/следующий шаг: делать A/B-прогоны с одинаковым маршрутом: сначала активный мод, затем выключенные частицы/генерация или временно отключённый jar; в Spark искать `streamsreflowing`, `Stream`, `River`, `Fluid`, worker-потоки и `AsyncParticleTicker`/`Render thread`.

## 2026-07-03 - Streams Reflowing config check

- Теги: devlog, mc-1.21.1, neoforge, mod:streamsreflowing, streams-reflowing, water, config, defaults
- Цель: проверить, есть ли у Streams Reflowing/Rewlof конфиг в текущем инстансе и что в нём выставлено.
- Изменено: файлы инстанса не менялись; выполнена read-only проверка `minecraft\mods`, `minecraft\config` и `minecraft\logs\latest.log`.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: найден активный `StreamsReflowing-1.21.1-neoforge-2.5.0.jar`; найдены `streamsreflowing-client.toml`, `streamsreflowing-common.toml` и reference-only папка `config\streamsreflowing\...`; latest.log подтверждает загрузку `StreamsReflowing 2.5.0`.
- Заметки/следующий шаг: активных top-level JSON override для bank styles/features нет, только `examples`; при настройке сначала менять `.toml`, а JSON из `examples` копировать уровнем выше только если нужны свои берега/фичи.

## 2026-07-03 - Leawind Smooth Third Person origin patch

- Теги: devlog, mc-1.21.1, neoforge, mod:leawind-third-person, camera, third-person, mod:smooth-third-person-camera, jar, patch
- Цель: пропатчить Leawind's Third Person так, чтобы движение центра камеры получило Smooth Third Person-style сглаживание без одновременной работы двух camera mixin-модов.
- Изменено: в `C:\Users\godbless\Desktop\dsds\_work\mods\leawind_third_person` добавлен слой `smooth_third_person_origin_smoothing` в `CameraAgent`, новые поля конфига `smooth_third_person_origin_smoothing`, `smooth_third_person_smoothness`, `smooth_third_person_max_distance`; сборка сужена до NeoForge-only, добавлен локальный Maven-карман для проблемных Gradle/Architectury/Cloth зависимостей.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\leawind_third_person-2.3.0-smooth-origin-godbless-mc1.21-1.21.1-neoforge.jar`; обновлен `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\leawind_third_person.json`.
- Скопировано в инстанс: установлен `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\leawind_third_person-2.3.0-smooth-origin-godbless-mc1.21-1.21.1-neoforge.jar`; прежний `leawind_third_person-2.3.0-mc1.21-1.21.1-neoforge.jar` переименован в `.disabled`; обновлен `minecraft\config\leawind_third_person.json`.
- Проверка: `.\gradlew.bat --no-daemon :neoforge:build` успешен; jar содержит `META-INF/neoforge.mods.toml`, `CameraAgent.class`, `AbstractConfig.class`; версия в metadata `2.3.0-smooth-origin-godbless`; SHA256 jar в мастерской и инстансе совпадает `5E91823CCBC7E86E9A0DE4E4937A479B02829315F2E96C627A22C6A591E36B0E`; активный и дефолтный JSON валидны и совпадают `4EBD0534874E3E636BC65024BD69CBE625A704456B6795F87D6F4ACD060D2F8C`; Smooth Third Person config оставлен выключенным.
- Заметки/следующий шаг: проверить в игре ходьбу/бег, резкие повороты мышью, узкие проходы, бой и прицеливание; если камера будет слишком вязкой, сначала снижать `smooth_third_person_smoothness` до `0.22-0.26` или `normal_smooth_halflife_horizon/vertical`, если слишком резкой - поднимать `smooth_third_person_smoothness` к `0.35`.

## 2026-07-03 - Leawind cinematic smooth camera preset

- Теги: devlog, mc-1.21.1, neoforge, mod:leawind-third-person, camera, third-person, smooth-camera
- Цель: попробовать без jar-патча настроить Leawind's Third Person так, чтобы камера ощущалась более стильно, плавно и кинематографично.
- Изменено: в `minecraft\config\leawind_third_person.json` увеличена плавность обычного режима, смещения, перехода третье/первое лицо и легонько изменена shoulder-композиция; в `minecraft\config\smooththirdpersoncamera.json` выключен `enabled`, чтобы Smooth Third Person не накладывал свое сглаживание поверх Leawind во время теста.
- Артефакты: обновлены дефолтные копии `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\leawind_third_person.json` и `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\smooththirdpersoncamera.json`.
- Скопировано в инстанс: обновлены `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\leawind_third_person.json` и `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\smooththirdpersoncamera.json`.
- Проверка: оба JSON валидны; SHA256 активных конфигов совпадает с дефолтными копиями (`leawind_third_person.json` = `66CA2E2F2088E1D86B5CFD623B620DEC4F7D6E93311EE586C1A980131B49671E`, `smooththirdpersoncamera.json` = `937D3FE60001624142C887CDFF3EDD41C0245753777F48AEFA296CB4A610F404`); backup инстанса создан в `minecraft\config\backups`.
- Заметки/следующий шаг: проверить в игре ходьбу, бег, резкий поворот мышью, заход в узкие места, прицеливание луком/арбалетом и бой; если будет слишком вязко - снижать `normal_smooth_halflife_horizon/vertical`, если мало плавности - поднимать их малыми шагами.

## 2026-07-03 - Анализ Smooth Third Person и Leawind Third Person

- Теги: devlog, mc-1.21.1, neoforge, mod:leawind-third-person, camera, third-person, mod:smooth-third-person-camera, analysis, diagnostics
- Цель: понять, можно ли настроить Leawind's Third Person под ощущение Smooth Third Person Camera или безопасно использовать оба мода вместе.
- Изменено: игровые jar, конфиги и инстанс не менялись; выполнен read-only анализ активных модов, конфигов, latest.log, Modrinth-версий и mixin/bytecode-точек вмешательства.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: активны `leawind_third_person-2.3.0-mc1.21-1.21.1-neoforge.jar` и `smooththirdpersoncamera-26.05.28-mc1.21.1.jar`; оба клиентские NeoForge-моды под Minecraft `1.21.1`; Leawind имеет собственные `*_smooth_halflife` для движения/смещения/дистанции камеры, Smooth Third Person сглаживает позицию камеры через простой `smoothness`; оба имеют `CameraMixin`, поэтому одновременное включение может давать конфликт за итоговую позицию камеры.
- Заметки/следующий шаг: предпочтительный путь - оставить Leawind главным third-person модом и подбирать его smoothness-параметры; если нужно точное поведение Smooth Third Person внутри Leawind, вероятнее всего потребуется небольшой jar-патч/compat, а не только конфиг.

## 2026-07-03 - Modrinth Followed projects version folders

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mods, api
- Цель: переделать сортировку не от активных jar инстанса, а от всех Modrinth `Followed projects` аккаунта, разложив проекты по `1.21.1`, `1.20.1`, `1.21.2+` и добавляя проект во все подходящие папки.
- Изменено: создан мостик `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\sort_followed_projects.py`; создан каталог `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort` с папками `1.21.1`, `1.20.1`, `1.21.2_plus`, `links\*.url`, `projects.json`, `MODS.md`, `README.md`, `MODS_1.21.1.md`, `sort_summary.json`; обновлены `AGENTS.md` и `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\README.md`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort\MODS_1.21.1.md`; `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort\README.md`; `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort\sort_summary.json`; Modrinth collections: `https://modrinth.com/collection/o9FiiWvk`, `https://modrinth.com/collection/ZjJXEZTt`, `https://modrinth.com/collection/cnIMe6Uz`.
- Скопировано в инстанс: ничего; локальный `minecraft\mods` не менялся.
- Проверка: источник `/v2/user/jgf7XCVM/follows`; всего followed projects `804` (`mod=683`, `resourcepack=108`, `shader=6`, `modpack=5`, `project=2`); buckets: `1.21.1 = 565`, `1.20.1 = 599`, `1.21.2+ = 461`; Modrinth collections `Followed projects - 1.21.1/1.20.1/1.21.2+` имеют соответственно `565/599/461` проектов; локальные `.url` counts совпадают; JSON валиден; длинных `mrp_...` токенов в workspace не найдено.
- Заметки/следующий шаг: для задач про "Followed projects" использовать `sort_followed_projects.py` и каталог `modrinth_followed_version_sort`; каталог `modrinth_version_sort` относится только к активным jar текущего инстанса.

## 2026-07-03 - Modrinth version folders for active mods

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mods, api
- Цель: отсортировать активные локальные моды текущего инстанса по поддержке Minecraft `1.21.1`, `1.20.1`, `1.21.2+`, сделать локальные папки-каталоги, Modrinth collections и markdown-список всех модов под `1.21.1`.
- Изменено: создан мостик `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\sort_instance_mods.py`; обновлены `AGENTS.md` и `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\README.md`; сгенерирован каталог `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort` с папками `1.21.1`, `1.20.1`, `1.21.2_plus`, `.url` ссылками, `projects.json`, `MODS.md`, `README.md`, `MODS_1.21.1.md`, `sort_summary.json`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort\MODS_1.21.1.md`; `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort\README.md`; `C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort\sort_summary.json`; Modrinth collections: `https://modrinth.com/collection/aXQVySlE`, `https://modrinth.com/collection/TUVhUJF3`, `https://modrinth.com/collection/S8lCCWdj`.
- Скопировано в инстанс: ничего; папка `minecraft\mods` не менялась.
- Проверка: активные jar сопоставлены через Modrinth SHA-512 `/v2/version_files`; matched `91`, unmatched local-only `11`; buckets: `1.21.1 = 91`, `1.20.1 = 89`, `1.21.2+ = 80`; JSON-артефакты валидны; локальные папки содержат соответственно `91/89/80` `.url` ссылок и `90/1/11` copied local jars; длинных `mrp_...` токенов в workspace не найдено.
- Заметки/следующий шаг: в папках для чужих версий copied local jar не считать гарантированной сборкой под эту версию; для фактической загрузки использовать `projects.json` и `latest_matching_file_url`. Скрипт предпочитает loader локального jar при выборе matching version, а коллекции Modrinth создаёт только если коллекции с такими именами ещё нет.

## 2026-07-03 - Modrinth account access helper

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mods, api
- Цель: настроить для мастерской авторизованный доступ к Modrinth и добавить правила работы с Modrinth use cases.
- Изменено: токен сохранён в пользовательскую переменную окружения `MODRINTH_TOKEN`; добавлен раздел `Modrinth` в `AGENTS.md`; создан read-only помощник `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\modrinth_api.ps1` и краткий README; удалён открытый файл `modrinth_PAT.md`, где лежал токен.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\modrinth_api.ps1`; `C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\README.md`; обновлён `C:\Users\godbless\Desktop\dsds\AGENTS.md`.
- Скопировано в инстанс: ничего.
- Проверка: `/v2/user` подтверждает аккаунт `m-fedurin` (`jgf7XCVM`); helper успешно выполняет `me`, `search`, `versions`, `user-projects`; найден draft-проект `immersivevr`; проверка по рабочей папке не нашла файлов с длинным `mrp_...` токеном.
- Заметки/следующий шаг: для Modrinth API использовать заголовок `Authorization` со значением из `MODRINTH_TOKEN`, без `Bearer`; для опасных действий вроде публикации, редактирования проекта или удаления всегда получать отдельное подтверждение пользователя.

## 2026-07-03 - Проверка доступа к Modrinth

- Теги: devlog, mc-1.21.1, neoforge, modrinth, mods, api, access-check
- Цель: проверить, есть ли у Codex авторизованный доступ к аккаунту Modrinth пользователя.
- Изменено: файлы сборки, инстанса и конфиги не менялись; выполнена только read-only проверка доступных инструментов, переменных окружения, локальных папок Modrinth/Theseus и кэша ElyPrismLauncher.
- Артефакты: новых артефактов нет.
- Скопировано в инстанс: ничего.
- Проверка: отдельного Modrinth-коннектора/инструмента нет; переменные `MODRINTH_TOKEN`, `MODRINTH_API_TOKEN`, `MODRINTH_AUTH_TOKEN`, `MR_TOKEN` не заданы; команды `modrinth`, `theseus`, `packwiz`, `ferium`, `mrpack-install` не найдены; локальные папки Modrinth App/Theseus не найдены; публичный API Modrinth отвечает, но `/v2/user` без токена возвращает `401`.
- Заметки/следующий шаг: для действий от имени аккаунта нужен подключенный Modrinth-инструмент или токен/CLI, который пользователь явно предоставит и разрешит использовать.

## 2026-07-03 - Atmospherica rain fog and transitions

- Теги: devlog, mc-1.21.1, neoforge, mod:atmospherica, fog, clouds, weather, rain
- Цель: смягчить переходы между смежными/переходными биомами Atmospherica и уменьшить неиграбельно плотный дождевой туман там, где `fogEnd` был слишком маленьким.
- Изменено: в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\atmospherica.json` обновлены `transitionSpeed` для 120 биомных профилей по ранее настроенной шкале `0.65-1.25`; для погодных профилей поднят `fogEnd` у дождя/грозы, дождь теперь не опускается ниже `0.78`, Climate Rivers сохранены, YUNG cave-biomes сохранены.
- Артефакты: обновлён `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\atmospherica.json`; backup дефолтной копии: `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\atmospherica.json.backup-before-rain-fog-transition-20260703-003621`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\atmospherica.json`; backup инстанса: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\backups\atmospherica.json.20260703-003621.before-rain-fog-transition.bak`.
- Проверка: оба JSON валидны; `byBiome = 148`, `weatherByBiome = 148`; дождевой `fogEnd`: min `0.78`, max `1.0`, avg `0.84`; SHA256 инстанса и дефолтной копии совпадает `1F03A7B1B14A6184E4703620A63973CD4C3B4633298947834901259028E7BF92`.
- Заметки/следующий шаг: в игре проверить дождь/грозу в холодных, болотных/джунглевых и речных переходах; если после теста захочется ещё яснее, следующим проходом лучше снижать погодный `density`, а не только двигать `fogEnd`.

## 2026-07-02 - Auto Third Person combat camera

- Теги: devlog, mc-1.21.1, neoforge, mod:auto-third-person, camera, third-person
- Цель: добавить в Auto Third Person режим ближнего боя: вход в третье лицо при атаке, возврат через 5 секунд без боя, список id оружия и пункт в меню Optimized FPS.
- Изменено: скачан и пропатчен `quat1024/AutoThirdPerson` в `C:\Users\godbless\Desktop\dsds\_work\mods\AutoThirdPerson`; добавлены `combat`, `combatDelay`, `combatWeaponIds`, `CombatReason`, клиентский NeoForge-детект атаки через attack key/hitResult и fallback `AttackEntityEvent`; `optimizedfpsmenu` обновлен до `0.1.6` с тумблером `Камера: ATP для ближнего боя`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\auto_third_person-neo-1.21.1-2.2-combat-godbless.jar`; `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.6-neoforge-1.21.1.jar`; `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\auto_third_person-client.toml`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\auto_third_person-neo-1.21.1-2.2-combat-godbless.jar`; `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.6-neoforge-1.21.1.jar`; `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\auto_third_person-client.toml`; старые `auto_third_person-neo-1.21.1-2.2.jar` и `optimizedfps-sodium-menu-0.1.5-neoforge-1.21.1.jar` переименованы в `.disabled`; backup конфига: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\auto_third_person-client.toml.backup-before-combat-atp-20260702-224836`.
- Проверка: Gradle `:Neo-1.21.1:jar` успешен на Gradle 8.8/Java 21; меню собрано через текущий `javac @build\javac-args.txt` workflow с прежними предупреждениями Kotlin-аннотаций; `en_us.json`/`ru_ru.json` валидны; jar metadata/contents проверены; SHA256 финальных и instance-копий совпадают.
- Заметки/следующий шаг: в игре проверить удар по мобу из первого лица, возврат через 5 секунд, повторную атаку, ручной F5 и ограничение `combatWeaponIds`; ATP jar имеет имя `2.2-combat-godbless`, внутренняя версия upstream trunk - `2.3`.

## 2026-07-02 - Particle preset and Auto Third Person in Sodium menu

- Теги: devlog, mc-1.21.1, neoforge, mod:auto-third-person, camera, third-person, particles, visual-effects, sodium, config-menu
- Цель: попробовать реализовать общий пресет количества частиц и добавить в страницу `Optimized FPS` горячий тумблер Auto Third Person.
- Изменено: `optimizedfpsmenu` обновлен до `0.1.5`; добавлен пункт `Частицы: количество эффектов` с режимами `Выкл`/`Меньше`/`Стандартно`, который применяет live/config API `eg_particle_interactions`, `particlerain`, `fallingleaves` и `Subtle Effects`; в группу камеры добавлен тумблер `Камера: авто-переключение лица` для `auto_third_person`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.5-neoforge-1.21.1.jar`; исходники обновлены в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.5-neoforge-1.21.1.jar`; версия `0.1.4` переименована в `.jar.disabled` для отката.
- Проверка: Java-сборка прошла успешно; `en_us.json` и `ru_ru.json` валидны; jar содержит новые классы `AutoThirdPersonOptionStorage`/`ParticlePresetOptionStorage`, переводы, логотип и `META-INF`; SHA256 финальной и инстанс-копии совпадает `206FA8F39B3603599F7DC9EDF64BBA912F3097812B5FADA39EA6F32B137B808D`.
- Заметки/следующий шаг: ATP поддерживает горячее включение/выключение через `AutoThirdPerson.instance.state.modEnabled`, но этот флаг не сохраняется в `auto_third_person-client.toml` и работает как штатная временная клавиша мода; пресет частиц меняет реальные конфиги только после нажатия Apply, поэтому перед широким использованием стоит проверить в игре переходы `Выкл -> Меньше -> Стандартно` и убедиться, что Subtle Effects принимает изменения без открытия своего GUI.

## 2026-07-02 - Particle preset feasibility analysis

- Теги: devlog, mc-1.21.1, neoforge, particles, visual-effects
- Цель: оценить, можно ли добавить в меню `Optimized FPS` общий пресет количества частиц для `eg_particle_interactions`, `SubtleEffects`, `Falling Leaves` и `Particle Rain`.
- Изменено: игровой инстанс, jar-моды и конфиги не менялись; выполнен read-only анализ jar/config API.
- Артефакты: новых артефактов нет; выводы даны в ответе пользователю.
- Скопировано в инстанс: ничего.
- Проверка: через `javap` подтверждены `ConfigHandler.instance()/save()/load()` у `eg_particle_interactions`, singleton-конфиги `ModConfigs.*` и `Config.save()/onUpdateClient()` у SubtleEffects/fzzy_config, `ModConfigSpec.ConfigValue.set()/save()` у Falling Leaves, `ConfigManager.config/save()/load()` у Particle Rain.
- Заметки/следующий шаг: патч делать через live config API, а не через внешнюю правку TOML/JSON; для SubtleEffects обязательно вызывать `save()` и `onUpdateClient()` у затронутых config-групп, иначе изменения могут не примениться до перезапуска/GUI.

## 2026-07-02 - Smooth Camera sensitivity slider

- Теги: devlog, mc-1.21.1, neoforge, smooth-camera, camera
- Цель: добавить в страницу `Optimized FPS` слайдер чувствительности Smooth Camera Movement, не трогая силу сглаживания.
- Изменено: `optimizedfpsmenu` обновлен до `0.1.4`; в группе `Камера` добавлен пункт `Камера: чувствительность плавности` со слайдером `10-100%`, привязанным к `SmoothCameraConfig.getBaseSensitivity()` / `setBaseSensitivity(...)`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.4-neoforge-1.21.1.jar`; исходники обновлены в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.4-neoforge-1.21.1.jar`; версия `0.1.3` переименована в `.jar.disabled` для отката.
- Проверка: Java-сборка прошла без ошибок; `en_us.json` и `ru_ru.json` валидны; jar содержит обновленный `OptimizedFpsSodiumMenu`; SHA256 финальной и инстанс-копии совпадает `861C34FB5050C6FE37F3CC9B1F998A6BA2C23BFBB2EF9155848C62890D3E9D0D`.
- Заметки/следующий шаг: текущий конфиг Smooth Camera при установке jar не менялся (`baseSensitivity=0.2`, `enabled=true`); после перезапуска Minecraft проверить слайдер в Sodium settings -> Optimized FPS.

## 2026-07-02 - Auto HUD restart tooltip

- Теги: devlog, mc-1.21.1, neoforge
- Цель: дописать в подсказку переключателя Auto HUD, что для применения требуется перезапуск игры.
- Изменено: `optimizedfpsmenu` обновлен до `0.1.3`; в `en_us.json` и `ru_ru.json` тултип `HUD: автоматическое скрытие` получил пометку про restart.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.3-neoforge-1.21.1.jar`; исходники обновлены в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.3-neoforge-1.21.1.jar`; версия `0.1.2` переименована в `.jar.disabled` для отката.
- Проверка: Java-сборка прошла без ошибок; `en_us.json` и `ru_ru.json` валидны; SHA256 финальной и инстанс-копии совпадает `1B8FFBF57548DDE6E673C112F1C39FA3E0634E7EB641215E04BC66C349EFC435`.
- Заметки/следующий шаг: логика переключателей не менялась; после перезапуска Minecraft проверить подсказку в Sodium settings -> Optimized FPS.

## 2026-07-02 - Auto HUD and Smooth Camera Sodium toggles

- Теги: devlog, mc-1.21.1, neoforge, smooth-camera, camera, sodium, config-menu
- Цель: добавить в страницу `Optimized FPS` два эргономичных переключателя: Auto HUD dynamic mode и Smooth Camera Movement enable/disable.
- Изменено: мини-мод `optimizedfpsmenu` обновлен до `0.1.2`; добавлены группы `Интерфейс`/`Камера` с пунктами `HUD: автоматическое скрытие` и `Камера: плавное движение`; Auto HUD пишет только `dynamicOnLoad` в `autohud.json5` и вызывает `AutoHud.loadConfig()`, Smooth Camera использует `SmoothCameraConfig.setEnabled(...)`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.2-neoforge-1.21.1.jar`; исходники обновлены в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.2-neoforge-1.21.1.jar`; версия `0.1.1` переименована в `.jar.disabled` для отката.
- Проверка: Java-сборка прошла без ошибок; `en_us.json` и `ru_ru.json` валидны; jar содержит новые AutoHud/SmoothCamera storage-классы; SHA256 финальной и инстанс-копии совпадает `14F5CDF196F498FB8E87A4ED5077D546E1B646D7F474BBAAAC441EEF4FE46946`.
- Заметки/следующий шаг: текущие конфиги при установке jar не менялись (`dynamicOnLoad=true`, `smoothcameramovement enabled=true`); требуется перезапуск Minecraft и проверка страницы Sodium settings -> Optimized FPS.

## 2026-07-02 - Sodium menu adapter candidate audit

- Теги: devlog, mc-1.21.1, neoforge, sodium, config-menu
- Цель: проверить текущий инстанс и оценить, какие моды проще всего разбирать/адаптировать под пункты в новом меню `Optimized FPS` через Sodium Options API.
- Изменено: игровой инстанс, jar-моды и конфиги не менялись; выполнен read-only аудит `minecraft\mods`, `minecraft\config` и свежего `latest.log`.
- Артефакты: новых артефактов нет; выводы даны в ответе пользователю.
- Скопировано в инстанс: ничего.
- Проверка: просмотрены активные jar и конфиги; через `javap` подтверждены публичные config/storage API у MoreCulling, Chunks Fade In, Dynamic FPS, Camera Overhaul, Falling Leaves, Ok Zoomer, AsyncParticles, Sodium Extra, Sodium Extras, Particle Rain, Sound Physics Perfected и No Chat Reports; в логе также видны Fabric jar, которые сейчас пропускаются загрузчиком.
- Заметки/следующий шаг: начинать перенос с модов, где есть public config storage/save API или уже готовая Sodium-интеграция; mixin/startup/server/worldgen настройки выносить только с пометкой restart-required или не трогать.

## 2026-07-02 - Импорт старого devlog без мусора

- Теги: devlog, mc-1.21.1, neoforge, notes, historical-import, jar, patch
- Цель: разобрать старый сырой devlog из вложения и перенести только полезный контекст без устаревших задач, повторов и неподтверждённых заметок.
- Изменено: старый сырой devlog разобран в отдельную заметку `_work\notes\filtered_import_from_old_devlog.md`, без устаревших задач, повторов и неподтверждённых заметок.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\notes\filtered_import_from_old_devlog.md`.
- Скопировано в инстанс: ничего.
- Проверка: заметка читается как UTF-8; заголовки находятся по поиску `Filtered Import`, `Structure Shield`, `NumFlux`, `Enhanced Audio r7`, `Snowy Vanilla Vegetation Patch`.
- Заметки/следующий шаг: не переносились списки модов на добавление, старые 1.20.1/Embeddium-рецепты и темы, которые уже подробно есть в текущем журнале.

## 2026-07-02 - Punchy Better Combat in Sodium menu

- Теги: devlog, mc-1.21.1, neoforge, sodium, config-menu
- Цель: вынести настройку Punchy `bettercombatCompat` в созданную страницу настроек Sodium, чтобы ее можно было переключать из общего меню сборки.
- Изменено: мини-мод `optimizedfpsmenu` обновлен до `0.1.1`; placeholder-страница заменена на страницу `Optimized FPS` с пунктом `Punchy: поддержка Better Combat`; переключатель читает `PunchyConfig.snapshot()` и сохраняет через `PunchyConfig.applyAndSave(...)`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.1-neoforge-1.21.1.jar`; исходники обновлены в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.1-neoforge-1.21.1.jar`; старая версия `0.1.0` переименована в `.jar.disabled` для отката.
- Проверка: Java-сборка прошла без ошибок; `en_us.json` и `ru_ru.json` валидны; jar содержит классы, переводы, `mod_logo.png` и `META-INF/neoforge.mods.toml`; SHA256 финальной и инстанс-копии совпадает `B37FDCAA8CBC7A46FA34ED871D3AA64E713355CCF5F4C743653DF39E07B51A93`.
- Заметки/следующий шаг: текущий `punchy_config.json` не менялся, `bettercombatCompat` остается `false` до переключения в игре; нужно перезапустить Minecraft и проверить пункт в Sodium settings -> Optimized FPS.

## 2026-07-02 - Sodium menu config workflow research

- Теги: devlog, mc-1.21.1, neoforge, sodium, config-menu, config, defaults
- Цель: оценить, можно ли в будущем выносить настройки других модов в созданную страницу Sodium options и как безопасно это делать.
- Изменено: игровой инстанс и jar не менялись; подготовлен workflow-документ для будущих Sodium Options API адаптеров конфигов.
- Артефакты: `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu\SODIUM_MENU_CONFIG_WORKFLOW.md`; также скачан source jar Sodium Options API в рабочую build-папку для анализа.
- Скопировано в инстанс: ничего.
- Проверка: подтверждены установленные Sodium `0.6.13`, Sodium Options API `1.0.10`, Reese's Sodium Options и Forgified Fabric API; изучены локальные классы API/Sodium и примеры текущих конфигов `minecraft\config`.
- Заметки/следующий шаг: для будущих опций использовать adapter-подход: live/API-настройки применять сразу, файловые настройки помечать по фактическому режиму применения, mixin/startup/jar toggles считать restart-required.

## 2026-07-02 - Sodium placeholder pack menu

- Теги: devlog, mc-1.21.1, neoforge, sodium, config-menu
- Цель: проверить, можно ли добавить собственный пункт/страницу сборки в меню настроек Sodium через установленный Sodium Options API.
- Изменено: создан маленький клиентский NeoForge-мод `optimizedfpsmenu`, который регистрирует страницу `UNTITLED` в Sodium options и один placeholder-переключатель-заглушку без игрового эффекта; добавлены `en_us`/`ru_ru` переводы и временная квадратная иконка.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\optimizedfps-sodium-menu-0.1.0-neoforge-1.21.1.jar`; рабочие исходники лежат в `C:\Users\godbless\Desktop\dsds\_work\mods\optimizedfps_sodium_menu`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\optimizedfps-sodium-menu-0.1.0-neoforge-1.21.1.jar`.
- Проверка: jar собран javac под Java 21; в архиве есть `META-INF/neoforge.mods.toml`, классы, переводы и `mod_logo.png`; `en_us.json` и `ru_ru.json` валидны; иконка 512x512; SHA256 финальной и инстанс-копии совпадает `D86853E408BB195006D59ECA5099BBCBA7ECAAD3EECB7A70F4AB57F9104C22EF`.
- Заметки/следующий шаг: перезапустить игру и открыть настройки Sodium; ожидается новая секция `Optimized FPS Menu` с вкладкой `UNTITLED`. Если отображение подтвердится, в этот мод можно постепенно переносить реальные настройки сборки.

## 2026-07-02 - ESM leaf break low-volume balance

- Теги: devlog, mc-1.21.1, neoforge, extreme-sound-muffler, sound
- Цель: вернуть слышимый, но тихий звук ломания листвы после слишком жёсткого ESM mute `0.0`.
- Изменено: в `ESM\soundsMuffled.dat` все leaf-break события подняты `0.0 -> 0.06`, чтобы одиночный звук оставался слышимым, а массовый TreeChop/Leaves Be Gone burst не становился резким.
- Артефакты: обновлена финальная копия `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\ESM\soundsMuffled.dat`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\ESM\soundsMuffled.dat`.
- Проверка: `soundsMuffled.dat` валиден как JSON; SHA256 активной и финальной копий совпадает `5BD666660BD6F08F052866E0634ED7CA686640800CB88F3FCB26DA10379632F3`.
- Заметки/следующий шаг: перезапустить игру/мир для перечитывания ESM; если всё ещё тихо, следующий шаг `0.08-0.10`, если снова громко - `0.03-0.04`.

## 2026-07-02 - ESM leaf break silence pass

- Теги: devlog, mc-1.21.1, neoforge, extreme-sound-muffler, sound
- Цель: добить оставшийся слишком громкий burst звуков листвы после первичного приглушения TreeChop/Leaves Be Gone/ESM.
- Изменено: в `ESM\soundsMuffled.dat` громкость leaf-break событий снижена `0.18 -> 0.0`; добавлены leaf-like события из runtime registry: `minecraft:block.azalea.break`, `minecraft:block.flowering_azalea.break`, а также `sounds:block.acacia_leaves.break`, `sounds:block.birch_leaves.break`, `sounds:block.jungle_leaves.break`, `sounds:block.mangrove_leaves.break`, `sounds:block.spruce_leaves.break`.
- Артефакты: обновлена финальная копия `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\ESM\soundsMuffled.dat`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\ESM\soundsMuffled.dat`.
- Проверка: `soundsMuffled.dat` валиден как JSON; SHA256 активной и финальной копий совпадает `F3D2F31174D1643E870ECC1D268BD20214DB4C7AFCF60A5F54D144973A775BDB`.
- Заметки/следующий шаг: ESM читает список при загрузке, поэтому после ручной правки файла нужен перезапуск игры/мира; если burst останется, открыть ESM Recent Sounds сразу после рубки и добавить новый фактический sound id.

## 2026-07-02 - TreeChop leaf sound burst mitigation

- Теги: devlog, mc-1.21.1, neoforge, mod:treechop, particles, sound
- Цель: смягчить проблему из `hammertater/treechop#342`, где при валке дерева много leaf-break звуков складываются в один громкий burst.
- Изменено: подтверждено, что `treechop-common.toml` уже держит `breakOrDecayLeaves = "IGNORE"`; в `leavesbegone-server.toml` decay растянут `5-20` -> `12-80` тиков; в `ESM\soundsMuffled.dat` добавлены приглушения `minecraft:block.grass.break`, `minecraft:block.azalea_leaves.break`, `minecraft:block.cherry_leaves.break` до `0.18`.
- Артефакты: обновлены финальные копии `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\leavesbegone-server.toml`, `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\extremesoundmuffler-client.toml`, `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\ESM\soundsMuffled.dat`; jar сохранены в `C:\Users\godbless\Desktop\dsds\jars\ExtremeSoundMuffler-3.56_NeoForge-1.21.jar` и `C:\Users\godbless\Desktop\dsds\jars\LeavesBeGone-v21.1.1-1.21.1-NeoForge.jar`.
- Скопировано в инстанс: обновлены активные `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\leavesbegone-server.toml` и `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\ESM\soundsMuffled.dat`.
- Проверка: `soundsMuffled.dat` валиден как JSON; SHA256 активных и финальных копий совпадает для Leaves Be Gone, ESM, Extreme Sound Muffler config и обоих jar; `latest.log` подтверждает загрузку TreeChop 0.19.3, Leaves Be Gone 21.1.1 и Extreme Sound Muffler 3.56.
- Заметки/следующий шаг: перезапустить игру/мир, срубить одно и то же дерево до/после и при необходимости поднять/опустить ESM-громкость с `0.18`; если будет слышен новый конкретный leaf sound, добавить его из ESM Recent Sounds в `ESM\soundsMuffled.dat`.

## 2026-07-02 - TreeChop leaf particle spike tuning

- Теги: devlog, mc-1.21.1, neoforge, particles, visual-effects, mod:treechop, sound
- Цель: снизить серверный MSPT-спайк и клиентский particle burst при рубке деревьев через TreeChop, Falling Leaves, Particle Interactions и AsyncParticles.
- Изменено: в `treechop-common.toml` отключён debug-log, `maxTreeBlocks 1024 -> 384`, `maxLeavesBlocks 1024 -> 192`, `breakOrDecayLeaves DECAY -> IGNORE`, `maxBreakLeavesDistance 7 -> 5`; в `treechop-client.toml` отключены interior bark replacement, chopping indicator и feedback messages; в `fallingleaves-client.toml` снижены leaf size/lifespan/spawn rate/decay particles; в `eg_particle_interactions_config.json` снижены leaf break particles и block break particles; в `asyncparticles.json` `particleLimit 16384 -> 8192`, `removeIfMissedTick false -> true`.
- Артефакты: финальные копии обновлены в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\`: `treechop-common.toml`, `treechop-client.toml`, `fallingleaves-client.toml`, `eg_particle_interactions_config.json`, `asyncparticles\asyncparticles.json`, `asyncparticles\asyncparticles-mixin.properties`.
- Скопировано в инстанс: обновлены активные конфиги в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config`.
- Проверка: `eg_particle_interactions_config.json` и `asyncparticles.json` валидны; SHA256 активных и финальных копий совпадает для всех шести файлов; ключевые значения подтверждены через `rg`/JSON parse.
- Заметки/следующий шаг: проверить рубку одинакового дерева в игре со Spark: `/sparkc profiler start --thread "Server thread|Render thread|AsyncParticleTicker.*" --regex --interval 2 --ignore-sleeping`, затем срубить 2-3 дерева и остановить `/sparkc profiler stop --save-to-file --comment treechop_leaf_spike_tuned`.

## 2026-07-02 - AsyncParticles config defaults sync

- Теги: devlog, mc-1.21.1, neoforge, particles, visual-effects, mod:asyncparticles, crash, config, defaults
- Цель: досинхронизировать финальный конфиг AsyncParticles в структуру `конфиги_для_configuredefaults`, используемую как зеркало `minecraft\config`.
- Изменено: активные игровые конфиги не менялись; скопированы финальные `asyncparticles.json` и `asyncparticles-mixin.properties`.
- Артефакты: обновлены `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\asyncparticles\asyncparticles.json` и `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\asyncparticles\asyncparticles-mixin.properties`.
- Скопировано в инстанс: ничего, активный инстанс уже содержал правку.
- Проверка: SHA256 `asyncparticles.json` в инстансе и финальной папке совпадает `01CAE506930D0CF81D4284914C9BF30ADD1C63328ADB988104E6AA6A2A142B90`; SHA256 `asyncparticles-mixin.properties` совпадает `02F6DA2960834CCB21A9BCD242307582AB99508B2135E443277AA038BDCC5BBB`.
- Заметки/следующий шаг: прежняя дополнительная копия под `конфиги_для_configuredefaults\config\asyncparticles\asyncparticles.json` оставлена как есть, но актуальная сборочная копия теперь лежит также в `конфиги_для_configuredefaults\asyncparticles`.

## 2026-07-02 - AsyncParticles Falling Leaves sync tick

- Теги: devlog, mc-1.21.1, neoforge, particles, visual-effects, mod:asyncparticles, crash
- Цель: мягко исправить runtime-краш `Ticking Particle` в связке AsyncParticles/Falling Leaves без удаления визуальных модов.
- Изменено: в `config\asyncparticles\asyncparticles.json` добавлен `de.cheaterpaul.fallingleaves.util.FallingLeafParticle` в `tick.syncParticleClasses`.
- Артефакты: финальная копия создана в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\asyncparticles\asyncparticles.json`; откатная копия активного конфига сохранена в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\asyncparticles\backups\asyncparticles.json.20260702-141147.before-fallingleaves-sync.bak`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\asyncparticles\asyncparticles.json`.
- Проверка: активный и финальный JSON валидны; `tick.syncParticleClasses` содержит `de.cheaterpaul.fallingleaves.util.FallingLeafParticle`; SHA256 обеих копий совпадает `01CAE506930D0CF81D4284914C9BF30ADD1C63328ADB988104E6AA6A2A142B90`.
- Заметки/следующий шаг: проверить в игре длительной сессией; если `Ticking Particle` повторится, следующим кандидатом будет перевод ещё одного класса Falling Leaves/ParticleEngine в sync или A/B-тест без AsyncParticles/Falling Leaves.

## 2026-07-02 - Разбор краша AsyncParticles/Falling Leaves

- Теги: devlog, mc-1.21.1, neoforge, particles, visual-effects, mod:asyncparticles, crash, diagnostics
- Цель: проверить свежий crash-report и `latest.log` после фикса Entity Culling.
- Изменено: игровые конфиги и моды не менялись; выполнен только разбор логов.
- Артефакты: проанализирован `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\crash-reports\crash-2026-07-02_14.04.40-client.txt` и `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\logs\latest.log`.
- Скопировано в инстанс: ничего.
- Проверка: новый краш отличается от предыдущего Sodium/Entity Culling; причина `java.util.concurrent.CompletionException: net.minecraft.ReportedException: Ticking Particle`, внутри `AsyncParticles`, затем `ConcurrentModificationException` при `fallingleaves` `FallingLeafParticle.tick/move` и обходе `Level.getEntities`; `skipBlockEntityCulling = true` подтверждён.
- Заметки/следующий шаг: мягкий кандидат на фикс - добавить `de.cheaterpaul.fallingleaves.util.FallingLeafParticle` в `config\asyncparticles\asyncparticles.json` -> `tick.syncParticleClasses` или временно отключить async tick для проблемных частиц; альтернативно A/B-тест без Falling Leaves или без AsyncParticles.

## 2026-07-02 - Entity Culling block entity culling fix

- Теги: devlog, mc-1.21.1, neoforge, mod:entity-culling, sodium, crash
- Цель: применить мягкий фикс для краша Sodium/Entity Culling на обходе block entities.
- Изменено: в активном `entityculling.json` выставлено `skipBlockEntityCulling = true`; `skipEntityCulling` оставлен `false`, чтобы обычный culling сущностей продолжал работать.
- Артефакты: финальная копия обновлена в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\entityculling.json`; откатная копия сохранена в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\backups\entityculling.json.20260702-124721.before-skip-block-entity-culling.bak`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\entityculling.json`.
- Проверка: оба JSON-файла валидны; активная и финальная копии совпадают по SHA256 `0BA6C0FD25CE8218504C117690F8DD29F24D17186BCAA5703D1BF38B00766731`; `skipBlockEntityCulling = true`, `skipEntityCulling = false`.
- Заметки/следующий шаг: запустить игру и проверить, что краш `Failed to iterate block entities` не повторяется; если повторится, следующим временным тестом будет отключение Entity Culling целиком.

## 2026-07-02 - Разбор краша Entity Culling/Sodium

- Теги: devlog, mc-1.21.1, neoforge, sodium, config-menu, mod:entity-culling, crash, diagnostics
- Цель: проверить самый свежий crash-report и `latest.log` после падения клиента.
- Изменено: файлы инстанса не менялись; выполнен только разбор логов и конфигов.
- Артефакты: проанализирован `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\crash-reports\crash-2026-07-02_12.41.33-client.txt` и свежий `latest.log`.
- Скопировано в инстанс: ничего.
- Проверка: crash-report показывает `java.lang.RuntimeException: Failed to iterate block entities` в Sodium `ClonedChunkSection.tryCopyBlockEntities`, внутренний `Caused by` - `NullPointerException` в fastutil iterator; Sodium указывает на известный сценарий совместимости с Entity Culling. В инстансе активен `entityculling-neoforge-1.10.2-mc1.21.1.jar`; в `config\entityculling.json` `skipBlockEntityCulling = false`.
- Заметки/следующий шаг: первым мягким фиксом проверить запуск с `skipBlockEntityCulling = true`; если краш повторится, временно отключить Entity Culling целиком. В логе также остаются старые Subwild recipe errors и предупреждение FWA/MoreCulling, но они не являются непосредственной причиной этого краша.

## 2026-07-02 - Reliable Replacer foxfire ceiling-only blossoms

- Теги: devlog, mc-1.21.1, neoforge, mod:reliable-replacer, block-replacement, worldgen
- Цель: сделать замену `foxfire` на `spore_blossom` корректной для геометрии ванильного цветка: менять только потолочные варианты и добавить `long_foxfire`.
- Изменено: из `swapper.json` удалена безусловная замена `subwild:short_foxfire` на `minecraft:spore_blossom`; добавлен advanced-rule `foxfire_spore_blossom.json`, который заменяет `subwild:short_foxfire` и `subwild:long_foxfire` только при `state_properties.facing = down`, с `keep_states = false`.
- Артефакты: обновлены финальные копии `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\reliable_replacer\swapper.json` и `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\reliable_replacer\foxfire_spore_blossom.json`.
- Скопировано в инстанс: обновлены `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\reliable_replacer\swapper.json` и `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\reliable_replacer\foxfire_spore_blossom.json`; бэкап прежнего `swapper.json` сохранён в `minecraft\config\reliable_replacer\backups\swapper.json.20260702-112722.before-foxfire-stateful.bak`.
- Проверка: все четыре JSON-файла успешно читаются; в `swapper.json` нет упоминаний `foxfire`/`spore_blossom`; активная и финальная копии `swapper.json` совпадают по SHA256 `66288C82ADF83274ECCC42F5576970B89D5656227C14759875AF36CE988D15F8`, активная и финальная копии `foxfire_spore_blossom.json` совпадают по SHA256 `FF6D6A32326EC434E3F888D990147D52EF4799867D803CEE3002B014DB3536B8`.
- Заметки/следующий шаг: боковые и напольные `foxfire` теперь не заменяются на `spore_blossom`, потому что ванильный `spore_blossom` не имеет `facing` и рассчитан на крепление к нижней грани блока.

## 2026-07-02 - Reliable Replacer short foxfire to spore blossom

- Теги: devlog, mc-1.21.1, neoforge, mod:reliable-replacer, block-replacement, worldgen
- Цель: заменить генерируемый блок `subwild:short_foxfire` на ванильный `minecraft:spore_blossom` через Reliable Replacer.
- Изменено: в `minecraft\config\reliable_replacer\swapper.json` добавлена пара `"subwild:short_foxfire": "minecraft:spore_blossom"`; в `AGENTS.md` добавлено правило, что простые запросы на замену генерируемых block id делаются через Reliable Replacer, а не датапаком.
- Артефакты: обновлена финальная копия `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\reliable_replacer\swapper.json`; откатная копия активного конфига сохранена в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\reliable_replacer\backups\swapper.json.20260702-110322.bak`.
- Скопировано в инстанс: обновлён активный `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\reliable_replacer\swapper.json`.
- Проверка: оба `swapper.json` успешно читаются как JSON; `subwild:short_foxfire` указывает на `minecraft:spore_blossom`; SHA256 активной и финальной копии совпадает `B150E328B5FC8B9D9A4B8AEA38494A0ED0E310EAB3B9321FC9A64FA64B7628B2`.
- Заметки/следующий шаг: изменение будет применяться Reliable Replacer к новым/обрабатываемым участкам мира по логике мода; отдельный датапак не создавался.

## 2026-07-02 - CloudTweaks cohesive clouds min-4 mask

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: усилить фильтр `CloudTweaks_CohesiveClouds`, удалив из облачной маски все отдельные облачные островки меньше 4 пикселей.
- Изменено: `assets/minecraft/textures/environment/clouds.png` пересобрана от ванильной маски с правилом 4-связности: удалены все компоненты размера `1`, `2` и `3` пикселя. Удалено 1224 пикселя: 498 одиночных, 186 двухпиксельных и 118 трёхпиксельных островков.
- Артефакты: обновлён `C:\Users\godbless\Desktop\dsds\resoursepacks\CloudTweaks_CohesiveClouds.zip`; бэкап прошлой версии сохранён в `C:\Users\godbless\Desktop\dsds\_work\resourcepacks\CloudTweaks_CohesiveClouds\backups`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\resourcepacks\CloudTweaks_CohesiveClouds.zip`; pack добавлен последним в `options.txt`, чтобы реально перекрывать ванильную cloud texture.
- Проверка: после пересборки не осталось 4-связных облачных компонентов меньше 4 пикселей; zip содержит `pack.mcmeta` и `assets/minecraft/textures/environment/clouds.png` на верхнем уровне; SHA256 финальной и установленной копии совпадает `ACEFA7C4E69779F75ED4C06EC5352094B4695EFDEDE163BB8445983E755498B0`.
- Заметки/следующий шаг: перед правкой `options.txt` создан бэкап в `minecraft\backups`; эффект относится только к форме облачной маски, не меняет цвет, скорость, tint или Nether/End guard.

## 2026-07-02 - Cloud Tweaks instance cleanup

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: убрать лишние Cloud Tweaks jar-файлы из текущего инстанса, чтобы не было путаницы между активным jar, старым откатом и сломанной пересборкой без jarjar.
- Изменено: из `minecraft\mods` удалены `cloud_tweaks+1.21-0.3.1-neoforge.jar.disabled-20260702-103532.disabled` и `cloud_tweaks+1.21.1-0.3.1-neoforge-no-nether-clouds.jar.disabled-broken-no-jarjar-20260702-1042.disabled`.
- Артефакты: активный финальный jar сохранён в `C:\Users\godbless\Desktop\dsds\jars\cloud_tweaks+1.21-0.3.1-neoforge-no-nether-clouds-bundled.jar`.
- Скопировано в инстанс: в `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods` оставлен только `cloud_tweaks+1.21-0.3.1-neoforge-no-nether-clouds-bundled.jar`.
- Проверка: повторный список `minecraft\mods` по `*cloud_tweaks*` показывает ровно один файл.
- Заметки/следующий шаг: старые disabled-копии в инстансе удалены по прямой просьбе; для восстановления остаётся финальный jar в `jars`.

## 2026-07-02 - Cloud Tweaks bundled jar fix

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals, jar, patch
- Цель: разобрать свежий `latest.log` после установки Cloud Tweaks Nether/End guard и исправить новый startup-crash.
- Изменено: причина свежего падения найдена в `latest.log`: пересобранный `cloud_tweaks+1.21.1-0.3.1-neoforge-no-nether-clouds.jar` потерял вложенную jarjar-библиотеку `opengl-grl`, из-за чего Mixin не мог загрузить `net.not_thefirst.lib.gl_render_system.shader.ProgramManager`. Финальный jar пересобран на основе прежнего рабочего Cloud Tweaks jar с сохранением `META-INF/jars/opengl-grl-0.1.1-beta.1.jar`; внутрь заменён только исправленный `LevelRendererMixin.class`.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\cloud_tweaks+1.21-0.3.1-neoforge-no-nether-clouds-bundled.jar`.
- Скопировано в инстанс: установлен `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\cloud_tweaks+1.21-0.3.1-neoforge-no-nether-clouds-bundled.jar`; сломанный jar без jarjar переименован в `.disabled-broken-no-jarjar-20260702-1042`.
- Проверка: в установленном jar есть `META-INF/jarjar/metadata.json`, `META-INF/jars/opengl-grl-0.1.1-beta.1.jar` и исправленный `LevelRendererMixin.class`; `javap` подтверждает `Float.isNaN(getCloudHeight())` перед `CallbackInfo.cancel()`; SHA256 финальной и установленной копии совпадает `D1E9B3CA77C970D60D0F950D41F5ABE6C196A758623CB760FC2FC1736C1CE6D8`.
- Заметки/следующий шаг: последний crash report в `crash-reports` был старый (`2026-07-02 06:41:59`) и относился к несовместимой версии Reese's Sodium Options; свежий сбой фиксировался по `latest.log`, нового crash report для него не было. После запуска проверить, что клиент проходит дальше mixin-загрузки.

## 2026-07-02 - Cloud Tweaks Nether/End cloud guard

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: исправить критический баг, при котором Cloud Tweaks рисовал пользовательские облака в Нижнем мире и потенциально в Энде.
- Изменено: в `_work/mods/better_clouds/common/src/main/java/net/not_thefirst/story_mode_clouds/mixin/LevelRendererMixin.java` добавлена vanilla-совместимая проверка `client.level.effects().getCloudHeight()`: если высота облаков `NaN`, mixin не отменяет ванильный `renderClouds` и не запускает renderer Cloud Tweaks. Это сохраняет кастомные облака в Overworld и отключает их в измерениях без ванильных облаков.
- Артефакты: `C:\Users\godbless\Desktop\dsds\jars\cloud_tweaks+1.21.1-0.3.1-neoforge-no-nether-clouds.jar`.
- Скопировано в инстанс: установлен `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\cloud_tweaks+1.21.1-0.3.1-neoforge-no-nether-clouds.jar`; старый `cloud_tweaks+1.21-0.3.1-neoforge.jar` переименован в `.disabled-20260702-103532`.
- Проверка: `.\gradlew.bat :neoforge:build` успешен; `javap` на установленном jar подтверждает `ClientLevel.effects() -> DimensionSpecialEffects.getCloudHeight() -> Float.isNaN(...)` перед `CallbackInfo.cancel()`; SHA256 финальной и установленной копии jar совпадает `CB3D0F4D3F2521C1A8A99C2ECAEC1A17C96BAC663903D1FA7FFBC45B0647D33D`.
- Заметки/следующий шаг: Minecraft-клиент из Codex не запускался; после запуска проверить Nether и End: облаков быть не должно, Overworld должен сохранить текущий `Atmospheric Veil Duo` визуал и Atmospherica tint.

## 2026-07-02 - Cloud Tweaks softer cohesive clouds

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: сделать Cloud Tweaks облака чуть прозрачнее и уменьшить количество одиночных квадратных облачных сегментов без тяжёлого jar-патча.
- Изменено: в активном `cloud_configs.json` и пресете `atmospheric_veil.json` уменьшена непрозрачность слоёв: `Ambient atmospheric wash` `BASE_ALPHA 24 -> 20`, `Core rolling shelf` `BASE_ALPHA 214 -> 198`; создан ресурс-пак `CloudTweaks_CohesiveClouds.zip`, который переопределяет `assets/minecraft/textures/environment/clouds.png` и убирает 483 одиночные/почти одиночные клетки из ванильной облачной маски.
- Артефакты: `C:\Users\godbless\Desktop\dsds\resoursepacks\CloudTweaks_CohesiveClouds.zip`; рабочая папка `C:\Users\godbless\Desktop\dsds\_work\resourcepacks\CloudTweaks_CohesiveClouds`; обновлены финальные конфиги в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\resourcepacks\CloudTweaks_CohesiveClouds.zip`; pack добавлен последним в `options.txt`, чтобы перекрывать ванильную `clouds.png`; активный Cloud Tweaks конфиг и пресет обновлены.
- Проверка: JSON-файлы валидны; ресурс-пак содержит `pack.mcmeta` и `assets/minecraft/textures/environment/clouds.png` на верхнем уровне; SHA256 zip в мастерской и инстансе совпадает `B31C2FA938216630FAE67D798C5697AC5873D2746DD45EBA27E1ACFAA3396FE9`; активный конфиг и ConfigureDefaults-копия совпадают `96B755F5102A98DF40FE93A045B7C1ADC506F353E740C1BB0412AA6F399DE2C7`.
- Заметки/следующий шаг: перед правкой сделаны откатные копии в `minecraft\config\cloud_tweaks\backups` и `minecraft\backups`; одиночность облаков не настраивается напрямую JSON-конфигом Cloud Tweaks, поэтому использован лёгкий ресурс-пак с обработанной маской.

## 2026-07-02 - Cloud Tweaks Atmospheric Veil Duo

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: исправить слишком слабую/нулевую на вид скорость слоёв Cloud Tweaks и переделать визуал из четырёхслойного пресета в более читаемый дуэт: отдельный ambient-слой и выразительный core-слой.
- Изменено: `config/cloud_configs.json` и пресет `atmospheric_veil.json` переведены на 2 слоя: `Ambient atmospheric wash` на высоте `190` (`NORMAL_FAST`, `BASE_ALPHA 24`, `speedX 0.35`, `speedZ 0.12`) и `Core rolling shelf` на высоте `203` (`NORMAL`, `BASE_ALPHA 214`, `CLOUD_Y_SCALE 3.8`, `speedX 1.2`, `speedZ 0.45`); `CLOUD_GRID_SIZE` выставлен в `128`, `COLOR_MODE = VANILLA` сохранён.
- Артефакты: обновлены `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\cloud_configs.json`, `cloud_presets\atmospheric_veil.json`, `cloud_presets\presets.json`; финальные копии обновлены в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config`.
- Скопировано в инстанс: активный конфиг и пресет Cloud Tweaks обновлены в текущем Minecraft-инстансе.
- Проверка: все JSON-файлы успешно читаются; активный конфиг, активный пресет и финальные копии ConfigureDefaults совпадают по SHA256 `4A87647D0329963D6BA3FD6BC0BFE79CF1E27CB9B1495FB84D8F33716619E542`.
- Заметки/следующий шаг: перед правкой сделаны откатные копии в `minecraft\config\cloud_tweaks\backups` с меткой `20260702-094951`; скорости теперь подобраны под фактический GUI установленного jar, где слайдер `Speed X/Z` работает в крупном диапазоне.

## 2026-07-02 - ConfigureDefaults folder semantics

- Теги: devlog, mc-1.21.1, neoforge, config, defaults
- Цель: уточнить правила мастерской для `конфиги_для_configuredefaults`, чтобы папка использовалась как источник финальных дефолтных конфигов сборки, а не как место для бэкапов.
- Изменено: в `AGENTS.md` обновлено описание `конфиги_для_configuredefaults/` и раздел `Работа с инстансом`: бэкапы теперь нужно складывать рядом с исходным конфигом, в `backups`/`backup` папку мода или `_work`, а в ConfigureDefaults отправлять только проверенные финальные конфиги с сохранением структуры путей.
- Артефакты: обновлён `C:\Users\godbless\Desktop\dsds\AGENTS.md`.
- Скопировано в инстанс: ничего.
- Проверка: текст инструкции перечитан после правки.
- Заметки/следующий шаг: при будущих изменениях `minecraft\config` сначала делать откатную копию вне `конфиги_для_configuredefaults`, затем обновлять там только финальную итерацию конфига.

## 2026-07-02 - Cloud Tweaks Atmospheric Veil preset

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals
- Цель: собрать красивый четырёхслойный пресет Cloud Tweaks под Atmospherica cloud tint: движущиеся облака, нижний и верхний лёгкие veil-слои, два основных объёмных слоя и мягкий fade без лишнего удара по FPS.
- Изменено: активный `config/cloud_configs.json` переведён на пресет `Atmospheric Veil` с `COLOR_MODE = VANILLA`, четырьмя слоями на высотах 190, 201, 214 и 236; усилен рабочий `DYNAMIC_POSITIONAL` fade через `FADE_ALPHA`/`TRANSITION_RANGE`; сохранён `CLOUD_GRID_SIZE = 64`, без тяжёлых `POPULATED` и `BEVELED` режимов.
- Артефакты: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\cloud_presets\atmospheric_veil.json`; копии в `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\cloud_configs.json` и `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\cloud_presets\atmospheric_veil.json`.
- Скопировано в инстанс: обновлены `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\cloud_configs.json`, `cloud_presets\atmospheric_veil.json` и регистрация пресета в `cloud_presets\presets.json`.
- Проверка: JSON-файлы валидны; активный конфиг, инстанс-пресет и копии ConfigureDefaults совпадают по SHA256 `C027F30C1D4969AE5A002B859E904F5313E9C860340D2873099D1A706C4185D8`.
- Заметки/следующий шаг: Atmospherica tint сохраняется через `COLOR_MODE = VANILLA`; при просадке FPS первым кандидатом на смягчение будет третий слой или верхний veil, а не размер сетки всего пресета.

## 2026-07-02 - Atmospherica night cloud tint

- Теги: devlog, mc-1.21.1, neoforge, mod:atmospherica, fog, clouds, weather, visuals
- Цель: разделить дневную и ночную силу cloud tint, чтобы днём можно было держать красивый сильный tint, а ночью облака не проваливались полностью в чёрный цвет неба.
- Изменено: `ClientOnly.getCloudColorTinted(...)` теперь плавно смешивает `cloudTintStrength` и новый `cloudTintNightStrength` по существующему night blend Atmospherica; в `FogConfig` добавлено поле `cloudTintNightStrength` с дефолтом `0.25`; в `FogConfigScreen` на вкладке Sky добавлены слайдеры `Cloud tint day` и `Cloud tint night`.
- Артефакты: обновлён `jars/atmospherica-1.0.2-underground-density-cloudtint.jar`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\atmospherica-1.0.2-underground-density-cloudtint.jar`; `atmospherica-1.0.2-underground-density.jar.disabled` оставлен для отката.
- Проверка: `javac -source 21 -target 21` успешно собрал `ClientOnly`, `FogConfig`, `FogConfigScreen`, `ClientLevelCloudColorMixin`; `javap` видит `getCloudTintNightStrength`/`setCloudTintNightStrength`; SHA256 рабочей, финальной и установленной копии jar совпадает.
- Заметки/следующий шаг: Minecraft-клиент из Codex не запускался; стартовые рекомендованные значения для сборки: day `0.70`, night `0.20-0.30`.

## 2026-07-02 - Atmospherica cloud tint GUI fix

- Теги: devlog, mc-1.21.1, neoforge, mod:atmospherica, fog, clouds, weather, visuals
- Цель: сделать cloud tint заметнее и добавить видимую настройку в GUI Atmospherica после проверки, что первый патч загрузился, но эффект слишком трудно увидеть и настройка не была доступна из меню.
- Изменено: в `FogConfig` дефолт `cloudTintStrength` поднят до `0.35`; в `FogConfigScreen` на вкладке Sky добавлены `Cloud tint` slider `0.00-1.00` и кнопка `Cloud tint: ON/OFF`; `Disable/Enable all` теперь учитывает cloud tint.
- Артефакты: обновлён `jars/atmospherica-1.0.2-underground-density-cloudtint.jar`.
- Скопировано в инстанс: обновлён `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\atmospherica-1.0.2-underground-density-cloudtint.jar`; прежний `atmospherica-1.0.2-underground-density.jar.disabled` оставлен для отката.
- Проверка: `javac -source 21 -target 21` успешно собрал `ClientOnly`, `FogConfig`, `FogConfigScreen`, `ClientLevelCloudColorMixin`; jar содержит обновлённые классы, методы cloud tint видны через `javap`; SHA256 всех трёх копий jar совпадает.
- Заметки/следующий шаг: в текущем инстансе Cloud Tweaks jar не установлен, поэтому тест идёт по vanilla/Sodium cloud path; после запуска открыть Atmospherica GUI -> Sky и поднять `Cloud tint` до `0.50-0.70` для явной проверки, затем вернуть к комфортному значению.

## 2026-07-02 - Cloud tint для Atmospherica

- Теги: devlog, mc-1.21.1, neoforge, mod:atmospherica, fog, clouds, weather, visuals
- Цель: добавить мягкий biome sky tint для цвета облаков в текущий `atmospherica-1.0.2-underground-density`, чтобы vanilla clouds и Cloud Tweaks в `COLOR_MODE = VANILLA` брали оттенок от уже сглаженного sky color Atmospherica.
- Изменено: в `_work/mods/ATMOSPHERICS/_work/atmospherica-underground-src` добавлен `ClientLevelCloudColorMixin`, расширен `ClientOnly.getCloudColorTinted(...)`, в `FogConfig` добавлены обратносуместимые настройки `cloudTintEnabled` и `cloudTintStrength`; в stage `jar-stage-underground-density` обновлён `atmospherica.mixins.json` и заменены class-файлы.
- Артефакты: `_work/mods/ATMOSPHERICS/atmospherica-1.0.2-underground-density-cloudtint.jar`; `jars/atmospherica-1.0.2-underground-density-cloudtint.jar`.
- Скопировано в инстанс: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\atmospherica-1.0.2-underground-density-cloudtint.jar`; прежний `atmospherica-1.0.2-underground-density.jar` переименован в `.disabled`.
- Проверка: изменённые классы собраны `javac -source 21 -target 21`; jar содержит `ClientLevelCloudColorMixin.class`, обновлённый `ClientOnly.class`, `FogConfig.class` и mixin JSON; `javap` подтвердил методы `getCloudColorTinted`, `isCloudTintEnabled`, `getCloudTintStrength` и наличие `ClientLevel.getCloudColor(float)` в NeoForge `21.1.234`.
- Заметки/следующий шаг: клиент Minecraft из Codex не запускался; после запуска проверить `latest.log` на отсутствие ошибок `ClientLevelCloudColorMixin` и визуально сравнить облака на границах биомов.

## 2026-07-02 - Cloud Tweaks NeoForge patch workspace

- Теги: devlog, mc-1.21.1, neoforge, clouds, visuals, workspace, organization, jar, patch
- Цель: скачать исходники `projectAccounth/better_clouds` и подготовить окружение для патчинга Cloud Tweaks под Minecraft `1.21.1` / NeoForge `21.1.234`.
- Изменено: репозиторий скачан в `_work/mods/better_clouds`, создана ветка `patch/1.21.1-neoforge`; Gradle-схема переведена в NeoForge-focused режим через `net.neoforged.moddev`, `common/src` подключён напрямую к `neoforge`, версии обновлены на `1.21.1` и `21.1.234`, диапазон `neoforge.mods.toml` исправлен на `[1.21.1,1.21.2)`.
- Артефакты: рабочая памятка `_work/mods/better_clouds/PATCHING_NOTES.md`; тестовый jar `neoforge/build/libs/cloud_tweaks+1.21.1-0.3.1-neoforge.jar`; sources jar рядом.
- Скопировано в инстанс: ничего; мод не устанавливался в текущий Minecraft-инстанс.
- Проверка: `.\gradlew.bat :neoforge:build` успешно выполнен; metadata внутри jar содержит `version="0.3.1+1.21.1"`, NeoForge `[21.1,)`, Minecraft `[1.21.1,1.21.2)`.
- Заметки/следующий шаг: окружение готово для патчинга NeoForge-версии; исходная ветка `1.21` использовала устаревшие Architectury/Loom snapshot-плагины, поэтому сборка сфокусирована на NeoForge, а Fabric/Forge модули в текущий Gradle workspace не включены.

## 2026-07-01 - Systrace diagnostic notes

- Теги: devlog, mc-1.21.1, neoforge, systrace, diagnostics, jfr, notes
- Цель: оценить мод `AweiMC/Systrace` как дополнительный инструмент диагностики рядом со Spark.
- Изменено: скачан исходный репозиторий в `_work/tools/Systrace`; добавлена памятка `_work/tools/systrace_docs/README.md`; в `AGENTS.md` добавлена ссылка на Systrace notes; создана папка `_work/profiles/systrace`.
- Артефакты: локальный mirror Systrace на commit `af298dafd233109a2cfd57ee9f92aaccbf9a9881`; конспект команд `/stec`, `/stec jfr start`, `/stec jfr stop`, путей вывода и ограничений.
- Скопировано в инстанс: ничего; мод не устанавливался.
- Проверка: статически проверены README, Gradle metadata, NeoForge `mods.toml`, команды, Mixin, JFR event list и output paths; страницы CurseForge/Modrinth сверены на наличие сборок под `1.21.1`.
- Заметки/следующий шаг: Systrace полезен как временный JFR/thread/mixin snapshot tool, особенно когда Spark показывает здоровый TPS/MSPT, но остаются JVM/GC/thread-статтеры. Перед установкой в основной инстанс делать отдельный launch-test.

## 2026-07-01 - Анализ длинной Spark-сессии

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, analysis, diagnostics
- Цель: разобрать длинный пользовательский Spark-профиль `long_session_qol_allthreads` после обычной игровой сессии.
- Изменено: файлы инстанса не менялись; выполнен анализ последнего `_work/profiles/spark/json/latest.json` и свежего `latest.log`.
- Артефакты: профиль `_work/profiles/spark/json/20260701-035307_spark_profile-2026-07-01_03.53.03.json`; вывод по потокам `Chunk Render Task Executor`, `Render thread`, `c2me-worker`, `Server thread`, `AsyncParticleTicker`.
- Скопировано в инстанс: ничего.
- Проверка: подтверждены TPS около 20, серверный MSPT mean около 2.2-2.4 ms, p95 около 3.1 ms; после первого стартового окна минутные пики MSPT не выше 13.351 ms; свежих крашей `SoundEngine`/`LegacyRandomSource` после отключения chat sounds не найдено.
- Заметки/следующий шаг: главный практический хотспот - клиентская сборка чанков Sodium + Continuity/CTM/FRAPI; вторичные зоны внимания - Polytone/AsyncParticles и Subwild recipe errors в логе. Для следующего A/B сравнения лучше делать короткий visual-профиль в одной и той же локации.

## 2026-07-01 - Команда для длинной Spark-сессии

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler
- Цель: подобрать безопасный общий Spark-профиль для длительной игровой сессии без чат-спама и чрезмерного размера JSON.
- Изменено: файлы не менялись; дана рекомендация использовать all-threads CPU profile с более редким `--interval 20` и `--ignore-sleeping`, без `tickmonitor`.
- Артефакты: команда `/sparkc profiler start --thread * --interval 20 --ignore-sleeping` и stop-команда с `--save-to-file --comment long_session_qol_allthreads`.
- Скопировано в инстанс: ничего.
- Проверка: сверены локальные Spark docs по флагам `--thread *`, `--interval`, `--ignore-sleeping`, `--save-to-file`, `tickmonitor`.
- Заметки/следующий шаг: перед длинной сессией убедиться, что `tickmonitor` выключен командой `/sparkc tickmonitor` при необходимости.

## 2026-07-01 - Анализ свежих Spark-прогонов

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, analysis, diagnostics
- Цель: проверить свежие JSON-профили после пользовательских прогонов Spark.
- Изменено: файлы инстанса не менялись; выполнен анализ профилей `rf1_visuals_ctm_chunk_rebuild` и двух коротких `rf2_worldgen_c2me_workers`.
- Артефакты: вывод по горячим потокам: `Chunk Render Task Executor` с Sodium/Continuity/FRAPI в visual-прогоне; `c2me-worker` с worldgen/chunk status в worldgen-прогонах; рекомендация выключить оставшийся `tickmonitor`.
- Скопировано в инстанс: ничего.
- Проверка: JSON-файлы в `_work/profiles/spark/json` прочитаны через `JSON.parse`; свежий `latest.log` проверен на повтор звукового краша.
- Заметки/следующий шаг: перед новыми профилями выполнить `/sparkc tickmonitor` без флагов, чтобы выключить шумный монитор; затем сделать A/B visual-прогон без `reshaded` или без CTM/Continuity overlay.

## 2026-07-01 - Отключение chat sounds в Sounds

- Теги: devlog, mc-1.21.1, neoforge, config, disable
- Цель: убрать риск повторного краша звукового движка при спаме системных/чатовых сообщений после конфликта `spark tickmonitor` + `Sounds`.
- Изменено: в `minecraft\config\sounds\chat.json` отключены `typingSoundEffect`, `messageSoundEffect`, `mentionSoundEffect`; включены `ignoreSystemChats` и `enableChatSoundCooldown`.
- Артефакты: обновлённый дефолт `конфиги_для_configuredefaults\config\sounds\chat.json`; бэкап исходного конфига `конфиги_для_configuredefaults\config\sounds\chat.json.backup-before-disable-chat-sounds-*`.
- Скопировано в инстанс: изменён существующий конфиг `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\sounds\chat.json`.
- Проверка: `chat.json` успешно разобран как валидный JSON через `ConvertFrom-Json`.
- Заметки/следующий шаг: после запуска игры проверить, что чат и системные сообщения больше не проигрывают звуки; затем можно повторить Spark-прогоны без `tickmonitor --threshold-tick 50`.

## 2026-07-01 - Разбор краша Spark tickmonitor

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, crash, diagnostics
- Цель: проверить свежий crash-report и `latest.log` после краша на команде `/sparkc tickmonitor --threshold-tick 50`.
- Изменено: инстанс Minecraft не менялся; поправлены локальные Spark-памятки `_work/tools/spark_docs/SPARK_DIAGNOSTIC_PLAYBOOK.md` и `_work/tools/spark_docs/CURRENT_BUILD_SPARK_NOTES.md`, чтобы больше не рекомендовать порог `50` как дефолт для `tickmonitor`.
- Артефакты: вывод по crash-report `crash-2026-07-01_02.44.54-client.txt`; безопасная замена команд с `--threshold-tick 120 --without-gc` и `--only-ticks-over 120`.
- Скопировано в инстанс: ничего.
- Проверка: в логе подтверждено, что `tickmonitor` начал часто писать в чат, мод `Sounds` проигрывал chat sounds из `spark-worker-pool`, затем появились `Accessing LegacyRandomSource from multiple threads` и финальный краш `SoundEngine.tickNonPaused` / `ConcurrentModificationException`; в crash-report фигурируют mixin-хуки `dynamic_fps`, `asyncparticles`, `sound_physics_perfected`, `sounds`.
- Заметки/следующий шаг: для worldgen-прогона временно не использовать шумный `tickmonitor`; запускать saved profiler по worker-потокам или высокий порог без GC-чата.

## 2026-07-01 - Аудит red flags текущего инстанса

- Теги: devlog, mc-1.21.1, neoforge
- Цель: проверить текущий Minecraft-инстанс на заметные красные флаги в модлисте, ресурс/дата-паках, конфигурациях и логах перед дальнейшим расширением сборки.
- Изменено: файлы инстанса не менялись; выполнен только аудит состава `mods`, `resourcepacks`, `config`, Paxi/datapacks, `options.txt`, свежего `latest.log` и последнего Spark JSON.
- Артефакты: устный список red flags и топ-3 рекомендуемых Spark-прогона для визуального стека, worldgen/C2ME и runtime allocation/particles/sound.
- Скопировано в инстанс: ничего.
- Проверка: подтверждены 82 активных jar, 1 disabled jar, тяжелая активная цепочка ресурспаков, валидный Paxi pack_format 48, ошибки Polytone/Subwild/reshaded/Sodium/ImmediatelyFast/C2ME/AsyncParticles/SoundPhysics в логах и здоровый серверный MSPT в последнем Spark baseline.
- Заметки/следующий шаг: перед добавлением новых модов сделать три коротких профиля `/sparkc` и сравнить результаты с текущим baseline; особенно проверить `reshaded_1.21.1_sodium_extended_fixed`, Continuity/CTM и worldgen-пакеты.

## 2026-07-01 - Локальная документация Spark

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, docs, tools
- Цель: скачать официальные Spark-доки/вики в мастерскую и закрепить правила диагностики производительности через Spark.
- Изменено: добавлены `_work/tools/spark_docs/spark-docs`, `_work/tools/spark_docs/spark-wiki`, локальный индекс `README.md`, русская карта решений `SPARK_DIAGNOSTIC_PLAYBOOK.md`, заметки по текущей сборке `CURRENT_BUILD_SPARK_NOTES.md`; в `AGENTS.md` добавлен раздел `Диагностика производительности и Spark`.
- Артефакты: локальные Markdown/MDX-доки Spark, playbook с командами `/sparkc` по симптомам, правила A/B-проверки конкретных и оптимизационных модов.
- Скопировано в инстанс: ничего.
- Проверка: подтверждены последние коммиты зеркал `spark-docs` и `spark-wiki`; проверено наличие нового раздела Spark в `AGENTS.md`.
- Заметки/следующий шаг: перед будущими задачами про лаги/FPS/TPS/моды читать `SPARK_DIAGNOSTIC_PLAYBOOK.md` и релевантные официальные страницы Spark, затем давать пользователю готовую команду и сценарий теста.

## 2026-07-01 - Исправление Spark JSON bridge

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, json, spark-profile
- Цель: остановить повторную конвертацию одного Spark-профиля и исправить невалидный JSON после `spark2json`.
- Изменено: `spark-profile-bridge.ps1` теперь пишет stdout Node напрямую в файл как байтовый UTF-8 поток, помечает неудачные входы как обработанные, фильтрует только реальные Spark-коды ссылок и скрывает шум валидатора.
- Артефакты: валидный `_work/profiles/spark/json/latest.json`; битые UTF-16/ложные JSON-дубликаты перенесены в `_work/profiles/spark/logs/bad-encoding-json`.
- Скопировано в инстанс: ничего.
- Проверка: реальный `.sparkprofile` сконвертирован в JSON; `latest.json` успешно прочитан через `JSON.parse`; контрольный цикл watcher прошёл без повторной конвертации.
- Заметки/следующий шаг: для следующих прогонов закрывать старое окно bridge перед обновлением скрипта и запускать `start-spark-json-bridge.cmd` заново.

## 2026-07-01 - Spark JSON bridge

- Теги: devlog, mc-1.21.1, neoforge, spark, performance, profiler, json, spark-profile
- Цель: настроить мастерскую под низкоуровневый разбор Spark-профилей без обязательного просмотра WebUI.
- Изменено: клонирован `lucko/spark2json` в `_work/tools/spark2json`; добавлена обвязка `_work/tools/spark_profile_bridge` для watch/convert режима; созданы выходные папки `_work/profiles/spark/{incoming,raw,json,logs}`.
- Артефакты: `spark-profile-bridge.ps1`, `start-spark-json-bridge.cmd`, `README.md`; npm-зависимости `spark2json` установлены локально.
- Скопировано в инстанс: ничего, Minecraft-инстанс не менялся.
- Проверка: watcher успешно прошёл один цикл `-Mode watch -Once`; Spark-профилей пока нет, поэтому конвертация реального `.sparkprofile` будет проверяться после первого прогона в игре.
- Заметки/следующий шаг: запускать bridge перед `/sparkc profiler stop --save-to-file`; JSON будет складываться в `_work/profiles/spark/json`, последний профиль дублируется как `latest.json`.

## 2026-06-30 - Текущая карта workspace

- Теги: devlog, mc-1.21.1, neoforge, workspace, organization
Базовая папка мастерской:

```text
C:\Users\godbless\Desktop\dsds
```

Актуальный Minecraft-инстанс:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)
```

Контекст инстанса на момент уборки:

- Minecraft: `1.21.1`
- NeoForge: `21.1.234`
- Managed pack: `Optimized fps 1.21.1 3.1.23`
- Папка игры: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft`

Рабочие зоны:

- `_work/resourcepacks/` - ресурспаки, Polytone, CTM, Whimscape, визуальные и текстурные патчи.
- `_work/mods/` - моды, jar-патчи, реверс, портирование и NeoForge-проекты.
- `_work/datapacks/` - датапаки и data/worldgen-паки.
- `_work/tools/` - скрипты, сортировщики и вспомогательные инструменты.
- `_work/notes/` - общие долговременные заметки и архивы старых справочных devlog-блоков.
- `_inbox/` - сырые входящие файлы перед разбором.
- `_archive/legacy/` - старые бэкапы, дубли и материалы, которые нельзя удалять без прямой просьбы.

Стабильные выходы:

- `resoursepacks/` - финальные zip-ресурспаки.
- `jars/` - финальные jar.
- `datapacks/` - финальные датапаки.
- `конфиги_для_configuredefaults/` - зеркала/бэкапы конфигов для ConfiguredDefaults и Paxi.

Правила для агента закреплены в корневом `AGENTS.md`. Перед задачами читать `AGENTS.md` и этот верхний раздел журнала.

## 2026-06-30 - Уборка мастерской dsds

- Теги: devlog, mc-1.21.1, neoforge, workspace, organization
- Цель: разложить хаотичную папку `dsds` по рабочим зонам для удобной работы с Codex.
- Изменено: созданы `_work/`, `_archive/legacy/`, `_inbox/`, сохранены стабильные выходы `resoursepacks/`, `jars/`, `datapacks/`, `конфиги_для_configuredefaults/`.
- Артефакты: добавлен корневой `AGENTS.md`; этот журнал получил новую верхнюю карту workspace.
- Скопировано в инстанс: ничего, задача была организационная.
- Проверка: структура создана, большая часть старых папок перенесена по категориям; инстанс подтверждён как Minecraft `1.21.1` / NeoForge `21.1.234`.
- Заметки/следующий шаг: Windows удерживал несколько рабочих папок открытыми, поэтому они временно остались на верхнем уровне до снятия блокировки.

### Таблица переезда

| Старый путь | Новый путь |
| --- | --- |
| `ctm_maker` | `_work/resourcepacks/ctm_maker` |
| `whimscape+watercaustics` | `_work/resourcepacks/whimscape+watercaustics` после снятия блокировки |
| `grass` | `_work/resourcepacks/grass` |
| `grassgen` | `_work/resourcepacks/grassgen` |
| `saturation` | `_work/resourcepacks/saturation` |
| `yellow_filter` | `_work/resourcepacks/yellow_filter` |
| `Snowy Vanilla Vegetation Patch` | `_work/resourcepacks/Snowy Vanilla Vegetation Patch` |
| `3d_itemsFIX` | `_work/resourcepacks/3d_itemsFIX` |
| `sound_delete` | `_work/resourcepacks/sound_delete` |
| `assets` | `_work/resourcepacks/assets` |
| `письки` | `_work/resourcepacks/письки` |
| `polytone` | `_work/resourcepacks/polytone` после снятия блокировки |
| `sodium_core_shaders_support` | `_work/resourcepacks/sodium_core_shaders_support` |
| `ATMOSPHERICS` | `_work/mods/ATMOSPHERICS` |
| `Nyctophobia` | `_work/mods/Nyctophobia` после снятия блокировки |
| `smoothcameramovement` | `_work/mods/smoothcameramovement` после снятия блокировки |
| `web` | `_work/mods/web` |
| `arche` | `_work/datapacks/arche` |
| `clumpy_grass` | `_work/datapacks/clumpy_grass` |
| `More Biomes 1.21.4.zip` | `_work/datapacks/More Biomes 1.21.4.zip` |
| `fix_fa_patch.py` | `_work/tools/fix_fa_patch.py` |
| `fix_paths.py` | `_work/tools/fix_paths.py` |
| `modrinth_filter.py` | `_work/tools/modrinth_filter.py` |
| `patch_mcmeta.py` | `_work/tools/patch_mcmeta.py` |
| `mr_sort` | `_work/tools/mr_sort` |
| `rp_backups` | `_archive/legacy/resourcepack_backups/rp_backups` |
| `pack.png` | `_archive/legacy/pack.png` |

---
