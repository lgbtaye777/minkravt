<!-- tags: notes, mod-notes, minecraft, mc-1.21.1, neoforge, camera, particles, waterfall-particles, mod:handycam, mod:reactions, mod:auto-third-person, mod:subtle-effects, fresh-animations, better-combat -->

# Общие заметки по модам

Здесь лежат долговременные заметки и решения по модам текущей мастерской. Не заводить отдельный `NOTES.md`/`NOTES_RU.md` для каждого мода, если пользователь явно не попросил отдельный документ.

## Handycam вместо Camera Overhaul

Проверено: 2026-07-04.

Handycam - клиентский мод на кинематографичную/handheld-тряску камеры.

- Modrinth: https://modrinth.com/mod/kONpDzH3
- Modrinth slug: `handycam`
- GitHub: https://github.com/vercim/handycam
- Issues: https://github.com/vercim/handycam/issues
- Автор: `vercim`
- Mod id: `handycam`
- Текущая версия в инстансе: `1.3.1`
- Активный jar: `handycam-1.3.1-neoforge-1.21.1.jar`
- Лицензия: `LGPL-3.0-or-later` на Modrinth, `LGPL-3.0` в jar metadata.
- Сторона: client-side required, server-side unsupported.
- Совместимость по jar metadata: Minecraft `[1.21.1,1.21.2)`, NeoForge `[21.1.0,21.2.0)`, Cloth Config `[15,)`.

Решили использовать Handycam вместо Camera Overhaul. В этой сборке Handycam дает более удачный визуальный импакт: эффект камеры заметнее, живее и лучше ложится в текущую боевую/двигательную связку, чем Camera Overhaul. По ощущению это ближе к нужному "ручному" и кинематографичному движению камеры, а не просто легкой универсальной раскачке.

Текущее состояние в инстансе:

- Handycam активен: `handycam-1.3.1-neoforge-1.21.1.jar`
- Camera Overhaul выключен: `CameraOverhaul-v2.1.1-neoforge+mc[1.21-1.21.1].jar.disabled`

Рядом с Handycam сейчас используются отдельные правки камеры/третьего лица:

- `auto_third_person-neo-1.21.1-2.2-combat-godbless.jar`
- `leawind_third_person-2.3.0-smooth-origin-godbless-mc1.21-1.21.1-neoforge.jar`
- `smoothcameramovement-neoforge-1.21.1-1.0.2-patched-v3.jar`

Выключенные альтернативы/старые варианты:

- `CameraOverhaul-v2.1.1-neoforge+mc[1.21-1.21.1].jar.disabled`
- `smooththirdpersoncamera-26.05.28-mc1.21.1.jar.disabled`
- `leawind_third_person-2.3.0-mc1.21-1.21.1-neoforge.jar.disabled`
- `auto_third_person-neo-1.21.1-2.2.jar.disabled`

Это решение по feel/impact, а не строгий performance-бенчмарк. Не включать Camera Overhaul поверх Handycam без отдельного A/B-теста: эффекты камеры и mixin-правки могут складываться, из-за чего движение станет чрезмерным или начнет конфликтовать с третьим лицом/боевой камерой.

## SubtleEffects waterfall particles

Проверено: 2026-07-04.

Если при включённых потоках/каскадах воды видны крупные бело-серые брызги, похожие на водопадную пену, это не обязательно Streams Reflowing. В текущей сборке такой эффект подтвердился как кандидат из SubtleEffects: в jar есть `WaterfallTicker`, `WaterfallCloud`, `WaterfallDroplet`, `WaterfallMist`, а в конфиге `config/subtle_effects/environment.toml` был включён блок `[waterfalls]`.

Улика от проверки в игре: при отключении общего пункта Sodium/optimizedfpsmenu `Частицы: количество эффектов` эти брызги пропадали. Это совпадает с обычным particle pipeline SubtleEffects, а не с отдельным worldgen/config поведением Streams Reflowing.

Текущее решение:

- Активный конфиг: `C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft\config\subtle_effects\environment.toml`
- Дефолт сборки: `C:\Users\godbless\Desktop\dsds\конфиги_для_configuredefaults\config\subtle_effects\environment.toml`
- Меню сборки: начиная с `optimizedfps-sodium-menu-0.1.7-neoforge-1.21.1.jar`, пункт `Частицы: количество эффектов` держит waterfall spray SubtleEffects выключенным во всех режимах, включая `Стандартно`.
- `waterfallsEnabled = false`
- `smallWaterfallsEnabled = false`
- `forceSpawnMediumWaterfallParticles = false`
- `largeWaterfallsEnabled = false`
- `forceSpawnLargeWaterfallParticles = false`

Остальные эффекты SubtleEffects не выключались.

## Reactions 0.5.0

Проверено: 2026-07-04.

- Название: Reactions
- Версия в инстансе: `0.5.0`
- Файл в инстансе: `Reactions-neoforge-0.5.0+1.21.1.jar`
- Mod ID: `reactions`
- Автор: Tochuuu
- Modrinth: https://modrinth.com/mod/playereactions
- GitHub: https://github.com/Tochuuu/Reactions
- Issues: https://github.com/Tochuuu/Reactions/issues
- Лицензия: GPL-3.0-only / GNU GPL 3.0
- Тип: клиентский мод для эмоций/выражений лица игрока

По локальному `META-INF/neoforge.mods.toml` мод описан как: "A mod that adds dynamic expressions and facial personality to players."

В сборке основной ресурс-пак для анимации игрока - Fresh Animations Player Extension. Сам по себе он не закрывает нужную нам функцию эмоциональных глаз, где глаза меняют выражение и двигаются. Для этого есть отдельные патчи поверх Fresh Animations Player Extension, которые добавляют эмоции/глаза через ресурс-паковый слой.

Проблема, с которой уже сталкивались: параллельно используется Fresh Animations Player Extension X Better Combat / Fresh Animations Player Extension Combat, чтобы анимации игрока из Fresh Animations Player Extension нормально работали с ударами Better Combat. Когда этот Better Combat-совместимый ресурс-пак активен, ресурс-паки для эмоций глаз поверх Fresh Animations Player Extension либо ломались, либо вообще не срабатывали.

Reactions полезен как обход этого узкого места: он добавляет динамические выражения лица модом, а не пытается совместить несколько конфликтующих ресурс-паковых патчей через Entity Texture Features. Поэтому его стоит держать как основной вариант для эмоций игрока, если цель - сохранить Fresh Animations Player Extension, Better Combat-анимации и живые выражения лица одновременно.

В `options.txt` на момент проверки активны/присутствуют связанные ресурс-паки:

- `file/FA+Player-v1.1.zip`
- `file/PA-FA-Compat-v1.zip`

Better Combat установлен модом:

- `bettercombat-neoforge-2.3.2+1.21.1.jar`

Reactions установлен модом:

- `Reactions-neoforge-0.5.0+1.21.1.jar`

Если эмоции снова пропадут, сначала проверять не сам Reactions, а порядок и конфликт ресурс-паков вокруг Fresh Animations Player Extension, Player Animation/Fresh Animations compat-паков и Better Combat compat-пака. Reactions должен снижать зависимость от этих ресурс-паковых патчей, но визуальный слой игрока все равно может перекрываться активными моделями/текстурами.

## AutoThirdPerson старые заметки разработки

Перенесено из бывшего `C:\Users\godbless\Desktop\dsds\_work\mods\AutoThirdPerson\NOTES.md`.

### Things to do later

I've worked a lot on old Forge versions today, need to retest that the new Forge+Fabric versions work too.

Check that CrummyConfig error handling is the way I want it.

### Tracking what the player is riding

| version | note |
|---|---|
| forge 1.4.7 | watch every frame for player mounting things |
| forge 1.7.10 | watch every frame for player mounting things |
| forge 1.12.2 | `EntityMountEvent`, check the mounter == client.player |
| forge 1.16.5 | `EntityMountEvent` |
| fabric 1.16.5 | mixin to `LocalPlayer`, check startRiding/removeVehicle |
| forge 1.17.1 | `EntityMountEvent` |
| fabric 1.17.1 | mixin to `LocalPlayer` |
| forge 1.18.2 | `EntityMountEvent` |
| fabric 1.18.2 | mixin to `LocalPlayer` |
| forge 1.19.2 | `EntityMountEvent` |
| fabric 1.19.2 | mixin to `LocalPlayer` |
| forge 1.19.4 | `EntityMountEvent` |
| fabric 1.19.4 | mixin to `LocalPlayer` |

### Detecting manual F5 key presses

| version | note |
|---|---|
| forge 1.4.7 | keep track of expected third-person state; assume current != expected -> manual press |
| forge 1.7.10 | `InputEvent.KeyInputEvent` |
| forge 1.12.2 | `InputEvent.KeyInputEvent` |
| forge 1.16.5 | `InputEvent.KeyInputEvent` |
| fabric 1.16.5 | mixin to `Minecraft` |
| forge 1.17.1 | `InputEvent.KeyInputEvent` |
| fabric 1.17.1 | mixin to `Minecraft` |
| forge 1.18.2 | `InputEvent.KeyInputEvent` |
| fabric 1.18.2 | mixin to `Minecraft` |
| forge 1.19.2 | `InputEvent.Key` |
| fabric 1.19.2 | mixin to `Minecraft` |
| forge 1.19.4 | `InputEvent.Key` |
| fabric 1.19.4 | mixin to `Minecraft` |

### Skipping front-view

| version | note |
|---|---|
| forge 1.4.7 | ticker (`TickType.RENDER`) |
| forge 1.7.10 | ticker (`TickEvent.RenderTickEvent`) |
| forge 1.12.2 | ticker (`TickEvent.RenderTickEvent`) |
| forge 1.16.5 | ticker (`TickEvent.RenderTickEvent`) |
| fabric 1.16.5 | mixin to `GameRenderer`; available events in fabric-rendering-v1 are too late |
| forge 1.17.1 | ticker (`TickEvent.RenderTickEvent`) |
| fabric 1.17.1 | mixin to `GameRenderer` |
| forge 1.18.2 | ticker (`TickEvent.RenderTickEvent`) |
| fabric 1.18.2 | mixin to `GameRenderer` |
| forge 1.19.2 | ticker (`TickEvent.RenderTickEvent`) |
| fabric 1.19.2 | mixin to `GameRenderer` |
| forge 1.19.4 | ticker (`TickEvent.RenderTickEvent`) |
| fabric 1.19.4 | mixin to `GameRenderer` |

Forge `CameraSetupEvent`/`ViewportEvent.ComputeCameraAngles` would be perfect but it's fired one line too late.

### Architecture

Previous version: kinda Botania style, two "service" classes are required in the constructor: one for interacting with Minecraft and one for interacting with the loader. A little bit wrong, like logging requires interacting with FML on 1.4.7, so it's not really a vanilla-only capability, and I don't really think the separation proves useful.

Better approach imo: one mod class full of abstract methods, extended abstractly in the xplat module with whatever is possible to implement there, and further extended in the loader module.
