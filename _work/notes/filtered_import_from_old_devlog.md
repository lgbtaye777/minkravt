# Filtered Import: полезные заметки из старого сырого devlog

<!-- tags: notes, historical-import, old-devlog, resourcepack, worldgen, sound, spark, mc-1.21.1, neoforge -->

Источник: старый неотфильтрованный лог из вложения `pasted-text.txt`, разобран 2026-07-02. Ниже оставлены только заметки, которые могут пригодиться будущему агенту. Старые задачи "добавить мод", повторы уже существующих разделов, 1.20.1-специфичные рецепты и неподтвержденные идеи сюда не перенесены.

## Resourcepack / Connector Hygiene

### Pack overlays и FA/Whimscape/Forager-патчи

Старый важный кейс: некоторые Fresh Animations-патчи и совместимые ресурспаки используют `overlay_*` папки из `pack.mcmeta`, чтобы держать разные ассеты под разные версии Minecraft. В наблюдавшейся связке NeoForge + Sinytra Connector часть overlay-слоёв фактически игнорировалась: `.properties` из базового слоя ссылались на вариантные текстуры, а сами `*.png` лежали только в `overlay_*`. Итогом были `FileNotFoundException` и фиолетово-чёрные текстуры в кадре.

Практическое правило: если у FA/ETF/EMF-пака пропадают variant-текстуры, сначала проверить, не лежат ли нужные файлы только в `overlay_*`. Надёжный фикс для такого пака - собрать flattened-копию, где содержимое всех нужных `overlay_*` перенесено в базовый слой, и проверить `pack.mcmeta`.

### Пакетные пути и `ResourceLocation`

Для старых OptiFine/Fabric ресурспаков перед интеграцией в текущую сборку держать санитарную процедуру:

- пути внутри `assets/` должны быть lowercase;
- пробелы и папки вроде `New folder` ломают загрузку ресурсов;
- после переименования файлов нужно обновлять ссылки в `.properties`, `.json`, `.jem` и похожих конфигах;
- для совместимости pack format предпочитать нативный `supported_formats` в `pack.mcmeta`, а не моды, которые патчат UI выбора паков.

Локальные инструменты:

```text
C:\Users\godbless\Desktop\dsds\_work\tools\fix_paths.py
C:\Users\godbless\Desktop\dsds\_work\tools\patch_mcmeta.py
```

### Один ответственный за sky/render pipeline

Старая заметка по OptiFine sky-пакам: одновременные FSB/Optiboxes/Skyboxify-style парсеры могут скрывать или перехватывать ошибки друг друга. Один мод может "глотать" битый слой, другой на том же паке крашит рендер, а третий вообще не получает управление из-за mixin-приоритета.

Правило: для конкретного слоя рендера оставлять один основной механизм. Не держать "мёртвые" парсеры просто на всякий случай.

Для проверки неба/skybox-паков: тестировать рассвет/закат как худший сценарий по альфа-блендингу и смотреть Spark по `Render thread`, `LevelRenderer.renderSky` и пакетам конкретного мода.

## Worldgen / Structures

### Structure Shield как идея для защищённых структур

Если понадобится запретить ломать/ставить блоки внутри конкретных структур, рассмотреть `Structure Shield`. Важное ограничение: он видит только то, что зарегистрировано как `worldgen/structure`. Если `/locate structure <namespace:id>` не находит объект, мод, скорее всего, тоже не сможет его защитить.

Настраивается двумя слоями:

- serverconfig мира: `saves\<world>\serverconfig\structure_shield-server.toml`;
- datapack с тегами, лучше через Paxi для всех миров.

Минимальные datapack-файлы:

```text
data/structure_shield/tags/worldgen/structure/structure_shield_protected.json
data/structure_shield/tags/blocks/structure_shield_breakable.json
data/structure_shield/tags/blocks/structure_shield_placeable.json
```

Использовать `"replace": false`, чтобы добавить свои значения и не стереть дефолты. Старый пример `pack_format` из лога был для Forge 1.20.1, для текущего Minecraft `1.21.1` формат нужно проверять заново.

### IDAS, C2ME, Async и зависания worldgen

Старый диагноз по крупным структурам: IDAS сам по себе был рабочим, но в связке с агрессивной асинхронной генерацией появлялись зависания при `/locate structure`, телепорте к структуре и выходе из мира на `Saving world`.

Подозрительные признаки в логах:

```text
c2me-worker
Sync load chunk ... to status minecraft:full
waiting for chunks to unload
Async Locator -> Should always be able to create a chunk
```

Если снова появится такой класс проблем, не обвинять IDAS первым. Сначала сделать A/B-тест без C2ME/Async/AsyncLocator-Refined или с максимально осторожным C2ME Lite-конфигом:

```text
replaceImpl = false
asyncSerialization = false
optimizeStructureWeightSampler = false
useDensityFunctionCompiler = false
optimizeAquifer = false
noTickViewDistance = false
autoSave = VANILLA
```

### NumFlux не возвращать без отдельного теста

Старый баг: `NumFlux-1.0.2` ломал pathfinding зомби и, вероятно, других мобов с `GroundPathNavigator`. Мобы выбирали цель и наносили контактный урон, но не могли нормально строить путь и стояли на месте.

Вывод: если снова возникнет "мобы живые, но не ходят", проверить моды с mixin в `net.minecraft.world.level.pathfinder` и не возвращать NumFlux без отдельного контролируемого теста.

## Resourcepacks / Visual Packs

### `p1kl's 3D Items`

Этот пак нельзя чистить простым удалением моделей или текстур: он использует item definitions, модели, текстуры, overlay-версии, `.rpo`, Hold My Items Lua и Punchy compatibility. Простое удаление часто даёт missing texture.

Для точечного удаления предметов использовать уже созданный инструмент:

```text
C:\Users\godbless\Desktop\dsds\_work\resourcepacks\3d_itemsFIX\remove_pikl_3d_item.py
```

Он должен чистить связанные item-definition, модели, текстуры, `.rpo`, overlay-версии и compatibility-слои.

### Enhanced Audio r7

Старый кейс: если из ресурспака удалить `.ogg`, но в `sounds.json` остался `"replace": true`, Minecraft может не вернуться к ванильному звуку, а получить тишину или ошибку.

Для Enhanced Audio r7 уже был сделан чистящий скрипт:

```text
C:\Users\godbless\Desktop\dsds\_work\resourcepacks\sound_delete\cleaner.py
```

Логика: удалить ненужные `.ogg`, затем почистить `sounds.json` от ссылок на отсутствующие файлы и пустых блоков с `"replace": true`. После установки в игре прожать `F3 + T`.

### A Good Place placement animations

У `A Good Place` встроенный Default Place Animations работает слишком широко через `has_collision`, поэтому цепляет сундуки, функциональные блоки, glass panes, redstone и другую некубическую мелочь. Старое рабочее направление - не blacklist, а whitelist: переписать `all_blocks.json` так, чтобы анимации применялись только к нормальным строительным/full-block категориям.

Минус whitelist-подхода: модовые строительные блоки не попадут в анимации автоматически, пока их ID/теги не добавлены явно.

### Snowy Vanilla Vegetation Patch

Полезная старая работа: вместо патча мода `Visual Snowy Leaves` был сделан отдельный Polytone resource pack overlay для Minecraft `1.21.1`, который белит ванильную листву и траву при снегопаде в холодных биомах.

Рабочая папка:

```text
C:\Users\godbless\Desktop\dsds\_work\resourcepacks\Snowy Vanilla Vegetation Patch
```

Идея:

- не трогать основной Whimscape;
- ставить overlay выше Whimscape;
- целиться только в `#minecraft:leaves`, `minecraft:short_grass`, `minecraft:tall_grass`;
- для Polytone `1.21.1` использовать старую math-expression систему: `RAIN`, `TEMPERATURE`, `DOWNFALL`, `SKY_LIGHT`, `step()`, `lerp()`;
- не использовать новую scripting-форму `g.rain()` / `o.temperature()` без проверки версии.

Рабочая логика `x_axis`:

```text
lerp(step(RAIN, 0.05) * (1 - step(TEMPERATURE, 0.15)), TEMPERATURE, 1)
```

Смысл: если идут осадки и биом холодный, брать белую правую область colormap; иначе брать обычный temperature tint.

### Drodi Villagers + Fresh Animations

Старый вывод: Drodi Villagers / конкретный FA eye-fix-патч был нестабилен с Fresh Animations `1.10.x` через EMF/ETF. Даже merged-пак частично помогал, но после `F3+T`, рестарта или reload проблема с глазами возвращалась.

Практическое правило: если ресурспак чинится только ручным выключением/включением и ломается после каждого reload, лучше не тащить его в сборку как обязательный слой.

### Shine и чёрные облака

Если после включения Shine облака становятся чёрными, не обязательно отключать Bloom/Shading целиком. Старый фикс:

```text
Shine settings -> Particles -> Minecraft Cloud -> Enabled = Off
```

После этого Cloud Presets и основные эффекты Shine могут продолжать работать, а облака возвращаются к нормальному цвету.

## Sound / Placement Notes

### Sound Physics Perfected

Старый вывод по настройке: мод работает через ray traced audio от игрока, отражения, muffling через блоки и OpenAL/EAX reverb. Главная субъективная проблема была в слишком "wet" ревербе на поверхности. Настраивать стоит не как "выключить реверб", а как сделать его короче, темнее и более контекстным:

- уменьшить общий wet;
- прижать outdoor;
- усилить разницу indoor/outdoor;
- укоротить хвост;
- снизить яркость реверба;
- оптимизировать ray count / bounce / proc range без убийства фичи.

Ограничение: конфигом нельзя сделать настоящий forest profile, если мод не понимает биом/тип леса напрямую.

### Resonance

Старый поиск не нашёл готовый публичный порт TalonFloof/Resonance под Minecraft `1.21.1`. Если тема всплывёт снова, не считать наличие 1.21.11-ветки доказательством совместимости с текущим инстансом.

## External Log Helpers

- `mclo.gs` полезен для быстрой публикации логов и шаринга.
- `mcdoctor.ai` может помочь с типовыми ошибками, но для текущего стека NeoForge + Connector + Sodium + ETF/EMF + resourcepack/shader overrides не заменяет локальный разбор, Spark-профили и проверку конкретных jar/config.

## Не перенесено намеренно

- Списки "добавить мод" из старого MRPACK-раздела: они быстро устаревают и требуют свежей проверки версий.
- Старые 1.20.1 Embeddium/Forge-рецепты: текущий инстанс `1.21.1` на NeoForge с Sodium, поэтому такие заметки нельзя применять напрямую.
- Spark-cheatsheet из старого лога: вместо него уже есть актуальные локальные Spark-доки и правила в `AGENTS.md`.
- ReShaded, Sodium Core Shader Support, Smooth Camera Movement, Cloud Tweaks, Reliable Replacer, Chase the Skies и Arche: эти темы уже подробно есть в текущем `DEV_LOG.md`.
