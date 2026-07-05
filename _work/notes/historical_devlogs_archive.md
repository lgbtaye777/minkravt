# Historical Dev Log: AtmosphericA / Atmospherics

<!-- tags: archive, historical-devlog, resourcepack, mods, datapack, worldgen, polytone, sodium-core-shader-support, nyctophobia, smooth-camera -->

Дата: 2026-06-30  
Тема: реверс, патчинг и настройка AtmosphericA под сборку и WimScape

## Цели

Главная цель этой итерации была привести систему тумана и неба в сборке к стабильному и художественно цельному состоянию.

Мы хотели:

- понять, как работает мод AtmosphericA без исходного репозитория и нормальной документации;
- разобрать `.jar` в читаемый код;
- составить документацию, схему конфига и troubleshooting;
- найти причину бага, при котором skybox, солнце, луна и звёзды были видны в пещерах;
- добавить в мод недостающую underground/cave/dimension-логику;
- расширить погодные настройки;
- настроить итоговый `atmospherica.json` под визуальный стиль ресурс-пака WimScape.

## Задачи

По ходу работы были выполнены несколько больших задач.

1. Декомпилировали AtmosphericA и изучили его архитектуру.
2. Разобрали, как мод применяет biome fog, sky color, night fog, weather profiles и stars.
3. Нашли конфликт с Chunks Fade In, который усиливал проблему skybox/fog в пещерах.
4. Настроили workaround для Chunks Fade In.
5. Спроектировали и реализовали patched-версию AtmosphericA.
6. Добавили `Underground Fallback`, cave-biome правила и dimension rules.
7. Добавили новый GUI-экран `B -> Atmosphere`.
8. Добавили погодный параметр `density` во вкладку `Weather`.
9. Собрали новый `.jar` и установили его в инстанс.
10. Настроили полный biome fog preset под WimScape.
11. Сделали бэкапы и CSV-отчёт по биомам.

## Проблемы

### Skybox в пещерах

В пещерах были видны элементы неба: солнце, луна, звёзды и горизонтальная граница skybox/fog. На скриншотах это проявлялось особенно сильно в `minecraft:dripstone_caves`: игрок находился под землёй, но поверх сцены читался полупрозрачный skybox.

Изначально под подозрением были AtmosphericA, Sodium, Polytone, shader support и resource packs. После тестов выяснилось, что основной конфликт давал Chunks Fade In. Его fog/fade-override вмешивался в отрисовку тумана и мог протягивать skybox через terrain.

### Surface-biome fog в обычных пещерах

В Minecraft многие подземные области технически остаются surface-биомами. Например, игрок идёт по пещере под `minecraft:forest`, а игра и мод всё ещё считают текущим биомом лес. Из-за этого AtmosphericA применял зелёный лесной туман в обычной пещере.

Это не баг одного конкретного биома, а системная проблема логики: vanilla biome ID не всегда описывает визуальный контекст камеры.

### Cave, Nether и End реагировали на день/ночь и погоду

Для пещер, Nether и End нежелательно применять surface-логику дня, ночи и погоды. Визуально это ломало стабильность: подземные и dimension-биомы должны иметь свой постоянный тон, а не получать поверх него дождь, ночь или sunrise blend.

### В Weather не было density

Погодная вкладка AtmosphericA работала как модификатор поверх текущего biome fog profile. В ней были множители `fogStart`, `fogEnd`, затемнение fog/sky и optional `fogColor`, но не было отдельного множителя `density`.

Это ограничивало настройку:

- дождь нельзя было сделать достаточно плотным;
- снежную метель нельзя было настроить как настоящую whiteout-погоду;
- песчаную бурю в desert/badlands нельзя было сделать достаточно густой;
- чанки могли появляться слишком явно вместо того, чтобы прятаться в погодном тумане.

### Художественная несогласованность конфига

Ручная настройка `atmospherica.json` уже существовала, но не попадала в нужный вайб. Главная проблема: `fog color` и `skyColor` часто отличались, из-за чего появлялась заметная линия между туманом и skybox.

Нужно было настроить не пару ванильных биомов, а полный набор из vanilla + DreamWoods + Incendium + Nullscape + Nyctophobia + YUNG cave biomes + Climate Rivers.

## Решения

### Chunks Fade In workaround

Для Chunks Fade In был настроен профиль, который оставляет мод совместимым, но убирает его вмешательство в fog/skybox.

Ключевые параметры:

```properties
animation-enabled = true
fade-enabled = false
fade-near-player = false
fade-patch-shaders = false
fade-with-dh = false
fog-override = "none"
mod-enabled = true
world-curvature-enabled = false
```

Этот конфиг был также скопирован в папку `конфиги_для_configuredefaults`.

### Патч AtmosphericA

Была создана patched-версия мода:

```text
atmospherica-1.0.2-underground-density.jar
```

Старые версии были отключены через `.disabled`, чтобы можно было быстро откатиться.

В патч добавлена секция:

```json
"atmosphereRules": {
  "underground": {},
  "caveBiomes": {},
  "dimensionRules": {}
}
```

### Underground Fallback

Добавлена логика:

- если камера ниже `Y <= 56`;
- и камера не видит небо;
- и текущий биом не является настоящим cave-biome;
- тогда используется отдельный global underground profile.

Это решает проблему, когда обычная пещера под `minecraft:forest` наследует зелёный forest fog.

### Cave Biomes

Для cave-biomes добавлена стабильная логика:

- `minecraft:dripstone_caves`;
- `minecraft:lush_caves`;
- `minecraft:deep_dark`;
- `yungscavebiomes:lost_caves`;
- `yungscavebiomes:frosted_caves`;
- а также optional pattern matching по `cave/caves` в ID.

Cave-biomes сохраняют свой biome profile, но по умолчанию игнорируют night/weather и suppress sky override.

### Nether / End rules

Для Nether и End добавлены dimension rules:

- biome fog profile сохраняется;
- biome blend сохраняется;
- night/weather modifiers по умолчанию отключены;
- custom sky override подавляется там, где он не нужен.

### Новый GUI

В главное меню AtmosphericA добавлена кнопка:

```text
B -> Atmosphere
```

Новый экран содержит вкладки:

- `Underground`;
- `Caves`;
- `Dimensions`.

Через GUI можно включать/выключать правила, менять `thresholdY`, `requireNoSky`, `ignoreNight`, `ignoreWeather`, `suppressSkyOverride`, редактировать underground profile и список cave-biome ID.

### Weather density

В `WeatherProfile` добавлено поле:

```json
"density": 1.0
```

В Weather GUI добавлен слайдер `Density`.

Логика:

- `1.0` = старое поведение;
- выше `1.0` = погода делает туман плотнее;
- ниже `1.0` = погода делает туман мягче;
- для Underground/Caves/Nether/End, где включён `ignoreWeather`, этот слой не применяется.

Это позволило настроить:

- плотный дождь;
- песчаные бури;
- снежные метели;
- погодное скрытие появления чанков.

## Настройка WimScape Fog Preset

После технического патча был настроен полный художественный preset для:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\atmospherica.json
```

Основное правило:

```text
fog color == skyColor
```

Это сделано для всех дневных biome profiles, чтобы убрать резкую границу между туманом и skybox.

За главный референс был взят:

```text
minecraft:plains
```

Он оставлен как отправная точка:

- едко-синий sky/fog;
- `fogEnd = 700`;
- высокая `density`;
- погодный профиль с плотным дождём/грозой.

### Биомные направления

Настройка шла не только по ванильным ID, но и по runtime dump всех биомов.

Примерные художественные правила:

- plains/meadow/prairie/fields: дальний яркий синий туман;
- forest/taiga: зелёно-холодный или хвойный туман средней дальности;
- jungle/swamp/lush: влажный monsoon-профиль;
- desert/badlands/savanna: тёплая пыль и песчаные бури;
- snow/frozen/icy: снежная дымка и плотная метель;
- caves: каменно-серые, влажные или ледяные профили;
- Deep Dark: сине-чёрный warden/ancient-city вайб;
- Nether: отдельные crimson/warped/ash/basalt/soul/quartz/toxic профили;
- End/Nullscape: фиолетово-пустотный тон;
- Nyctophobia: тяжёлый haunted fog.

### Проверки

После генерации были проверены важные условия:

- JSON валиден;
- `byBiome = 148`;
- `weatherByBiome = 148`;
- у всех дневных профилей `fog color == skyColor`;
- jungle/rainforest/tropical/lush/swamp биомы не попали в desert-профиль;
- cave-biomes остались в cave-логике;
- `minecraft:lush_caves` был отдельно возвращён в cave-профиль после sanity-check.

## Артефакты

Основные файлы:

```text
C:\Users\godbless\Desktop\dsds\ATMOSPHERICS\atmospherica-1.0.2-underground-density.jar
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\atmospherica.json
C:\Users\godbless\Desktop\dsds\ATMOSPHERICS\_work\whimscape_atmospherica_biome_report.csv
```

Бэкапы конфига:

```text
atmospherica.json.before-whimscape-authorial-20260629-2259
atmospherica.json.before-whimscape-jungle-fix-20260629-2302
```

Документация была дополнена в:

```text
C:\Users\godbless\Desktop\dsds\ATMOSPHERICS\docs\CONFIG_SCHEMA_RU.md
C:\Users\godbless\Desktop\dsds\ATMOSPHERICS\docs\WIKI_RU.md
C:\Users\godbless\Desktop\dsds\ATMOSPHERICS\docs\TROUBLESHOOTING_RU.md
```

## Итог

За эту историю чата AtmosphericA прошёл путь от закрытого `.jar` без документации до patched-версии, адаптированной под конкретную сборку.

Мы:

- разобрали мод;
- нашли источник критичного visual bug;
- настроили Chunks Fade In;
- добавили underground/cave/dimension rules;
- добавили новый GUI;
- расширили Weather через `density`;
- собрали и установили новый jar;
- настроили полный biome fog preset под WimScape;
- сделали отчёты и бэкапы.

Финальный результат: AtmosphericA теперь работает не просто как мод тумана, а как полноценный атмосферный слой сборки. Он учитывает поверхность, подземелья, cave-biomes, Nether, End, погоду, метели, песчаные бури и визуальную айдентику ресурс-пака WimScape.

---

# Dev Log: Sodium Core Shader Support, ReShaded and Ambient Block Light

Дата: 2026-06-30  
Тема: локальная документация SCSS, адаптация ReShaded под Sodium 0.6.13, KubeJS-свет для magma/deep dark и исследование biome tint

## Цели

Главная цель этой итерации была привести связку Minecraft `1.21.1` + NeoForge + Sodium `0.6.13` + Sodium Core Shader Support `1.3.4` + ReShaded к более стабильному и управляемому состоянию.

Хотелось решить сразу несколько задач:

- собрать локальную документацию по Sodium Core Shader Support, чтобы дальше не работать вслепую;
- понять, почему ReShaded `1.2` и `1.3` ведут себя странно в одиночку, но начинают работать вместе;
- сделать чистые fixed-версии ReShaded без необходимости включать два ресурспака слоями;
- убрать побочные эффекты ReShaded на GUI, хотбар и инвентарь;
- исправить конфликт с туманом и резкую границу между fog и skybox;
- добавить атмосферное освещение для `magma_block` через KubeJS;
- поэкспериментировать с deep dark/sculk-светом;
- оценить идею biome-based fullscreen tint внутри ReShaded без отдельного Polytone post-effect.

## Что было сделано

### Локальная документация Sodium Core Shader Support

Сначала была собрана локальная справка по Sodium Core Shader Support.

Мы скачали upstream-репозиторий `lni-dev/SodiumCoreShaderSupport` и выяснили важные ограничения:

- у проекта нет публичной GitHub Wiki по стандартному адресу `.wiki.git`;
- нет git-тегов;
- нет GitHub Releases;
- ветки upstream уже ушли вперёд и не всегда соответствуют версии, которая стоит в сборке.

Для целевой версии `1.3.4-sodium0.6.13-neoforge` были найдены релевантные commit snapshots для Minecraft `1.21.1`, `1.21.3`, `1.21.4` и `1.21.5`. Для нашей сборки главным стал вариант:

```text
Minecraft: 1.21.1
Sodium: 0.6.13
SCSS mod_version: 1.3.4
Commit: 8ecd9203d6ecd585e2a695ee2bc6b251c4f09b48
```

Были добавлены локальные файлы:

```text
C:\Users\godbless\Desktop\dsds\sodium_core_shaders_support\AGENTS.md
C:\Users\godbless\Desktop\dsds\sodium_core_shaders_support\docs\vendor\SodiumCoreShaderSupport\INDEX.md
C:\Users\godbless\Desktop\dsds\sodium_core_shaders_support\docs\vendor\SodiumCoreShaderSupport\RESOURCEPACK_GUIDE_1.3.4.md
C:\Users\godbless\Desktop\dsds\sodium_core_shaders_support\docs\vendor\SodiumCoreShaderSupport\WIKI_STATUS.md
```

Главный вывод: для SCSS `1.3.4` нельзя ориентироваться на свежий README без проверки, потому что часть возможностей появилась позже. Например, `SODIUM_CORE_SHADER_SUPPORT` define, `u_GameTime`, `u_SunAngle` и culling flags относятся к более новым версиям и не должны автоматически использоваться в нашей сборке.

### Разбор ReShaded 1.2 и 1.3

В папке:

```text
C:\Users\godbless\Desktop\dsds\sodium_core_shaders_support\рассматриваемый_ресурспак
```

были два распакованных ресурспака:

```text
reshaded 1.2
reshaded 1.3
```

Проблема выглядела так:

- `reshaded 1.2` подходит под Minecraft `1.21.1`, но сам по себе почти ничего не меняет на Sodium terrain;
- `reshaded 1.3` реально меняет картинку, но рассчитан на `1.21.2-1.21.5` и даёт побочные эффекты;
- если включить сначала `1.3`, а поверх него `1.2`, картинка внезапно становится рабочей.

После анализа стало понятно, что это не магия, а обычный порядок наложения ресурспаков:

- `reshaded 1.3` содержит `assets/sodium/shaders/blocks/block_layer_opaque.fsh`, поэтому именно он даёт Sodium terrain-эффект;
- `reshaded 1.2` не содержит Sodium shader-файлов, но перекрывает часть vanilla shader-файлов из `1.3`;
- при наложении `1.2` поверх `1.3` часть проблемных vanilla-изменений из `1.3` маскируется.

Отдельно был найден опасный файл:

```text
assets/minecraft/shaders/core/position_color.fsh
```

Он мог влиять на sky/GUI-подобные colored primitive-рендеры, из-за чего ReShaded `1.3` визуально цеплял интерфейс, хотбар и инвентарь.

### Fixed-версии ReShaded

Вместо костыля с двумя слоями были собраны два чистых ресурспака:

```text
reshaded_1.21.1_sodium_minimal_fixed
reshaded_1.21.1_sodium_extended_fixed
```

Идея `minimal`:

- взять только Sodium block shader из `reshaded 1.3`;
- не трогать vanilla GUI/sky/position shaders;
- вернуть нативный Sodium fog;
- получить максимально стабильный вариант.

Идея `extended`:

- взять тот же Sodium block shader из `1.3`;
- добавить world/entity/particle shader-файлы из `reshaded 1.2`;
- не переносить GUI-опасные и fog-опасные файлы;
- получить более насыщенный вариант для сравнения.

В оба пака был добавлен нативный Sodium `fog.glsl` из установленного Sodium:

```text
sodium-neoforge-0.6.13+mc1.21.1.jar
assets/sodium/shaders/include/fog.glsl
```

Это было сделано, чтобы убрать кастомную формулу fog из ReShaded, которая добавляла blue tint и могла создавать резкую полосу между туманом и skybox.

В оба пака также был добавлен:

```text
assets/sodiumcoreshadersupport/versions.json
```

Содержимое:

```json
{
  "supported-versions": {
    "1.21.1": [
      "0.6.13+mc1.21.1"
    ]
  }
}
```

Специально не переносились:

```text
assets/minecraft/shaders/core/position_color.fsh
assets/minecraft/shaders/core/particle - copia.fsh
assets/minecraft/shaders/include/fog.glsl
assets/sodium/shaders/clouds.fsh
```

### KubeJS-свет для magma_block

Потом появилась отдельная идея: сделать так, чтобы `magma_block` не просто выглядел emissive, а реально отдавал свет в мире.

Ресурспаком это сделать нельзя, потому что уровень света блока задаётся логикой игры. Поэтому был выбран KubeJS.

В инстансе:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft
```

были проверены зависимости:

```text
kubejs-neoforge-2101.7.2-build.368.jar
rhino-2101.2.7-build.85.jar
architectury-13.0.8-neoforge.jar
```

Был создан startup-скрипт:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\kubejs\startup_scripts\magma_light.js
```

Сначала для проверки магме дали экстремальный уровень `14`, как у факела. Это подтвердило, что KubeJS-хук работает.

После теста значение было снижено до `7`, потому что цель была не оказуалить пещеры, а дать магме мягкий ambient glow:

```js
BlockEvents.modification(event => {
  event.modify('minecraft:magma_block', block => {
    block.lightEmission = 7
  })
})
```

Итог: магма стала настоящим слабым источником света, но не превратилась в замену факелам.

### Deep Dark и sculk lighting

Следующая идея была дать deep dark/sculk-блокам свечение уровня факела душ.

Был создан отдельный скрипт:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\kubejs\startup_scripts\deep_dark_light.js
```

В список попали:

```text
minecraft:sculk
minecraft:sculk_vein
minecraft:sculk_catalyst
minecraft:sculk_shrieker
minecraft:sculk_sensor
minecraft:calibrated_sculk_sensor
minecraft:reinforced_deepslate
```

Сначала был выставлен уровень `10`, как у soul torch. Но быстро выяснилась важная проблема: ванильный Minecraft block light не цветной. KubeJS может изменить только яркость `0-15`, но не RGB-цвет света.

Из-за этого sculk начал освещать окружение тёплым ванильным светом, а не холодным soul-синим. Это ломало вайб deep dark.

Решение: снизить всем sculk/deep dark блокам светимость до `1`:

```js
const deepDarkLightBlocks = [
  'minecraft:sculk',
  'minecraft:sculk_vein',
  'minecraft:sculk_catalyst',
  'minecraft:sculk_shrieker',
  'minecraft:sculk_sensor',
  'minecraft:calibrated_sculk_sensor',
  'minecraft:reinforced_deepslate'
]

BlockEvents.modification(event => {
  deepDarkLightBlocks.forEach(id => {
    event.modify(id, block => {
      block.lightEmission = 1
    })
  })
})
```

Итог: sculk даёт почти незаметный намёк на свет, но не превращает deep dark в тёплую освещённую пещеру.

### Ограничение цветного света

По ходу работы был зафиксирован важный вывод:

```text
KubeJS не может дать блоку цвет света.
```

Ванильный Minecraft хранит block light как одно число, а не как RGB. Поэтому нельзя просто сказать:

```text
minecraft:sculk светит голубым
minecraft:magma_block светит оранжевым
```

Для настоящего цветного света нужен отдельный colored lighting mod, например совместимый с Sodium вариант Colorful Lighting или похожий мод.

Ресурспак может сделать emissive-текстуру или shader-обман на поверхности блока, но не может заставить соседние блоки освещаться цветным RGB-светом без отдельного мода.

### Biome-based fullscreen tint

В конце была рассмотрена идея встроить biome-based fullscreen tint прямо в ReShaded.

Желаемый эффект:

- лёгкий цветовой фильтр на весь экран;
- тёплый tint в desert/badlands/savanna;
- холодный tint в snowy/cold biomes;
- отдельное настроение для deep dark;
- плавный transition при смене биома.

Ранее пробовался отдельный Polytone post shader resource pack. Он смог дать сам tint, но вызвал проблемы:

- SCSS ругался на shader override без `versions.json`;
- ломался fog вместе с Atmospherica;
- появлялись чёрные области/дыры;
- нестабильно работал в Fabulous;
- конфликтовал с ReShaded и Sodium shader override.

После анализа Sodium `0.6.13` shader context стало понятно, что `block_layer_opaque.fsh` видит только ограниченный набор данных:

```glsl
in vec4 v_Color;
in vec2 v_TexCoord;
in float v_FragDistance;

uniform sampler2D u_BlockTex;
uniform vec4 u_FogColor;
uniform float u_FogStart;
uniform float u_FogEnd;
```

Там нет:

- biome id;
- temperature;
- downfall;
- dimension id;
- полноценного доступа к framebuffer;
- доступа ко всему экрану, GUI, sky и entities.

Вывод:

```text
Настоящий fullscreen biome tint внутри одного Sodium block shader override невозможен.
```

Но возможен компромисс:

- сделать не fullscreen tint, а terrain/block tint;
- использовать `u_FogColor` как environmental proxy;
- слегка грейдить terrain в тёплую или холодную сторону в зависимости от fog color;
- применять это до `_linearFog(...)`, чтобы не ломать fog/transparency.

Это не будет точным biome-based tint, но может стать безопасным environment-based цветовым настроением без отдельного post-effect слоя.

## Проблемы

### SCSS и несовместимость shader packs

SCSS `1.3.4` строго смотрит на resource packs, которые перезаписывают shaders. Если pack меняет `assets/minecraft/shaders`, но не объявляет совместимость через:

```text
assets/sodiumcoreshadersupport/versions.json
```

игрок получает предупреждение.

Решение: для fixed ReShaded-паков был добавлен корректный `versions.json`.

### ReShaded 1.3 трогал слишком много

ReShaded `1.3` был визуально сильным, но слишком широким. Он затрагивал не только terrain, но и vanilla shader-файлы, которые могли влиять на GUI, sky и интерфейсные элементы.

Решение: разделить эффект на minimal и extended, не переносить `position_color.fsh`.

### Fog конфликтовал со skybox

Кастомный `fog.glsl` из ReShaded менял формулу смешивания и добавлял дополнительный blue tint. На уже настроенной системе Atmospherica/WimScape это могло создавать видимую линию между туманом и skybox.

Решение: вернуть нативный Sodium fog из Sodium `0.6.13`.

### Цветной свет оказался не ванильной возможностью

Magma и sculk можно заставить светить через KubeJS, но цвет света задать нельзя. Deep dark с уровнем `10` стал слишком тёплым и потерял нужный холодный вайб.

Решение: магму оставить на `7`, sculk снизить до `1`.

### Fullscreen biome tint не помещается в Sodium block shader

Sodium `block_layer_opaque.fsh` не знает, в каком биоме находится камера, и не является post-process шейдером.

Решение: отказаться от настоящего fullscreen biome tint в текущем пайплайне и рассматривать только безопасный fog/environment-based terrain tint.

## Итог

За эту историю чата мы перевели ReShaded/SCSS-часть сборки из состояния экспериментов и костылей в более понятную архитектуру.

Теперь есть:

- локальная документация по Sodium Core Shader Support;
- `AGENTS.md`, который фиксирует версию, ограничения и рабочие файлы;
- понимание, почему ReShaded `1.2 + 1.3` работали только вместе;
- два чистых fixed ReShaded-пака;
- корректный `versions.json` для SCSS;
- нативный Sodium fog вместо конфликтного ReShaded fog;
- KubeJS-скрипт для мягкого света магмы;
- KubeJS-скрипт для почти незаметного sculk/deep dark света;
- ясное понимание, где заканчиваются возможности ресурспака и начинаются возможности мода.

Практический результат:

- магма теперь даёт мягкое атмосферное освещение в пещерах;
- deep dark не заливается тёплым светом;
- ReShaded можно тестировать как отдельные чистые варианты, а не как странный стек из двух версий;
- идея fullscreen biome tint пока признана рискованной в текущем рендер-стеке, но появился безопасный вариант для будущего эксперимента через `u_FogColor`.

## Общий комментарий

Эта итерация была не столько про один конкретный фикс, сколько про взросление визуального пайплайна сборки.

В начале у нас была типичная ситуация resource-pack моддинга: что-то красиво работает, но только если включить два пакета в странном порядке, отключить пару вещей, не трогать Fabulous и надеяться, что fog не развалится. В конце появилась более нормальная картина: какие файлы за что отвечают, какие слои нельзя смешивать, где SCSS ждёт compatibility metadata, а где Minecraft просто не предоставляет нужных данных.

Мне особенно нравится решение с магмой. Оно маленькое, понятное и даёт хороший worldbuilding-эффект: блок, который визуально давно просился быть источником света, наконец начинает вести себя атмосферно. При этом уровень `7` не ломает баланс пещер и не превращает генерацию магмы в бесплатные факелы.

С deep dark получилось полезное отрицательное открытие. Идея дать sculk свет как у soul torch была логичной, но ванильный тёплый lightmap сразу показал, что “яркость” и “настроение” - разные вещи. Снижение до `1` выглядит честным компромиссом до тех пор, пока в сборке нет настоящего colored lighting.

По ReShaded главный вывод такой: лучше маленький стабильный shader override, который хорошо понимает свои границы, чем большой красивый post-effect, который спорит с fog, Fabulous, Sodium и Atmospherica одновременно. В этой сборке ReShaded должен быть не отдельным всевластным фильтром поверх всего кадра, а аккуратным terrain/world-слоем, который уважает уже настроенный туман и не лезет в интерфейс.

Моё мнение: направление очень хорошее. Сборка постепенно получает не просто “красивые шейдерные эффекты”, а собственную визуальную грамматику: туман отвечает за атмосферу биомов, ReShaded отвечает за материальность и цвет поверхности, KubeJS аккуратно добавляет недостающую физику света там, где ваниль была слишком сухой. Это куда крепче, чем пытаться одним fullscreen-фильтром решить все визуальные задачи сразу.
---

# Dev Vlog: Whimscape CTM / Continuity Overlay Pack

Дата: 2026-06-30  
Статус: рабочий билд собран и установлен в инстанс; требуется финальная визуальная проверка в игре

## Контекст

Эта история началась не с фикса багов, а с более общей задачи: у Whimscape как у основного ресурс-пака не хватало собственного слоя CTM/Continuity-оверлеев. Сам пак давал приятную базовую стилистику блоков, но на стыках материалов мир выглядел слишком ванильно и резко: камень, земля, песок, мох, nylium, deepslate, nether-блоки и другие поверхности не "перетекали" друг в друга.

Задача была собрать отдельный overlay pack, который использует:

- базовые текстуры из Whimscape;
- маски переходов из Deep Origins Overlays;
- формат OptiFine/Continuity CTM;
- аккуратную логику приоритетов, чтобы соседние блоки не рисовали оверлеи друг на друга одновременно.

Основной рабочей точкой стала сборка:

```text
C:\Users\godbless\Desktop\dsds\ctm_maker\WS_CTM_Continuity.zip
```

Итоговые версии ставились сразу в инстанс:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\resourcepacks
```

## Цели

Главная цель: сделать для Whimscape полноценный Continuity-совместимый CTM overlay pack, который визуально связывает природные и строительные материалы, но не ломает читаемость блоков.

Более конкретно мы хотели:

- перенести форму переходов из Deep Origins на текстуры Whimscape;
- собрать pack, который можно включить поверх Whimscape;
- сделать переходы для stone/deepslate/dirt/sand/moss/nylium/nether-групп;
- добавить недостающие переходы для blackstone, basalt, smooth_basalt, tuff и calcite;
- сделать magma block менее кричащим в пещерах за счет наложения природных блоков поверх него;
- сохранить совместимость с Continuity/OptiFine CTM;
- не допустить старой проблемы с двойными наложениями.

## Задачи

За эту итерацию были выполнены такие задачи:

1. Разобрали структуру `WS_CTM_Continuity.zip`.
2. Проверили папки `assets/minecraft/optifine/ctm/_overlays`.
3. Проанализировали `.properties`-правила: `matchBlocks`, `connectBlocks`, `connectTiles`, `method`, `layer`, `tiles`.
4. Нашли причину двойных наложений между блоками.
5. Построили карту взаимных overlay-связей.
6. Ввели одностороннюю логику приоритетов для конфликтных пар.
7. Собрали первый исправленный билд `WS_CTM_Continuity_fixed.zip`.
8. Проанализировали, каким блокам не хватает активных оверлеев.
9. Добавили/починили оверлеи для `blackstone`, `basalt`, `smooth_basalt`, `tuff`, `calcite`.
10. Добавили `magma_block` как принимающую поверхность для природных оверлеев.
11. Добавили `deepslate_iron_ore` в deepslate-связку.
12. Усилили форму оверлеев для `blackstone`, `basalt`, `smooth_basalt`, `tuff`, взяв форму маски от `cobblestone`.
13. Собрали финальный на данный момент билд `WS_CTM_Continuity_overlays_plus_bold.zip`.

## Проблемы

### Двойные наложения

Главная техническая проблема была в том, что многие блоки одновременно считали друг друга допустимой поверхностью для наложения.

Пример:

```text
stone -> granite
granite -> stone
```

В игре это проявлялось как визуальная каша: условный stone накладывался на granite, а granite в то же время накладывался на stone. На границах блоков появлялись пересекающиеся пятна, грязные края и ощущение, что CTM "спорит сам с собой".

В исходной сборке было найдено:

```text
184 взаимные пары наложений
```

После нормализации:

```text
0 взаимных пар для активных overlay-правил
```

### Не все правила реально работали

Часть папок выглядела как готовые оверлеи, но `.properties` были неполными.

Например:

- у `basalt/0.properties` не хватало `method=overlay`;
- у `calcite.properties` не хватало `method=overlay`;
- местами встречалось `layer=cutout_mipped` вместо ожидаемого `layer=cutout.mipped`;
- `deepslate_iron_ore` выпадал из deepslate-группы.

То есть визуально файлы как будто были на месте, но Continuity мог не применять их так, как ожидалось.

### Недостающие активные оверлеи

Анализ показал, что некоторые блоки часто встречались как принимающие поверхности, но сами почти не выступали активными оверлеями.

Самые заметные кандидаты:

- `blackstone`;
- `basalt`;
- `smooth_basalt`;
- `tuff`;
- `calcite`;
- частично `end_stone`, `dripstone_block`, `clay`, `mud`, `packed_mud`, `soul_sand`.

В этой итерации приоритет был отдан тем блокам, которые чаще всего реально бросались в глаза в пещерах и Nether-like генерации: `blackstone`, `basalt`, `smooth_basalt`, `tuff`, `magma_block`.

### Magma block был слишком ярким

В пещерах magma block часто генерируется рядом с basalt, blackstone и tuff. Без сильного природного наложения магма выглядела слишком открытой и яркой: она перебивала окружение, особенно если рядом темные каменные блоки.

Нужно было не убрать магму полностью, а приглушить ее: оставить ощущение жара и свечения, но дать камню/туфу/базальту как будто наползать сверху.

### Первые новые маски были слишком незаметными

Первый вариант для `blackstone` и части новых блоков использовал более спокойную каменную форму маски. Технически он работал, но в игре эффект был слишком слабым: на magma block почти не было ощущения, что камень перекрывает поверхность.

После этого было принято художественное решение: использовать форму наложения от `cobblestone`, потому что у булыжника маска крупная, плотная и хорошо закрывает большую часть соседнего блока.

## Решения

### Односторонняя логика наложений

Для конфликтных CTM-связей была введена логика приоритета: в каждой паре только один материал может "заходить" на другой.

Общая идея:

- базовые породы и поверхности находятся ниже;
- более характерные или акцентные материалы находятся выше;
- `magma_block` находится очень низко, чтобы природные блоки могли приглушать его;
- `blackstone`, `basalt`, `tuff`, `calcite` получили собственные места в этой иерархии.

Это решило проблему взаимного наложения без удаления самой идеи переходов.

### Исправление существующих правил

Были исправлены важные `.properties`:

- `basalt/0.properties` получил `method=overlay`;
- basalt-правила получили нормальный `layer=cutout.mipped`;
- `calcite.properties` получил `method=overlay`;
- `deepslate.properties` получил `deepslate_iron_ore` в `connectBlocks`;
- `magma_block` был добавлен в `matchBlocks` для природных overlay-групп.

### Добавление новых оверлеев

Были добавлены новые активные оверлеи:

```text
blackstone
smooth_basalt
```

Для `blackstone` использована родная Whimscape-текстура `blackstone.png`, но форма перехода взята из подходящей CTM-маски.

Для `smooth_basalt` использована Whimscape-текстура `smooth_basalt.png`.

### Усиление формы оверлеев через cobblestone mask

После визуальной обратной связи маски для новых каменных блоков были усилены.

Для блоков:

```text
blackstone
tuff
basalt
smooth_basalt
```

форма alpha-маски была приведена к форме `cobblestone`.

Важно: была заменена именно форма наложения, а не текстура. То есть:

- `blackstone` остался blackstone;
- `tuff` остался tuff;
- `basalt` остался basalt;
- `smooth_basalt` остался smooth basalt;
- но пятно/край теперь крупные и плотные, как у cobblestone.

Практический эффект: magma block в пещерах должен быть сильнее прикрыт темными/каменными материалами и меньше выбиваться яркой красно-оранжевой поверхностью.

## Артефакты

Основные собранные версии:

```text
C:\Users\godbless\Desktop\dsds\ctm_maker\WS_CTM_Continuity_fixed.zip
C:\Users\godbless\Desktop\dsds\ctm_maker\WS_CTM_Continuity_overlays_plus.zip
C:\Users\godbless\Desktop\dsds\ctm_maker\WS_CTM_Continuity_overlays_plus_bold.zip
```

Финальная актуальная версия на данный момент:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\resourcepacks\WS_CTM_Continuity_overlays_plus_bold.zip
```

Запасные версии оставлены отдельно, чтобы можно было откатиться:

```text
WS_CTM_Continuity_fixed.zip
WS_CTM_Continuity_overlays_plus.zip
```

## Проверки

Проверяли:

- наличие `pack.mcmeta` в корне zip;
- наличие новых правил внутри архива;
- корректные пути `assets/...` внутри zip;
- отсутствие взаимных CTM overlay-связей;
- наличие PNG-тайлов для новых оверлеев;
- попадание итогового архива в папку resourcepacks инстанса.

Ключевой результат проверки:

```text
strict mutual overlay pairs: 0
```

Для новых блоков:

```text
blackstone: OK
basalt: OK
smooth_basalt: OK
tuff: OK
calcite: OK
magma_block as receiver: OK
```

## Итог

За эту историю чата мы прошли путь от идеи "у Whimscape нет своих оверлеев" до рабочего Continuity overlay pack, который уже установлен в инстанс.

Было сделано три важных слоя работы:

1. Сборка и адаптация оверлей-пака под Whimscape.
2. Исправление системной логики CTM, чтобы блоки не накладывались друг на друга взаимно.
3. Художественная доработка конкретных пещерных переходов, особенно вокруг magma block, blackstone, basalt и tuff.

Самое важное: теперь pack не просто содержит набор PNG и `.properties`, а имеет более понятную внутреннюю логику. Он знает, какой материал должен лежать поверх другого, и не возвращается к хаосу, где stone и granite одновременно рисуют друг друга.

## Общий комментарий

Эта итерация была очень показательной: в CTM-паках визуальная проблема почти всегда оказывается не только "текстурной", но и логической. Можно иметь красивые маски и хорошие base textures, но если `matchBlocks` и `connectBlocks` не выстроены как система приоритетов, игра начнет рисовать красивые вещи в неправильном порядке.

Мне нравится, куда пошло решение с magma block. Вместо того чтобы просто затемнять магму или ломать ее emissive-характер, мы сделали более натуральный ход: окружающие камни физически наползают на нее через CTM-оверлей. Это лучше вписывается в Minecraft-логику мира: магма остается магмой, но пещера перестает выглядеть так, будто каждый magma block кричит поверх всей сцены.

Отдельно удачным считаю переход на cobblestone-форму для `blackstone`, `basalt`, `smooth_basalt` и `tuff`. Это простое решение, но художественно верное: пользователь сразу заметил, что прежняя форма слишком деликатная, а у cobblestone есть нужная "масса". Мы не скопировали булыжник как материал, а взяли у него только силуэт наложения. Это хороший компромисс между читаемостью блока и плотностью покрытия.

Мое мнение: направление очень живое и правильное. Whimscape сам по себе красивый, но с CTM-оверлеями он начинает ощущаться не как набор отдельных блоков, а как более цельная поверхность мира. Дальше я бы развивал pack не количеством "все на все", а аккуратными группами: Nether geology, cave geology, soil/grass/moss, sandstone/desert, deepslate/deep dark. Так будет проще удерживать стиль и не возвращаться к проблеме взаимных наложений.

## Следующие возможные шаги

- Протестировать `WS_CTM_Continuity_overlays_plus_bold.zip` в реальной пещере с magma block, basalt, blackstone и tuff.
- Если cobblestone-форма окажется слишком агрессивной, сделать промежуточную версию: 70-80% плотности от cobblestone.
- Добавить отдельные оверлеи для `end_stone`, `dripstone_block`, `mud`, `packed_mud`, `clay`, `soul_sand`.
- Почистить старые опечатки в `matchBlocks`, например `orange-terracotta`, `chiseled_deepsalte`, `purple_`, `oxidised_*`.
- Сформировать отдельный список "валидные блоки 1.21.1 vs новые 1.21.4/1.21.5 блоки", чтобы не удалять нужные будущие ID случайно.

---

# Dev Log: Reliable Replacer + Web Spider Web Patch

Дата: 2026-06-30
Статус: Завершено как рабочая итерация. Конфиги обновлены и забэкаплены; Web-патч собран и установлен. Остается нюанс: уже сохраненные старые чанки могут не обновить ванильную паутину без отдельного одноразового конвертера или перегенерации.

## Цели

1. Привести генерацию блоков из модов к более ванильному и аккуратному виду через Reliable Replacer.
2. Заменить неприятные или выбивающиеся блоки из SubWild и YUNG Cave Biomes на ванильные аналоги.
3. Сделать так, чтобы красивая паутина из мода Web могла заменить ванильную паутину не только внешне, но и по поведению.
4. Убрать визуальный эффект, когда паутина меняет положение прямо перед игроком после прогрузки.
5. Сохранить рабочий конфиг в папку для configuredefaults, чтобы его можно было переиспользовать позже.

## Что сделали по Reliable Replacer

Основной конфиг Reliable Replacer обновлен здесь:
`C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\reliable_replacer\swapper.json`

Бэкап для будущего configuredefaults положен сюда:
`C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\reliable_replacer\swapper.json`

В конфиг добавлены и проверены замены:

- SubWild mossy-вариации блоков заменены на `minecraft:mossy_cobblestone`.
- `subwild:mossy_dirt_patch` заменен на обычный `subwild:dirt_patch`.
- SubWild molten-вариации заменены на ванильные аналоги, включая `subwild:molten_blackstone` -> `minecraft:magma_block`.
- SubWild руды заменены на ванильные варианты, при этом ice-руды оставлены как есть.
- `yungscavebiomes:ancient_sand` заменен на `minecraft:sand`.
- `yungscavebiomes:prickly_vines` заменен на `minecraft:cave_vines`.
- `yungscavebiomes:prickly_vines_plant` заменен на `minecraft:cave_vines_plant`.

Отдельный нюанс: `glow_berries` в Minecraft является предметом, а не блоком, поэтому для замены prickly vines были выбраны блочные аналоги glow berries - cave vines и cave vines plant.

После последних правок конфиг был проверен: всего 142 правила, входные и выходные блоки найдены в реестре, бэкап совпадает с активным конфигом.

## Что сделали по Web-паутине

Репозиторий Web был закинут и изучен здесь:
`C:\Users\godbless\Desktop\dsds\web`

Поскольку исходники на GitHub и установленная версия мода не полностью совпадали по ветке и версии Minecraft, было принято решение не переписывать сам Web напрямую, а сделать отдельный небольшой addon-патч.

Addon создан здесь:
`C:\Users\godbless\Desktop\dsds\web\orientation-fix`

Собранный jar:
`C:\Users\godbless\Desktop\dsds\web\orientation-fix\build\libs\web-orientation-fix-1.0.0.jar`

Установленный jar:
`C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\web-orientation-fix-1.0.0.jar`

Оригинальный Web-мод остался как зависимость:
`C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\mods\web-1.0.4-1.21.1.jar`

## Проблемы по Web и решения

Первая проблема: сначала была затронута не та форма паутины. У Web есть висячее состояние, когда паутина крепится к верхнему блоку, и ground-состояние, которое выглядит как большая треугольная/пирамидальная паутина на поверхности. Нужна была именно ground-форма со ступенчатой логикой постановки.

Решение: патч был переделан под `web_type=ground`. Теперь при ручной постановке блок ориентируется по грани, в которую игрок кликает: верх, низ, север, юг, запад, восток. То есть логика стала ближе к тому, как игрок ожидает постановку блока вроде ступеньки: куда навелся, туда блок и “прилип”.

Вторая проблема: сам блок мог иметь состояние `FACING`, но клиентский рендер Web не поворачивал ground-модель. Из-за этого блок технически был повернут, но визуально выглядел одинаково или странно.

Решение: добавлен клиентский mixin для рендера, который поворачивает ground-паутину по `FACING`.

Третья проблема: паутина, которую кидают пауки, тоже ложилась неестественно, особенно на потолки и стены.

Решение: projectile-логика была перехвачена так, чтобы при попадании создавался ориентированный ground-блок паутины.

Четвертая проблема: замена `minecraft:cobweb` -> `web:spider_web_block` через Reliable Replacer давала заметный эффект, когда паутина перед игроком меняла положение уже после прогрузки мира.

Решение: replacement ванильной паутины был вынесен из Reliable Replacer в addon Web-патча. Reliable Replacer теперь больше не отвечает за cobweb, а addon перехватывает постановку ванильной паутины раньше и сразу подменяет ее на `web:spider_web_block`.

Пятая проблема: обычный перехват через уровень мира не ловил часть worldgen-сценариев, потому что генерация может писать блоки напрямую в чанки.

Решение: добавлены перехваты для `Level`, `ProtoChunk` и `LevelChunk`, чтобы новая ванильная паутина при генерации и постановке заменялась на Web-паутину как можно раньше.

## Почему не текстурпак

Разбирался вариант сделать это только ресурспаком: вытащить текстуру Web-паутины и заменить ванильную cobweb. Такой путь возможен только для внешнего вида, но он не дает настоящей логики направления, placement context, FACING, приклеивания к граням и поведения как у ступенек.

Итоговый вывод: ресурспак подходит для простой визуальной замены, но для нормального поведения блока нужен мод или addon. Поэтому вариант с отдельным addon-патчем оказался правильнее.

## Итог

На текущий момент у нас получилась двухслойная схема:

1. Reliable Replacer отвечает за простые массовые замены блоков из SubWild и YUNG Cave Biomes.
2. Web Orientation Fix отвечает за поведение и нативную замену ванильной паутины на красивую паутину из Web.

Это хорошее разделение: конфигом заменяются обычные блоки без сложных состояний, а мод-патч берет на себя то, что конфиг нормально сделать не может - направление, рендер, постановку и перехват генерации.

## Что стоит помнить

- Уже сгенерированные и сохраненные ванильные cobweb-блоки могут остаться ванильными, если они уже лежат в чанках и больше не проходят через постановку/генерацию. Для этого в будущем можно сделать одноразовый конвертер чанков или команду обновления вокруг игрока.
- Для cave vines через Reliable Replacer нельзя выставить состояние с ягодами, потому что текущая простая карта заменяет только block id, а не blockstate. Если понадобится именно вид с ягодами, это лучше делать отдельной логикой в моде.
- Если Web обновится до новой версии и сам автор добавит wall/ceiling behavior, наш addon можно будет упростить или убрать.

## Мое мнение

По итогу путь получился очень правильный. Мы начали с простой идеи “заменить блоки конфигом”, но быстро уперлись в границу возможностей конфигов: они хорошо меняют id блоков, но не умеют нормально решать поведение, направление и рендер. Поэтому переход к маленькому addon-патчу был не усложнением ради усложнения, а нормальным техническим шагом.

Самое удачное решение - оставить Reliable Replacer для грубой чистки worldgen-блоков, а Web-паутину вынести в отдельный нативный слой. Так меньше визуальных артефактов, меньше странных задержек, и сама идея “ванильная паутина становится красивой Web-паутиной” выглядит намного естественнее.

Общий статус: рабочая версия собрана, конфиги сохранены, основная цель закрыта. Следующий логичный апгрейд - одноразовая команда/сканер для уже существующих чанков, но не постоянный сканер, чтобы не возвращать эффект видимого переворота блоков перед игроком.

# Dev Log: Sodium Core Shader Support и мерцающие артефакты в темноте

Дата: 2026-06-30  
Статус: частично решено / найден рабочий локальный workaround, корневая причина пока не доказана

## Цели

Главная цель этой истории была наконец понять, почему в темных пещерах появляются неприятные визуальные артефакты: мелкие белые мерцающие точки и линии на гранях блоков. Проблема ощущалась не как обычная ванильная обводка блока, а как нестабильное мерцание на стыках геометрии, особенно заметное в темных местах.

Дополнительная цель - отделить реальные причины от шума. Под подозрение попадали Sodium, Sodium Core Shader Support, ShadyFi/Shadeify, ресурс-паки, оптимизационные моды, worldgen-моды, настройки Nvidia, Model Gap Fix и старые личные заметки еще с 2022 года.

## Задачи

1. Проверить, является ли ShadyFi/Shadeify настоящей причиной артефактов.
2. Проверить, воспроизводится ли проблема в более чистом окружении с Sodium + Sodium Core Shader Support.
3. Разобрать Sodium Core Shader Support на уровне jar и mixin-конфига, не ломая оригинальный файл.
4. Сделать диагностические версии SCSS с отключением отдельных mixin-частей.
5. Протестировать эти версии в реальной сборке.
6. Подготовить аккуратное сообщение автору SCSS, LinusDev, без наезда и с нормальным описанием наблюдений.

## Проблема

Артефакты проявлялись в темных пещерах как белые/светлые мерцающие точки по краям и стыкам блоков. Они выглядели как что-то, связанное с рендером геометрии, precision, shader pipeline или конфликтом оптимизационных модов, а не как отдельная текстура или обычная обводка выбранного блока.

Сложность была в том, что проблема вела себя не как простой баг одного мода. При отключении одних модов она могла почти пропасть, при включении других возвращалась, а в старых заметках уже была похожая история за 2022 год. То есть это не выглядело как новый баг одного свежего ресурс-пака.

## Что проверили

Были исключены или временно отключались разные подозреваемые моды и настройки: More Culling, ImmediatelyFast, Lithium, C2ME / Concurrent Chunk Management Engine, Continuity, Geckolib, EMF/ETF, Polytone, разные версии Sodium, настройки Sodium, настройки Nvidia, ресурс-паки и Model Gap Fix.

Важный вывод: ShadyFi/Shadeify не выглядит корневой причиной. По наблюдениям, проблема может воспроизводиться даже без ресурс-паков, если оставить Sodium и Sodium Core Shader Support. Ресурс-паки могут усиливать или подсвечивать эффект, но не обязательно создают его с нуля.

## Что сделали с SCSS

Оригинальный jar Sodium Core Shader Support не редактировался напрямую. Были сделаны отдельные диагностические jar-копии, где менялся только `sodiumcoreshadersupport.mixins.json`, чтобы отключать отдельные mixin-компоненты.

Диагностические варианты:

- `loader-only` - оставлен минимальный loader-слой.
- `no-chunkshaderoptions` - отключен `MixinChunkShaderOptions`.
- `no-glprogram` - отключен только `MixinGLProgram`.
- `no-render-mixins` - отключены основные render-related mixins.

Тестировать нужно было так: выключить оригинальный SCSS и запускать только один диагностический jar за раз. Несколько SCSS-jar одновременно держать нельзя, иначе результат теста будет грязным.

## Результаты тестов

`loader-only` и `no-chunkshaderoptions` не решили проблему: артефакты все еще были заметны.

Версия `no-glprogram`, где был отключен только `MixinGLProgram`, дала лучший результат. Мерцание не исчезло математически на 100%, но визуально стало намного реже, слабее и труднее воспроизводимым. ShadyFi при этом продолжил работать, то есть отключение `MixinGLProgram` не убило главный сценарий использования SCSS в текущей сборке.

Отдельный нюанс: при включении части других оптимизационных/рендер-модов артефакты могли возвращаться даже с `no-glprogram`. Но если эти моды выключить и вернуть дефолтный SCSS, артефакты тоже возвращались. Поэтому самый честный вывод: `MixinGLProgram` не обязательно является корнем проблемы, но в этой сборке он явно похож на усилитель/триггер.

## Общение с автором

Автор SCSS, LinusDev, ответил очень быстро и спокойно. Он подтвердил, что тоже видел такие артефакты на других версиях. Его позиция: если без `MixinGLProgram` проблема почти пропадает, то этот mixin может усиливать эффект, но вряд ли является корневой причиной.

Также LinusDev сказал, что обновление старых веток маловероятно. На уточнение про SCSS для Minecraft 1.21.1 с поддержкой новых Sodium 0.8.x смысл ответа был такой: ждать этого, скорее всего, не стоит.

## Решение на сейчас

Практический workaround: использовать диагностический SCSS jar без `MixinGLProgram`, если в текущей сборке он реально дает меньше артефактов и не ломает нужные resource-pack/core-shader сценарии.

Это не upstream-фикс и не доказательство корневой причины. Это локальная рабочая мера для конкретного окружения:

- Minecraft 1.21.1;
- NeoForge;
- Sodium 0.6.13;
- Sodium Core Shader Support 1.3.4;
- сборка с ShadyFi/ресурс-паками и большим количеством оптимизационных модов.

## Что стоит помнить

- Если артефакты вернутся после долгой игры, это не будет противоречить текущему выводу. Мы и так считаем `no-glprogram` не финальным лечением, а снижением симптомов.
- При будущих обновлениях Sodium/SCSS нужно первым делом проверять `MixinGLProgram` или аналогичную логику работы с shader program/uniform.
- Если проблема снова всплывет, не стоит сразу обвинять ShadyFi. Сначала проверить минимальную связку Sodium + SCSS.
- Оптимизационные моды могут менять выраженность проблемы, поэтому тестировать надо группами и потом сужать до конкретного мода.
- Старые версии SCSS, скорее всего, не будут официально поддержаны под новый Sodium, поэтому локальные патчи и аккуратные workaround-и остаются нормальной реальностью для этой сборки.

## Итог

Тема не закрыта на уровне "мы нашли настоящий корень бага", но закрыта на уровне практической пользы. Найден reproducible-наблюдаемый рычаг: отключение `MixinGLProgram` резко снижает видимость артефактов в текущей сборке. Автор мода подтвердил, что артефакты видел и сам, но точную причину не знает.

Самый важный результат - теперь это не бесформенная мистическая проблема "где-то в темноте что-то мерцает", а нормальная техническая заметка: есть симптом, есть окружение, есть набор исключений, есть тестовые jar, есть общение с автором, есть рабочий workaround.

## Мое мнение

По ощущениям, это классический случай майнкрафтовского рендер-стека, где один мод не обязательно "виноват", но несколько слоев вместе выносят наружу старую проблему precision/geometry/shader-state. SCSS здесь, вероятно, не создает артефакт из ничего, но через `MixinGLProgram` может менять поведение так, что уже существующая слабость становится видимой.

Я считаю, что мы прошли эту историю правильно: не начали бездумно выкидывать половину сборки, а сузили проблему до конкретного mixin-слоя, сделали обратимый локальный патч и донесли наблюдение автору без давления. Для настолько мутной визуальной проблемы это хороший результат.

Общий статус: использовать `no-glprogram` как текущий рабочий вариант, продолжать играть и наблюдать. Если артефакты начнут возвращаться, следующим шагом будет отдельное A/B-тестирование оптимизационных модов вокруг этой версии SCSS.

---

# Dev Log: Nyctophobia / Porting Workshop / Creeper Mods / Dynamic Waters

Дата: 2026-06-30  
Статус: основная волна работ успешно завершена; workshop подготовлен; два небольших creeper-мода доведены до рабочего состояния; Dynamic Waters разобран и оценен как сложный потенциальный порт.

## Общая цель

Главная цель этой истории была не просто “перенести один мод”, а выстроить нормальный рабочий процесс для портирования Minecraft-модов на NeoForge 1.21.1. Начали с Nyctophobia, потом оформили отдельную мастерскую для будущих портов, после этого прошли через Stalker Creepers, Scary Creepers и предварительный reverse-анализ Dynamic Waters.

По сути, мы собирали личный пайплайн: куда складывать исходники, куда складывать jar, где хранить заметки, как быстро принимать решение между native NeoForge-портом, Fabric/Sinytra-обходом, урезанным переносом или отказом от части механик.

## Nyctophobia

Цель по Nyctophobia была практичной: не тащить весь старый мод со всеми визуальными эффектами, а перенести главное, ради чего он нужен в сборке, то есть worldgen и биомы. В итоге был выбран native NeoForge 1.21.1 порт, без Fabric Connector и без лишней прослойки.

Что сделали:

- подготовили порт под NeoForge 1.21.1 с сохранением `mod_id=nyctophobia`;
- перенесли 5 биомов: `haunted_forest`, `eroded_haunted_forest`, `haunted_lakes`, `ancient_dead_coral_reef`, `deep_dark_forest`;
- перенесли нужные worldgen-данные, configured/placed features, структуры, tags и ресурсы;
- добавили простую конфигурацию генерации биомов;
- проверили сборку и получили рабочий jar;
- позже скорректировали направление: убрать/снизить идею замены ванильных биомов, сделать биомы больше и удалить мертвый коралловый риф как лишний для текущей сборки.

Главная проблема была в том, что старый мод не идеально ложился на идею “дополнение к ванилке”. Он был ближе к мрачной тематической переделке мира, а сборке нужен был более мягкий вариант: красивые дополнительные биомы без ощущения, что они перетягивают на себя весь Overworld.

Итог: Nyctophobia стала первым успешным большим портом в этой ветке. Пользователь проверил биомы в игре и подтвердил, что мод работает хорошо.

## Porting Workshop

После Nyctophobia стало понятно, что это не разовая история. Поэтому была подготовлена отдельная рабочая директория:

```text
C:\Users\godbless\Desktop\dsds\Nyctophobia\PORTING_WORKSHOP
```

Внутри появились зоны для:

- входящих репозиториев и jar;
- рабочих портов;
- готовых jar;
- анализа и декомпиляции;
- заметок по каждому моду;
- шаблонов для будущих портов.

Смысл workshop в том, чтобы каждый следующий мод не начинался с хаоса. Теперь для каждого кандидата можно быстро записать: что это за мод, какая версия, какой loader, какие риски, какой путь порта выбран, где финальный jar и что проверять в игре.

## Stalker Creepers

Цель была не портировать мод с нуля, потому что NeoForge 1.21.1 версия уже существовала, а аккуратно поправить поведение. Главная проблема: механику страха можно было обойти третьим лицом. Игрок мог переключиться на F5, увидеть крипера за спиной и тем самым сломать задумку мода.

Что сделали:

- взяли NeoForge 1.21.1 версию из репозитория AtomicStryker;
- добавили небольшой клиент-серверный слой, чтобы сервер понимал, когда игрок находится в третьем лице;
- изменили поведение крипера так, чтобы third-person exploit не давал бесплатного преимущества;
- собрали рабочий jar:

```text
C:\Users\godbless\Desktop\dsds\Nyctophobia\PORTING_WORKSHOP\dist\stalkercreepers-1.21.1.1NF-patched.jar
```

Проблема была тонкая: нельзя было просто сделать “если третье лицо, крипер всегда моментально взрывается”, потому что это легко превращается в нечестное и раздражающее поведение. Решение получилось аккуратнее: third-person состояние влияет на stalker-режим, но не ломает мод грубой логикой.

Итог: мод был протестирован пользователем и подтвержден как рабочий.

## Scary Creepers

Цель Scary Creepers была сначала простой: перенести Fabric-мод на NeoForge 1.21.1. Но после первого рабочего порта выяснилось, что поведение не соответствует ожидаемому. Мобы почти не реагировали на крипера или реагировали настолько редко, что это выглядело как обычное случайное движение.

Изначальная идея пользователя была очень понятная: поведение должно быть похоже на то, как криперы боятся кошек/оцелотов. Только наоборот: живые и разумные/осторожные существа должны бояться крипера, а нежить и пауки нет.

Что сделали:

- портировали мод на NeoForge 1.21.1;
- убрали Fabric-зависимости и mixin-подход;
- заменили механику на NeoForge event-based регистрацию goals;
- добавили конфиг;
- после теста пользователя переработали логику с “убегать от primed creeper” на “убегать от любого живого nearby creeper”;
- исключили самих криперов, нежить и пауков;
- оставили возможность конфигом управлять дистанцией и скоростью;
- собрали рабочий jar:

```text
C:\Users\godbless\Desktop\dsds\Nyctophobia\PORTING_WORKSHOP\dist\scary-creepers-1.21.1-1.0.0-neoforge.jar
```

Главная проблема была не в компиляции, а в геймдизайне. Мод мог “работать технически”, но не давать нужного ощущения в игре. После правки он стал ближе к ожидаемой vanilla-like реакции: крипер рядом, живность уходит от него, а нежить и пауки остаются тупыми/бесстрашными.

Итог: порт собран и доведен до поведения, которое лучше соответствует задумке.

## Dynamic Waters

Dynamic Waters был не портирован, а разобран и оценен как кандидат. Пользователь положил Forge 1.20.1 jar:

```text
C:\Users\godbless\Desktop\dsds\Nyctophobia\PORTING_WORKSHOP\dist\dynamicwaters-11.0.0.jar
```

Что сделали:

- распаковали jar;
- прочитали metadata;
- декомпилировали классы;
- нашли mixin-конфиг и основные точки вмешательства;
- сохранили анализ:

```text
C:\Users\godbless\Desktop\dsds\Nyctophobia\PORTING_WORKSHOP\notes\dynamicwaters-intake.md
```

Оценка возможности переноса на NeoForge 1.21.1: примерно 60%.

Почему так: мод уже Forge 1.20.1, поэтому часть работы механическая. Но сам мод очень глубоко вмешивается в генерацию мира и физику воды. Там есть mixins в `NoiseChunkGenerator`, `FlowingFluid`, `NoiseGeneratorSettings`, `Structure`, carvers, trees, entities, particles. Это не маленький gameplay-патч, а мод уровня “перепрошить часть worldgen pipeline”.

Решение по стратегии: если когда-нибудь браться за порт, начинать не с полного faithful-переноса, а с vanilla-world-only версии. Сначала boot, registries, config, packets, resources, затем core hydrology, затем fluid/flow, и только потом самые рискованные mixins генерации чанков.

Итог: Dynamic Waters признан переносимым, но сложным. Это задача не на быстрый вечер, а на отдельный большой этап.

## Проблемы и решения

Главная техническая проблема всей ветки: разные моды требуют разных стратегий. Где-то лучше native NeoForge, где-то достаточно патча существующей версии, где-то проще переписать механику с нуля, а где-то нужно остановиться на анализе и не обещать быстрый результат.

Основные решения:

- для Nyctophobia выбран native NeoForge-порт, потому что нужен был чистый worldgen без прослойки;
- для Stalker Creepers выбран точечный патч уже существующей NeoForge-версии;
- для Scary Creepers выбран минимальный rewrite под NeoForge events/goals;
- для Dynamic Waters выбран reverse-анализ и осторожная оценка, без преждевременного обещания полного порта;
- для будущих работ создан Porting Workshop, чтобы каждый новый мод проходил через понятный intake-процесс.

## Итог

За эту историю получилось пройти путь от одного конкретного порта до почти полноценной маленькой инфраструктуры для портирования модов. Nyctophobia стала рабочей частью сборки. Stalker Creepers получил нужный анти-exploit патч. Scary Creepers был не просто перенесен, а приведен к более правильному поведению. Dynamic Waters разобран и оценен честно, без завышенных обещаний.

Самый важный результат: теперь у нас есть не только готовые jar, но и методика. Мы уже понимаем, когда стоит переносить нативно, когда можно патчить, когда переписать проще, чем тащить старую архитектуру, и когда лучше сначала сделать reverse-intake.

## Мое мнение

Мне нравится, как эта ветка сложилась. Сначала она выглядела как “давай перенесем один мод”, а в итоге превратилась в нормальную рабочую систему для сборки на NeoForge 1.21.1. Это хороший знак: вместо хаотичного ковыряния jar за jar мы начали выстраивать память проекта.

Nyctophobia особенно показательная: мы не стали слепо тащить все старые механики, а оставили то, что реально нужно сборке. Stalker Creepers и Scary Creepers показали другую важную вещь: иногда “мод работает” еще не значит “мод работает так, как надо в игре”. Там пришлось думать не только как программист, но и как человек, который чувствует поведение мобов внутри Minecraft.

Dynamic Waters я бы пока держал в папке “интересно, но опасно”. Он технически вкусный, но очень глубокий. Если за него браться, лучше делать это отдельной большой сессией и без иллюзии, что это будет такой же быстрый успех, как Scary Creepers.

Общий статус: ветка успешная. Готовые результаты уже можно использовать, workshop готов для следующих модов, а по сложным кандидатам теперь есть честная система оценки перед стартом.

# Dev Log: Smooth Camera Movement

Дата: 2026-06-30  
Статус: рабочий локальный патч собран, основной баг с дублями keybind'ов и сбросом настроек закрыт; UX-фикс рывка камеры после GUI вынесен в `patched-v3` и требует финального игрового подтверждения на сборке.

## Контекст

В работу попал небольшой NeoForge 1.21.1 `.jar`:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\smoothcameramovement-neoforge-1.21.1-1.0.2.jar
```

Мод `Smooth Camera Movement` должен делать движение камеры более плавным, но в сборке вел себя опасно: даже после отключения в лаунчере он мог оставить след в `options.txt`, после чего сборка циклично падала на раннем этапе запуска NeoForge. Второй большой UX-баг: настройки мода не переживали нормальный цикл использования и сбрасывались, из-за чего приходилось настраивать все заново.

Позже отдельно всплыл еще один неприятный эффект: после выхода из инвентаря, верстака, сундука или другого GUI камера могла резко дернуться вверх или вниз, как будто произошел срыв мыши.

## Цели

Главная цель была не просто "починить jar", а понять причинно-следственную связь:

- почему выключенный мод все равно может ломать запуск через `options.txt`;
- почему в `options.txt` появляются дубли вида `key_key.smoothcameramovement.settings`;
- почему NeoForge падает на `fml_earlydisplay`;
- почему настройки мода не сохраняются;
- можно ли сделать локальный патч без исходников, GitHub, Discord и поддержки автора;
- можно ли уменьшить UX-боль от рывка камеры после закрытия GUI.

## Что было сделано

Сначала `.jar` был распакован и изучен через `jar tf`, `javap` и поиск по строкам в class-файлах. Структура оказалась компактной:

- `hub/smoothcameramovement/SmoothCameraConfig.class`;
- `hub/smoothcameramovement/Smoothcameramovement.class`;
- `hub/smoothcameramovement/client/KeyBindings.class`;
- `hub/smoothcameramovement/client/ClientEvents.class`;
- `hub/smoothcameramovement/client/gui/SmoothCameraSettingsScreen.class`;
- `hub/smoothcameramovement/mixin/CameraMixin.class`;
- `hub/smoothcameramovement/neoforge/SmoothcameramovementNeoForge.class`;
- `hub/smoothcameramovement/neoforge/client/SmoothcameramovementNeoForgeClient.class`.

Были отдельно просмотрены:

- регистрация keybind'ов;
- NeoForge entrypoint;
- клиентский init;
- экран настроек;
- config-класс;
- mixin, который вмешивается в `MouseHandler.turnPlayer`.

## Найденные проблемы

### 1. Keybind'ы регистрировались несколько раз

Первопричина краша оказалась не в `DisplayWindow.initialize` как таковом. NeoForge действительно падал на ранней стадии, когда пытался собрать записи options/keybind'ов в map без merge-функции, но дубли появлялись из-за самого мода.

В NeoForge-версии регистрация проходила сразу несколькими путями:

- общий `Smoothcameramovement.init()`;
- NeoForge client init;
- прямой вызов `KeyBindings.register()` из конструктора `SmoothcameramovementNeoForge`.

В итоге одни и те же key mapping'и могли регистрироваться повторно:

- `key.smoothcameramovement.settings`;
- `key.smoothcameramovement.toggle`.

В `options.txt` это превращалось в строки:

```text
key_key.smoothcameramovement.settings:...
key_key.smoothcameramovement.toggle:...
```

Если такие строки дублировались, запуск мог ломаться циклично. Даже если сам `.jar` потом отключить, след в `options.txt` оставался и мог продолжать мешать.

### 2. Настоящего persistent-конфига не было

`SmoothCameraConfig` не работал как нормальный конфиг. В нем были только статические поля:

- `enabled`;
- `smoothingFactor`;
- `disableInThirdPerson`;
- `baseSensitivity`.

Значения жили в памяти процесса и возвращались к дефолтам при новом запуске. Дополнительно NeoForge-client init принудительно делал `setEnabled(true)`, то есть мод мог снова включаться независимо от пользовательского состояния.

### 3. Рывок камеры после GUI

`CameraMixin` сам считал движение камеры через разницу координат мыши:

- текущий `mouseHandler.xpos()`;
- текущий `mouseHandler.ypos()`;
- предыдущие `lastMouseX` / `lastMouseY`;
- затем дельта умножалась на `baseSensitivity` и применялась к target yaw/pitch.

Проблема в том, что при открытии GUI Minecraft отпускает/перемещает курсор, а после закрытия снова захватывает мышь. Мод мог принять этот технический скачок позиции курсора за реальное движение мыши. Поэтому после инвентаря, сундука или верстака камера резко дергалась вверх или вниз.

## Решения

### Патч регистрации keybind'ов

В `SmoothcameramovementNeoForge.class` убраны лишние init-вызовы. Рабочая идея: оставить один нормальный путь и не регистрировать бинды повторно.

Это закрывает главный источник дублей в `options.txt`.

Важное правило для сборки: в папке `mods` должен быть только один Smooth Camera Movement jar. Нельзя держать одновременно оригинал и patched-версию, потому что у них один и тот же `modId = smoothcameramovement`.

### Патч сохранения настроек

`SmoothCameraConfig.class` был заменен на версию с реальным сохранением в файл:

```text
config/smoothcameramovement.properties
```

Сохраняются:

```properties
enabled=true
smoothingFactor=0.08
disableInThirdPerson=false
baseSensitivity=0.2
```

Все setter'ы теперь сразу вызывают `save()`, а при загрузке класса вызывается `load()`. Значения дополнительно clamp'ятся в допустимые диапазоны:

- `smoothingFactor`: `0.01` - `0.15`;
- `baseSensitivity`: `0.1` - `1.0`.

Это решило проблему "настроил мод, потом все опять сбросилось".

### Очиститель уже поврежденного `options.txt`

Так как уже испорченный `options.txt` может ломать запуск до загрузки самого мода, был добавлен отдельный PowerShell-скрипт:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\cleanup_smooth_camera_options.ps1
```

Он удаляет повторные строки:

- `key_key.smoothcameramovement.settings`;
- `key_key.smoothcameramovement.toggle`;

и оставляет первую найденную запись. Остальные настройки Minecraft не трогает.

Пример запуска:

```powershell
powershell -ExecutionPolicy Bypass -File "C:\Users\godbless\Desktop\dsds\smoothcameramovement\cleanup_smooth_camera_options.ps1" -OptionsPath "ПУТЬ_К_ИНСТАНСУ\options.txt"
```

### UX-патч рывка камеры

Сначала была сделана версия `patched-v2`, где была попытка поймать факт открытого GUI через замену `ClientEvents.class`. Идея была правильная по смыслу: отмечать, что GUI был открыт, и первый кадр после закрытия не считать реальным движением мыши.

Но реализация через пересборку `ClientEvents` оказалась неудачной. На реальной сборке игра упала с:

```text
AbstractMethodError: ClientEvents$$Lambda ... tick(java.lang.Object)
```

Причина: несовпадение бинарной формы Architectury tick-listener'а при пересборке класса через локальные заглушки.

После этого `ClientEvents.class` был возвращен к оригинальному состоянию, а фикс перенесен только в `CameraMixin.class`. В `patched-v3` добавлен более осторожный фильтр: если mouse delta выглядит неестественно большой, мод не применяет ее к камере, а синхронизирует внутренние target yaw/pitch с текущим положением игрока.

Порог:

```text
120.0
```

То есть обычное движение мыши продолжает работать, а резкий технический скачок после GUI отбрасывается.

## Артефакты

Исходный jar:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\smoothcameramovement-neoforge-1.21.1-1.0.2.jar
```

Первый рабочий патч:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\smoothcameramovement-neoforge-1.21.1-1.0.2-patched.jar
```

Неудачный промежуточный патч:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\smoothcameramovement-neoforge-1.21.1-1.0.2-patched-v2.jar
```

Актуальный патч:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\smoothcameramovement-neoforge-1.21.1-1.0.2-patched-v3.jar
```

Скрипт очистки:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\cleanup_smooth_camera_options.ps1
```

Рабочие исходники локального патча:

```text
C:\Users\godbless\Desktop\dsds\smoothcameramovement\patch_src
C:\Users\godbless\Desktop\dsds\smoothcameramovement\patch_stubs
```

## Проверки

Для jar-патчей проверялись:

- список файлов внутри jar;
- отличие patched-версий от оригинала;
- байткод через `javap`;
- наличие нужных методов `load()`, `save()`, `markGuiOpen()` / затем отказ от `ClientEvents`-варианта;
- отсутствие случайно упакованных stub-классов;
- сохранение Java 21 bytecode level.

Для `patched-v3` отличие от оригинала сведено к трем классам:

```text
hub\smoothcameramovement\SmoothCameraConfig.class
hub\smoothcameramovement\neoforge\SmoothcameramovementNeoForge.class
hub\smoothcameramovement\mixin\CameraMixin.class
```

`ClientEvents.class` в `patched-v3` оставлен оригинальным.

## Итог

Главная проблема была решена: мод больше не должен сам плодить повторную регистрацию keybind'ов, а настройки теперь сохраняются в нормальный config-файл.

Дополнительно появился инструмент для ручной санитарной чистки уже сломанного `options.txt`, что важно, потому что старый след мода может ломать сборку до того, как новый jar вообще успеет загрузиться.

По рывку камеры после GUI сделан осторожный локальный фикс в `patched-v3`. Его логика выглядит правильной: не применять явно неестественный скачок мыши к yaw/pitch. Но этот пункт стоит считать требующим финального игрового теста, потому что такие ощущения лучше проверяются руками в инвентаре, сундуке, верстаке и других GUI.

## Статус

```text
Основной баг keybind/options.txt: закрыт локальным патчем.
Сброс конфига: закрыт локальным патчем.
Очистка старого options.txt: есть отдельный скрипт.
GUI-рывок камеры: исправление собрано в patched-v3, нужен финальный игровой тест.
patched-v2: признан неудачным, не использовать.
Актуальный jar: smoothcameramovement-neoforge-1.21.1-1.0.2-patched-v3.jar.
```

## Мое мнение

Эта история хорошо показала, почему маленькие моды иногда опаснее больших. Снаружи `Smooth Camera Movement` выглядит как простой клиентский UX-мод на пару настроек и два keybind'а. Внутри же у него оказалось сразу несколько болезненных мест: повторная регистрация, отсутствие реального сохранения, вмешательство в низкоуровневую обработку мыши и следы в `options.txt`, которые могут пережить отключение самого `.jar`.

Мне нравится, что мы не пошли путем "просто почистить options.txt и забыть". Скрипт очистки нужен, но он только лечит последствия. Настоящий фикс был в том, чтобы убрать причину: повторный init и отсутствие persistent-конфига.

Отдельно полезным был провал `patched-v2`. Он неприятный, но ценный: стало ясно, что при патче без полного compile classpath нельзя легкомысленно пересобирать классы с functional interface / lambda из Architectury. Даже если исходный Java-код выглядит эквивалентно, бинарная форма может отличаться, и игра упадет уже в рантайме. Поэтому `patched-v3` получился правильнее по инженерной философии: меньше трогаем, меньше рискуем.

Общий вывод: задача была удачной. Мы прошли от размытой жалобы "мод иногда ломает сборку и сбрасывает конфиг" до конкретной причинной цепочки, локального patched jar, rollback-понимания и заметок для будущего себя. Это хороший формат работы с закрытыми модами без исходников: сначала доказать, где причина, потом менять минимально, потом фиксировать не только результат, но и неудачные ветки.

---

# Dev Log: Polytone, Visual Effects Plus и shader/RP-эксперименты

Дата: 2026-06-30  
Статус: частично завершено

```text
Готово: разбор Visual Effects Plus, модульные VFX resource packs, чистка дублей в конфигах модов,
Fabulous-safe правки для VFX-частиц, White Outline Blocks Only, фиксы split-pack зависимостей,
исследование Yellow Filter / post shaders / ReShaded.

Не закрыто как отдельный Polytone RP: стабильный биомный fullscreen tint для текущей сборки.
Текущий лучший путь: интегрировать tint прямо в ReShaded/SCSS-пайплайн или делать маленький клиентский мод.
```

## Цели

Главная цель этой ветки была собрать управляемую систему ресурспаков вокруг Polytone: разобрать Visual Effects Plus, понять какие функции он добавляет, отделить нужные эффекты в маленькие независимые resource packs и убрать дубли с модами, которые уже делают похожие вещи.

Вторая цель появилась по ходу работы: понять, как живут вместе Polytone, Fabulous graphics preset, White Outline Shader, Sodium Core Shader Support, FabricSkyBoxes/FSB-ресурсы, Atmospherica, ReShaded и пост-эффекты. То есть не просто сделать один красивый эффект, а понять, где у сборки реальные границы совместимости.

## Что было сделано

Сначала была оформлена рабочая инструкция для этой папки: `AGENTS.md` для `C:\Users\godbless\Desktop\dsds\polytone`. В ней зафиксированы карта папок, рабочий порядок для `целевой мод`, правила проверки zip-архивов, приоритет локальной документации Polytone, нюансы `post_shaders` / `post_chains`, особенности версий 1.21.1 / 1.21.10 / 1.21.11 и чеклист перед отдачей готовых resource packs.

После этого был разобран Visual Effects Plus. Разбор шел не только по видимым настройкам RespaCops, а вдоль структуры пака: JSON, PNG, particle descriptions, блоковые эффекты, biome conditions, модели, colormap-зависимости, звуки, render types и связи между файлами. Были отдельно отмечены мелкие эффекты вроде пыли из-под ног при движении игрока, декоративных частиц вокруг растений, птиц, светлячков, crop/bone meal реакций, cave/swamp dust, воды, лавы, светящихся блоков, Nether/End-эффектов и переопределений ванильных частиц.

Также были просмотрены конфиги модов `Subtle Effects`, `Particle Interactions` и `Effectual`. Из них были убраны или приглушены функции, которые уже закрывались Visual Effects Plus, чтобы не плодить одинаковые эффекты поверх друг друга. Отдельно был отключен glow/outline для выпавших предметов от Subtle Effects, потому что пользователь прямо попросил убрать подсветку item drops. Для Subtle Effects была проведена небольшая оптимизация в рамках доступных конфигов.

## Модульные VFX resource packs

Visual Effects Plus был разрезан на отдельные маленькие resource packs, чтобы фичами можно было управлять независимо, как переключателями. Были сделаны отдельные паки:

- `VFX+ Patch - Running Dust.zip` - пыль от движения игрока.
- `VFX+ Patch - Flowers Petals Butterflies Pollen.zip` - цветы, лепестки, бабочки, пыльца.
- `VFX+ Patch - Birds.zip` - птицы.
- `VFX+ Patch - Fireflies.zip` - светлячки.
- `VFX+ Patch - Crop Bone Meal.zip` - эффекты при взаимодействии с crop и bone meal.
- `VFX+ Patch - Torches Lamps Glow.zip` - glow вокруг факелов, ламп и похожих источников света.
- `VFX+ Patch - Leaves.zip` - эффекты листвы.
- `VFX+ Patch - Cave Swamp Dust.zip` - cavedust, dark-cave dust, swamp dust.
- `VFX+ Patch - Water.zip` - водные эффекты.
- `VFX+ Patch - Lava.zip` - эффекты лавы.
- `VFX+ Patch - Glowing Blocks.zip` - светящиеся блоки.
- `VFX+ Patch - Nether.zip` - Nether-набор.
- `VFX+ Patch - End.zip` - End-набор.
- `VFX+ Patch - Vanilla Particle Overrides.zip` - переопределения ванильных частиц.

Паки, которые меняют туман или выглядят слишком экспериментально/непредсказуемо, были намеренно не включены в эту группу. Готовые архивы складывались в папку результата внутри `C:\Users\godbless\Desktop\dsds\polytone\сюда кладем что в итоге получилось\vfx-plus-split-packs` и при необходимости копировались в активный инстанс.

## Fabulous-safe проход

Отдельная проблема возникла с пресетом графики Fabulous. Светлячки из VFX работали в Fancy, но пропадали в Fabulous. По итогам проверки стало ясно, что часть Polytone particle/render-type поведения в Fabulous чувствительна к `additive_translucent`, glow/lit-настройкам и некоторым версиям ресурсов.

Для светлячков был сделан Fabulous-safe вариант: проблемный `additive_translucent` заменен на более совместимый `translucent`, немного усилены видимость/alpha/размер, убран неподходящий звук из другой версии Minecraft. После этого светлячки заработали.

Та же логика была прогнана по другим VFX-пакам: у running dust проблемный слой был переведен в безопасный режим, у pollen исправлен render type, birds не потребовали правок. На основе этого была написана шпаргалка `VFX_PLUS_FABULOUS_CHECKLIST.md`: перед вычленением фичи из Visual Effects Plus нужно проверять render type, glow/lit/light_level, звуки, условия спавна, biome bindings, зависимости colormap/model/texture и поведение в Fancy/Fabulous.

## White Outline Shader

Отдельной линией шел White Outline Shader. Сначала была попытка сделать Fancy Polytone Patch, чтобы обводка работала не только в Fabulous. Этот путь оказался плохим: внешний вид стал сильно хуже, а затем появлялись проблемы вплоть до черного экрана. Важный вывод: механически перенести Fabulous-зависимый outline в Fancy через Polytone/post-shader слой не получилось так, чтобы это выглядело как оригинал.

Затем стратегия была изменена. Вместо попытки заставить original outline работать везде, был сделан `White Outline Shader - Blocks Only.zip`. Его задача - не обводить частицы, glow-слои, светлячков и прозрачные ambient-эффекты, а оставлять обводку только вокруг блоковой геометрии и похожих твердых объектов. Для этого outline был переведен на использование depth-слоя основного мира, а не слоя частиц. Оригинальный `white outline shader.zip` при этом не считался замененным навсегда; рабочим вариантом для текущей сборки стал именно Blocks Only.

## Исправления split-pack багов

По логам и скриншотам были найдены ошибки в некоторых вырезанных VFX-паках. В `Leaves` не хватало colormap-зависимостей, из-за чего Polytone ругался на отсутствующие `davidparticles:colormap_grass` и связанные ресурсы. В пак были добавлены нужные colormap JSON/PNG для grass/foliage.

В `Water` была похожая проблема с rain colormap. Она тоже была закрыта добавлением локальных зависимостей.

Позже был найден баг с `Magma Block` в `Glowing Blocks`: появлялся красно-черный missing-texture/parallax-like слой. Причина была в том, что модель ссылалась на texture id вроде `davidparticles:block/glow_test_1`, но в split-pack не попадал соответствующий `textures/block/glow_test_1.png`, а `particle`-текстура ссылалась на отсутствующий `glow_test`. Builder был поправлен так, чтобы вытаскивать такие model texture dependencies, а `particle`-референс был приведен к существующей текстуре. После этого были пересобраны новые VFX-паки.

Финальные проверки для split-паков: JSON парсится, zip-архивы имеют правильный верхний уровень, локальные colormap/model/texture ссылки присутствуют, `additive_translucent` в вырезанных VFX-паках больше не остается как проблемный Fabulous-слой.

## Pack metadata

По логам также обнаружились сторонние resource packs без корректного `pack_format` в `pack.mcmeta`. Были пропатчены копии в `resourcepacks`:

- `FreshAnimations_v1.10.5.zip`.
- `Whimscape_26.1-26.2_r1.zip`.
- `Whimscape_x_FreshAnimations_26.1_r1.zip`.

Для них был добавлен `pack_format: 34`, а резервные копии были сложены в `C:\Users\godbless\Desktop\dsds\polytone\сюда кладем что в итоге получилось\pack-format-backups-2026-06-27`. После этого zip-паки были проверены на наличие `pack_format`.

## Yellow Filter и fullscreen tint

Потом появился новый исследовательский вопрос: можно ли сделать глобальный цветовой фильтр по биомам, например теплый желтый/оранжевый в desert/badlands/savanna, белесый холодный overlay в зимних биомах и темно-сине-фиолетовый оттенок в Deep Dark.

В качестве референса был разобран resource pack `C:\Users\godbless\Desktop\dsds\yellow_filter`. Он оказался не магическим светом, а post-effect решением: в новом формате Minecraft он меняет `assets/minecraft/post_effect/transparency.json` и передает `ColorModulate` для финального blit. То есть это не окраска настоящего света/солнца, а экранный color multiplier на последнем проходе.

Были сравнены варианты реализации:

- Polytone lightmaps: хорошо для настоящей окраски света, но в 1.21.1 это не дает удобного стабильного per-biome fullscreen tint.
- Polytone post shader: теоретически может умножать цвет экрана и включаться по условиям/expressions, но конфликтует с другими post/shader ресурсами.
- Sodium Core Shader Support: полезен для Sodium shader overrides, но сам по себе не является удобной biome-aware системой включения фильтра.
- Маленький client-side mod: самый надежный путь для плавного биомного overlay, потому что он может читать текущий biome/temperature/downfall и рисовать экранный слой после основного рендера.
- Интеграция в ReShaded: потенциально лучший путь для текущей сборки, если хочется именно resource/shader-side решение, потому что ReShaded уже владеет частью Sodium shader pipeline.

Также был учтен GitHub issue по Polytone #354: в новых ветках Polytone часть post-chain/PolyGlobals поддержки была добэкпортирована или доработана. Но текущий инстанс пользователя на момент проверки использовал `polytone-neoforge-1.21-3.8.1.jar`, а не самый свежий код ветки, поэтому рассчитывать на новые возможности без обновления нельзя.

## Purple Desert Tint Test

Для проверки была сделана тестовая сборка `Purple Desert Tint Test.zip`: ярко выраженный фиолетовый tint, который должен был включаться в сухих/жарких биомах и плавно переходить через expression uniform. Пак был сложен в `C:\Users\godbless\Desktop\dsds\polytone\сюда кладем что в итоге получилось\polytone-post-shader-tests` и скопирован в активный инстанс `Optimized fps(1)`.

Тест подтвердил, что Polytone post shader может визуально наложить fullscreen tint. Но он же показал, что для текущей сборки этот путь слишком конфликтный:

- Sodium Core Shader Support выдал предупреждение о несовместимости shader-overwrite resource pack.
- С Atmospherica исчезал/ломался туман, появлялись черные дыры.
- Tint включался практически глобально, а не строго только в desert.
- В Fabulous эффект не работал корректно.
- С ReShaded был конфликт, потому что несколько паков одновременно претендуют на shader/post-processing слой.
- White Outline Blocks Only тоже использует `post/transparency.json`, что делает стек post-effects еще более тесным.

## Текущий вердикт

Идея biome-based fullscreen tint технически возможна, но не как отдельный независимый Polytone RP в этой конкретной сборке. Слишком много систем одновременно используют или переопределяют shader/post-processing слои: Polytone, SCSS, ReShaded, White Outline, Atmospherica, Fabulous pipeline, FabricSkyBoxes/FSB-ресурсы.

Практический вердикт такой:

```text
Через отдельный Polytone resource pack: не рекомендовано.
Через fog/sky/biome ambience: безопасно, но это не полноценный экранный фильтр.
Через ReShaded integration: перспективно, если агент ReShaded сможет встроить tint в уже существующий shader pipeline.
Через отдельный client mod: самый надежный и контролируемый вариант.
```

Для агента, который делал ReShaded, был подготовлен технический комментарий: что именно пробовали, какие файлы/слои конфликтовали, какая сборка используется, почему отдельный Polytone post-effect ломает окружение, и вопрос - можно ли встроить теплый/холодный/Deep Dark tint прямо в ReShaded pipeline.

## Итог

По Visual Effects Plus результат хороший: ресурс пак стал понятным, разрезанным на управляемые части, а отдельные эффекты можно включать и выключать как модули. Самое важное - мы не просто скопировали красивые части, а начали приводить их к реальному стеку сборки: Fabulous-safe render types, colormap/model dependencies, zip-структура, совместимость с White Outline и логами Polytone.

По White Outline результат рабочий, но с ограничением: мы не победили идею полноценного Fancy-аналога оригинального Fabulous outline, зато нашли полезный вариант Blocks Only, который решает конкретную боль - не обводить частицы, светлячков и ambient-слои.

По biome fullscreen tint результат исследовательский, но ценный: тестовый Polytone RP доказал принцип, а затем честно показал, что в живой сборке это плохая точка интеграции. Это не провал, а нормальный инженерный ответ: эффект возможен, но не там, где мы сначала попробовали его сделать.

## Мое мнение

Мне нравится, что эта работа постепенно превратилась из хаотичного набора красивых эффектов в маленькую систему управления атмосферой сборки. В начале был один большой Visual Effects Plus, где все смешано: пыль, свет, птицы, светлячки, вода, Nether, End, glow, частицы. Теперь это набор понятных маленьких рычагов, и каждый из них можно тестировать, включать, выключать и чинить отдельно.

Самый полезный вывод для будущего: в этой сборке нельзя относиться к shader/resourcepack-слою как к пустому месту, куда можно просто положить еще один эффект. Там уже живут Polytone, ReShaded, SCSS, White Outline, Whimscape, sky/fog ресурсы и разные моды окружения. Поэтому все, что касается post-processing, надо делать либо внутри уже существующего владельца shader pipeline, либо через маленький клиентский мод. А вот частицы, ambience, biome decorations и аккуратные Polytone effects - это как раз хорошая зона для resource pack хирургии.

Общий статус на сейчас: VFX-модульность и Fabulous-safe база получились; White Outline Blocks Only получился; fullscreen biome tint через отдельный Polytone RP признан неудачной точкой интеграции для текущей сборки. Следующий логичный шаг - либо передать tint в ReShaded как встроенную фичу, либо проектировать отдельный клиентский overlay-мод.
## 2026-06-30 - Chase the Skies + Atmospherics

Статус: завершено, рабочий вариант найден и проверен в игре.

### Цель

Нужно было разобраться с ресурспаком `Chase the Skies` из рабочей папки Polytone/resourcepack и понять, можно ли сохранить его красивый рассвет и закат, не ломая небо из `Atmospherics/Atmospherica`. Главная хотелка была простая: чтобы биомные sky/fog-настройки Atmospherics оставались главными днем, ночью и в разных биомах, но в моменты рассвета и заката включался выразительный визуальный эффект Chase.

### Что выяснили

`Chase the Skies` оказался не Polytone-паком, а OptiFine/MCPatcher custom sky паком:

- `assets/minecraft/optifine/sky/world0/sky1.properties` - рассвет.
- `sky2.properties` - дополнительное рассветное сияние.
- `sky3.properties` - дневной skybox.
- `sky4.properties` - закат.
- `sky5.properties` - дополнительное закатное сияние.
- `sky6.properties` - ночной skybox.

Дневной `sky_box.png` и ночной `sky_box_night.png` были полностью непрозрачными. Поэтому исходный пак не просто улучшал рассвет/закат, а глобально закрывал небо своей картинкой. Из-за этого Atmospherics терял контроль над биомными цветами неба и туманом.

### Первые решения и почему они не подошли

Сначала была сделана `Chase Overlay Pack` версия: дневной и ночной skybox отключили, а рассветные/закатные PNG сделали более прозрачными и перевели часть слоев в более мягкое смешивание. Идея была аккуратная: использовать Chase как световой overlay поверх Atmospherics.

Но на практике такой вариант не дал нужного визуального эффекта. Он был слишком компромиссным: сохранял совместимость, но терял тот самый выразительный характер Chase. После этого стало понятно, что нужен не overlay, а именно временная подмена skybox только в окнах рассвета и заката.

### Рабочее решение

Собрали версию-переключатель:

- оставили оригинальные рассветные слои Chase;
- оставили оригинальные закатные слои Chase;
- убрали дневной и ночной skybox из активных `.properties`;
- сохранили Atmospherics как владельца неба вне временных окон рассвета/заката.

Итоговая логика:

```text
День: Atmospherics.
Рассвет: временно включается Chase.
После рассвета: снова Atmospherics.
Закат: временно включается Chase.
Ночь: Atmospherics.
```

### Главная проблема

Первый zip с версией-переключателем Minecraft видел как resource pack, но сам эффект не работал. Лог показал важную деталь: `FSB-Interop` запускался и писал, что ищет OptiFine/MCPatcher skies, но не писал строк вида:

```text
Converting ... sky1.properties to FSB Format...
```

Это означало, что `FSB-Interop` видел сам zip, но не находил `.properties` внутри архива как валидные resource paths.

После проверки локального `fsb-interop` jar стало ясно, что он сканирует строго такие пути:

```text
assets/minecraft/optifine/sky/world0/sky*.properties
```

Старый архив был собран PowerShell-способом, и внутри zip пути получились в Windows-стиле с обратными слешами. Minecraft показывал пак в списке, но `FSB-Interop` не матчило такие пути своим шаблоном. Дополнительно была потенциальная проблема с дыркой в нумерации слоев: `sky1`, `sky2`, `sky4`, `sky5`.

### Финальное исправление

Был собран новый архив:

```text
C:\Users\godbless\Desktop\dsds\polytone\сюда кладем что в итоге получилось\chase_sunrise_sunset_switch_atmospherics_fsb_fixed.zip
```

В нем:

- пути внутри zip собраны с нормальными `/`, а не `\`;
- активные слои перенумерованы подряд: `sky1`, `sky2`, `sky3`, `sky4`;
- `sky1` и `sky2` отвечают за рассвет;
- `sky3` и `sky4` отвечают за закат;
- дневной `sky_box.png` и ночной `sky_box_night.png` не подключены активными `.properties`.

После этого `FSB-Interop` начал конвертировать sky-файлы, и ресурспак заработал.

### Проверка

Для проверки использовались команды:

```mcfunction
/gamerule doDaylightCycle false
/time set 23000
/time set 21000
/time set 12000
/time set 6000
```

Рассвет и закат начали включать Chase-скайбокс, а дневное состояние возвращалось под Atmospherics. Пользователь подтвердил, что исправленный вариант заработал.

### Итог

Получилось сохранить главное достоинство Chase the Skies - красивый рассвет и закат - без постоянной глобальной подмены неба. Atmospherics остается главным для биомного sky/fog большую часть времени, а Chase работает как временная атмосферная вставка.

Финальный рабочий артефакт:

```text
chase_sunrise_sunset_switch_atmospherics_fsb_fixed.zip
```

Дополнительно были сохранены оригиналы Chase-ассетов:

```text
C:\Users\godbless\Desktop\dsds\polytone\chase_the_skies_original_backup
```

### Общее мнение

Это хороший пример того, как в Minecraft resource pack-сборках проблема часто находится не там, где кажется. Сначала выглядело так, будто нужно изобретать Polytone shader, красить небо через конфиги Atmospherics или делать сложный fullscreen tint. Но реальное решение оказалось проще и чище: оставить старый OptiFine custom sky механизм, только ограничить его по времени и правильно упаковать для `FSB-Interop`.

Мне нравится итог, потому что он не воюет со сборкой. Мы не стали насильно красить небо ресурспаком, не полезли в Atmospherics-конфиги как в крайний шаг и не добавили еще один конфликтующий post-processing слой. Вместо этого мы нашли естественную границу ответственности: Atmospherics управляет базовой атмосферой и биомами, Chase отвечает только за свои сильные сцены рассвета и заката.

Главный технический урок: для FSB-Interop важна не только структура ресурспака на вид, но и фактические пути внутри zip. Если в логе нет `Converting ... to FSB Format...`, значит проблема не в цветах, времени суток или текстурах, а в том, что конвертер вообще не увидел sky `.properties`.

## 2026-06-30 - Whimscape + Water Caustics Compatibility

Статус: завершено. Собраны готовые артефакты для ресурспаков и вспомогательный набор палитр для дальнейшей настройки тумана.

### Цели

В этой итерации было две связанные цели вокруг визуальной цельности Whimscape:

- сделать отдельный compatibility patch для `Water Caustics`, чтобы подводная каустика не возвращала верхние грани блоков к ванильным текстурам;
- собрать визуальный UI-kit/палитровый набор по текстурам Whimscape, чтобы на его основе можно было подбирать цвета тумана для биомов и измерений.

Главная идея была не просто технически "починить текстуры", а сохранить общий художественный язык сборки: чтобы блоки, вода, каустика и туман читались как один цельный стиль.

### Задачи

По Water Caustics были выполнены такие задачи:

1. Изучена структура папок `Water Caustics` и `whimscape`.
2. Найдена точка конфликта: `Water Caustics` использует OptiFine CTM в `assets/minecraft/optifine/ctm/block/oceans` и подменяет только `faces=top`.
3. Проверено, что PNG Water Caustics являются вертикальными анимациями `16x1024`, то есть 64 кадра по `16x16`.
4. Сопоставлены имена текстур Water Caustics с блоковыми текстурами Whimscape.
5. Собран отдельный ресурспак-патч, который можно класть выше Water Caustics.
6. Сгенерированы новые анимированные PNG: база берется из Whimscape, а движение света переносится из Water Caustics.
7. Проверены размеры, количество файлов и ссылки `tiles=...` внутри `.properties`.

По палитровому киту были выполнены такие задачи:

1. Просканированы блоковые текстуры Whimscape.
2. Сформированы тематические категории для подбора атмосферы: Overworld, леса, джунгли/болота, пустыни, океан/лед, пещеры, Deep Dark, Nether, End, Pale Garden и builder-neutrals.
3. Для каждой категории собраны мозаики текстур.
4. Для каждой категории извлечены палитры и мягкие fog-кандидаты.
5. Добавлены чистые версии картинок для пипетки и подписанные версии с именами текстур.
6. Сформирован общий обзорный лист всех категорий.
7. Созданы `palette_summary.csv`, `texture_selection.json` и `README.md`.

### Проблемы

#### Water Caustics возвращал ванильные top-textures

Главная проблема была в том, что Water Caustics накладывал подводную каустику через свои собственные top-текстуры. В итоге боковые грани блока оставались в стиле Whimscape, а верхняя грань становилась ванильной с каустикой. На песке, камне, бревнах, prismarine и других блоках это выглядело как визуальный разрыв.

#### Water Caustics использует анимированные 16x1024-текстуры

Это нельзя было решить простым копированием `stone.png` из Whimscape. У Water Caustics каждая такая текстура - это анимированный столбец из 64 кадров. Нужно было сохранить движение каустики, но заменить художественную основу каждого кадра.

#### Не все имена совпадали напрямую

Часть файлов Water Caustics не имела прямого аналога в Whimscape:

```text
sand2 -> sand_alt_1
sand3 -> sand_alt_2
gravel2 -> gravel
prismarine2 -> prismarine
prismarine3 -> prismarine
prismarine_bricks2 -> prismarine_bricks
prismarine_bricks3 -> prismarine_bricks
```

Также был сохранен исходный нюанс Water Caustics: `gravel3.properties` продолжает ссылаться на `tiles=gravel2`.

#### Палитры нельзя было считать наивно

При первом проходе стало понятно, что plant-текстуры с прозрачностью могут загрязнять палитру почти черным цветом, если считать их как обычный RGB. Поэтому палитровый кит был пересобран так, чтобы цвета брались только по непрозрачным пикселям. Это особенно важно для цветов, листвы, травы, растений, sculk-vein и похожих текстур.

### Решения

#### Отдельный compatibility resource pack

Вместо изменения исходных папок был создан отдельный патч:

```text
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\water caustics WHIMSCAPE PATCH.zip
```

Также рядом оставлена распакованная папка:

```text
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\water caustics WHIMSCAPE PATCH
```

Патч содержит:

- `pack.mcmeta`;
- `pack.png`;
- 46 `.properties`;
- 46 `.png.mcmeta`;
- 47 пересобранных `.png` анимаций `16x1024`.

Логика использования: патч должен стоять выше `Water Caustics` в списке ресурспаков. Whimscape также должен быть включен как основной визуальный пакет.

#### Перенос каустики на Whimscape-основу

Для каждой Water Caustics-анимации был использован такой подход:

1. Берется 64-кадровая Water Caustics-текстура.
2. Считается среднее состояние каустики по кадрам.
3. Для каждого кадра вычисляется light/dark delta относительно среднего.
4. Эта дельта применяется к соответствующей текстуре Whimscape.
5. Получается новая анимация, где движение света сохранено, но базовый пиксель-арт уже Whimscape.

Это решение оказалось лучше простого наложения полупрозрачного слоя, потому что сохраняет оригинальный ритм и глубину Water Caustics, но убирает ванильный визуальный конфликт.

#### Whimscape Biome Fog Palette Kit

Для настройки тумана был создан отдельный набор:

```text
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\whimscape biome fog palette kit
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\whimscape biome fog palette kit.zip
```

Внутри набора есть:

- `00_ALL_CATEGORIES_palette_overview.png` - общий обзор категорий, палитр и fog-кандидатов;
- `*_mosaic_clean.png` - чистые мозаики текстур для пипетки;
- `*_mosaic_labeled.png` - мозаики с названиями текстур и средними HEX;
- `*_palette.png` - отдельные палитры по категориям;
- `palette_summary.csv` - таблица всех HEX-палитр и предложенных fog-цветов;
- `texture_selection.json` - список текстур, попавших в каждую категорию;
- `README.md` - краткое описание набора.

Категории:

- Overworld Meadows Plains;
- Forest Taiga Dark Oak;
- Jungle Swamp Mangrove Lush;
- Desert Badlands Warm;
- Cold Ocean Water;
- Caves Dripstone Geode;
- Deep Dark Ancient City;
- Nether Crimson Warped;
- End Outer Islands;
- Pale Garden Resin;
- Builder Neutrals Copper Stone.

### Итог

Итоговый результат по Water Caustics: конфликт с верхними гранями блоков решен через отдельный ресурспак-патч. Теперь каустика должна выглядеть как часть Whimscape, а не как ванильная вставка поверх Whimscape-блоков.

Итоговый результат по палитрам: появился удобный визуальный набор для дальнейшей настройки тумана. Его можно использовать как референс для Atmospherics/AtmosphericA, Polytone или любых других fog-настроек. Особенно полезны clean-мозаики: по ним можно брать пипеткой живые цвета прямо из текстур Whimscape, а не гадать на глаз.

### Артефакты

Основные файлы:

```text
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\water caustics WHIMSCAPE PATCH.zip
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\water caustics WHIMSCAPE PATCH
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\whimscape biome fog palette kit.zip
C:\Users\godbless\Desktop\dsds\whimscape+watercaustics\whimscape biome fog palette kit
```

Проверки:

- ZIP Water Caustics patch содержит ожидаемую структуру ресурспака.
- Все 47 PNG имеют размер `16x1024`.
- Все ссылки `tiles=...` в `.properties` резолвятся.
- Оригинальные папки `Water Caustics` и `whimscape` не перезаписывались.
- Палитровый кит пересобран с учетом прозрачности, чтобы прозрачные пиксели не искажали цветовые выборки.

### Общий комментарий

Эта работа хорошо продолжает линию всей сборки: мы не просто добавляем эффекты, а постепенно приводим разные визуальные слои к одному языку. Water Caustics сам по себе красивый, Whimscape сам по себе цельный, но без compatibility patch они спорили друг с другом на уровне отдельных граней блоков. После патча Water Caustics становится не чужим наложением, а почти естественным расширением Whimscape.

Палитровый кит - это уже следующий уровень аккуратности. Вместо того чтобы подбирать туман "примерно красивым цветом", теперь есть материал, вытащенный прямо из ресурс-пака: камни, листва, песок, sculk, end stone, nether-блоки, pale garden и декоративные нейтрали. Это делает настройку атмосферы более осмысленной: туман можно привязать к реальной цветовой ДНК пакета.

### Мое мнение

Мне нравится, что эта итерация получилась одновременно практичной и художественной. В ней нет ощущения "костыля ради костыля": патч решает конкретный конфликт, а палитровый набор создает основу для будущих решений. Это хороший тип работы для большой Minecraft-сборки, где красота часто ломается не из-за одного большого бага, а из-за десятков маленьких несостыковок между ресурс-паками, модами и визуальными системами.

Самое ценное здесь - мы выбрали не агрессивный путь. Мы не стали переписывать Water Caustics, не стали менять Whimscape, не стали вручную рисовать все заново. Вместо этого мы нашли способ перенести движение каустики на художественную основу Whimscape и оставить оба пакета в их роли. Это аккуратная интеграция, а не силовая переделка.

С палитрами тоже хороший задел: теперь можно двигаться к туману не вслепую, а через набор референсов. Если дальше настраивать Atmospherics/AtmosphericA под Whimscape, этот кит будет полезной картой местности: где нужен теплый песчаный воздух, где глубокий sculk-синий, где холодный океанический серо-голубой, а где мягкая pale garden-муть.

Общее ощущение: сборка становится взрослее. Она уже не просто набор красивых паков, а система, где визуальные части начинают договариваться друг с другом.

---

# Dev Log: Arche worldgen datapack

Дата: 2026-06-30  
Тема: перенос и чистка datapack с природной аркой `world_gen:arche` под Minecraft 1.21.1 / Paxi

## Цели

Главная цель этой итерации была простая и практичная: взять datapack из `C:\Users\godbless\Desktop\dsds\arche`, вытащить из него только нужную worldgen-фичу `arche`, адаптировать ее под инстанс Minecraft 1.21.1 и установить через Paxi.

Нужно было:

- удалить все лишние структуры, биомы и worldgen-правки, кроме `world_gen:arche`;
- не переносить чужие biome/feature-наборы `autumn` и `more_biomes`;
- не трогать ванильный `minecraft:overworld` через огромный dimension override;
- положить готовый datapack в Paxi текущего инстанса;
- сделать такую же копию в папку `конфиги_для_configuredefaults`;
- проверить, что Minecraft видит datapack и что структура реально регистрируется в `/locate structure`.

## Задачи

По ходу работы были сделаны следующие шаги:

1. Разобран исходный datapack `arche`.
2. Найдены все файлы, связанные с `world_gen:arche`.
3. Отделены нужные NBT-шаблоны и worldgen JSON от лишнего содержимого.
4. Собран минимальный datapack `arche_1_21_1.zip`.
5. Установлен datapack в:
   `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\paxi\datapacks\arche_1_21_1.zip`
6. Сделан бэкап в:
   `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\paxi\datapacks\arche_1_21_1.zip`
7. Проверено содержимое архива, JSON-валидность и отсутствие ссылок на `autumn`, `more_biomes`, `ice_mushroom`, biome overrides и dimension overrides.
8. После первой проверки в игре найден и исправлен баг упаковки zip.
9. После исправления структура успешно появилась в `/locate structure world_gen:arche` и начала генерироваться в мире.
10. Дополнительно была изучена внутренняя логика самой структуры через NBT.

## Что было в исходнике

Исходный datapack оказался не только про арку. Внутри лежали:

- `data/world_gen/structure/arche.nbt`;
- `data/world_gen/structure/archebottom.nbt`;
- `data/world_gen/worldgen/structure/arche.json`;
- `data/world_gen/worldgen/structure_set/arche.json`;
- `data/world_gen/worldgen/template_pool/arche.json`;
- `data/world_gen/worldgen/template_pool/archebottom.json`;
- отдельная структура `more_biomes:ice_mushroom`;
- кастомные биомы `autumn` и `more_biomes`;
- placed/configured features для деревьев, мха, грибов и растительности;
- переопределения ванильных biome JSON;
- огромный `data/minecraft/dimension/overworld.json`, который добавлял `autumn:forest` в генератор Overworld.

Для цели сборки все это было лишним. Самым рискованным был именно `overworld.json`: он заменял генератор мира целиком и тащил за собой сторонние биомы. Поэтому он был полностью исключен.

## Итоговая структура datapack

В финальном архиве остался только минимальный набор:

```text
pack.mcmeta
data/world_gen/structure/arche.nbt
data/world_gen/structure/archebottom.nbt
data/world_gen/worldgen/structure/arche.json
data/world_gen/worldgen/structure_set/arche.json
data/world_gen/worldgen/template_pool/arche.json
data/world_gen/worldgen/template_pool/archebottom.json
```

`pack.mcmeta` был выставлен под Minecraft 1.21.1:

```json
{
  "pack": {
    "pack_format": 48,
    "supported_formats": {
      "min_inclusive": 48,
      "max_inclusive": 48
    },
    "description": "Arche worldgen only (Minecraft 1.21.1)"
  }
}
```

## Проблемы

### Datapack был виден, но структура не регистрировалась

Первая версия архива отображалась в `/datapack list`, мир запускался без явных ошибок, но команда:

```mcfunction
/locate structure world_gen:arche
```

возвращала ошибку, что такой структуры нет.

Это был важный симптом: Paxi видел сам datapack, но Minecraft не видел worldgen-ресурсы внутри него.

### Причина: неправильные пути внутри ZIP

Первая сборка была сделана через `Compress-Archive`. На Windows она положила файлы в zip с обратными слэшами:

```text
data\world_gen\worldgen\structure\arche.json
```

Для обычного zip это выглядит допустимо, но для Minecraft datapack-ресурсов нужны прямые слэши:

```text
data/world_gen/worldgen/structure/arche.json
```

Из-за этого `pack.mcmeta` читался, datapack считался включенным, но папка `data` фактически не распознавалась как нормальная datapack-структура.

### Дополнительная совместимость с 1.21.1

В JSON также были поля, похожие на более новый 1.21.x формат:

```json
"liquid_settings": "apply_waterlogging"
"override_liquid_settings": "apply_waterlogging"
```

Чтобы 1.21.1 точно не споткнулся, эти поля были убраны. После этого структура осталась чистой jigsaw-структурой без лишних параметров.

## Решения

### Пересборка архива через jar

Архив был пересобран через Java `jar`, чтобы внутри были корректные пути вида:

```text
data/world_gen/...
```

После пересборки проверка списка файлов показала нормальную структуру архива:

```text
META-INF/
META-INF/MANIFEST.MF
pack.mcmeta
data/
data/world_gen/
data/world_gen/structure/
data/world_gen/structure/arche.nbt
data/world_gen/structure/archebottom.nbt
data/world_gen/worldgen/structure/arche.json
data/world_gen/worldgen/structure_set/arche.json
data/world_gen/worldgen/template_pool/arche.json
data/world_gen/worldgen/template_pool/archebottom.json
```

Наличие `META-INF` от `jar` не мешает datapack.

### Проверка в игре

После перезапуска Minecraft:

```mcfunction
/datapack list
```

показал `arche_1_21_1.zip (paxi)`, а затем:

```mcfunction
/locate structure world_gen:arche
```

начал видеть структуру. После этого пользователь подтвердил, что структура реально генерируется и выглядит корректно.

## Логика генерации

Текущий `structure_set` использует случайный разброс:

```json
{
  "type": "minecraft:random_spread",
  "spacing": 15,
  "separation": 5,
  "salt": 5611399970
}
```

Сама структура ограничена биомом:

```json
"biomes": "minecraft:river"
```

И ставится через:

```json
"project_start_to_heightmap": "WORLD_SURFACE_WG"
```

То есть Minecraft выбирает случайные подходящие точки в речном биоме и ставит арку на поверхность. Он не анализирует направление реки, ширину русла и положение берегов.

## Что выяснилось про NBT

Внутри структуры есть jigsaw-логика, но она не про “начало и конец берега”. Она про стыковку основной арки и нижней части.

`arche.nbt`:

- размер примерно `45 x 38 x 46`;
- содержит один `minecraft:jigsaw`;
- jigsaw смотрит на пул `world_gen:archebottom`;
- `final_state`: `minecraft:air`.

`archebottom.nbt`:

- размер примерно `45 x 6 x 46`;
- содержит один `minecraft:jigsaw`;
- jigsaw смотрит обратно на `world_gen:arche`;
- `final_state`: `minecraft:water`.

Иными словами, структура состоит из основной арки и нижнего модуля/основания. Это не procedural bridge placement, а одиночная jigsaw-композиция.

## Ограничение datapack-подхода

Чистый datapack в vanilla worldgen почти не умеет делать условие вида:

```text
найди два берега по сторонам реки и поставь арку ровно между ними
```

Для такого поведения обычно нужен код мода или более сложная кастомная worldgen-система. Datapack может задать биомы, высоту, spacing/separation, template pools и сами NBT-шаблоны, но не умеет полноценно анализировать форму реки как “мостовую задачу”.

## Возможные будущие улучшения

Если захочется докручивать арку дальше, можно:

- изменить `spacing` и `separation`, чтобы арки появлялись реже или чаще;
- добавить `minecraft:frozen_river`, если нужны варианты в ледяных реках;
- сделать biome tag вместо прямой ссылки на `minecraft:river`;
- подредактировать NBT, чтобы “ножки” арки выглядели более береговыми;
- сделать несколько вариантов `arche` и добавить их в template pool с разными весами;
- создать отдельный вариант для широких рек, узких рек и заросших берегов;
- если когда-нибудь писать модовую логику, добавить поиск воды/берегов и ориентацию арки поперек русла.

## Итог

Итоговый результат: datapack `arche_1_21_1.zip` успешно перенесен, очищен, установлен через Paxi и проверен в игре.

Удалены все лишние биомы, структуры и генераторные правки. Оставлена только worldgen-фича `world_gen:arche` с нужными NBT-шаблонами и jigsaw-пулами. Основная проблема была не в самой структуре, а в упаковке zip: Windows-слэши внутри архива сделали datapack “видимым, но пустым” для Minecraft. После пересборки через `jar` структура зарегистрировалась и начала генерироваться.

## Общий комментарий

Эта история получилась хорошим примером аккуратной интеграции маленькой красивой worldgen-фичи в уже насыщенную сборку. Самое важное здесь было не просто “закинуть датапак”, а отделить нужное от лишнего. Исходник пытался принести с собой целый мини-набор биомов и правок Overworld, а пользователю нужна была только одна атмосферная арка.

Особенно удачно, что мы не стали тащить `overworld.json`. В сборках с большим количеством worldgen-модов такой файл может быть настоящей миной: он легко ломает совместимость, перетирает чужую генерацию и добавляет биомы, которые потом требуют еще пачку зависимостей. Минимальный datapack оказался гораздо более правильным решением.

Отдельно полезный урок: если datapack отображается в `/datapack list`, это еще не значит, что его содержимое реально читается. `pack.mcmeta` может быть виден, а `data` может не загрузиться из-за неправильных путей внутри архива. Для Minecraft zip-структура важна до мелочей.

## Мое мнение

Мне нравится, как эта итерация сложилась. Она маленькая по масштабу, но в ней есть очень “правильная” инженерная часть: не раздувать решение, не переносить чужой worldgen целиком, не ломать Overworld, а вытащить ровно тот выразительный элемент, ради которого все и затевалось.

Сама арка тоже приятная находка. Даже без логики “берег-берег” она работает как природный акцент: иногда хаотичный спавн в реке выглядит не как ошибка, а как часть ландшафтной странности. Но если думать о будущем, идея сделать ее более мостовой очень вкусная. Для datapack-уровня это почти предел, а вот модовая логика с поиском берегов могла бы превратить ее из красивой декорации в настоящий worldgen-момент.

Общее ощущение: мы добавили в сборку не просто еще один datapack, а маленький, чисто вырезанный кусочек природной архитектуры. Без лишнего багажа, без конфликтов и с понятным запасом для будущего развития.
