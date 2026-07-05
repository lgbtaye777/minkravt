# Sodium menu config workflow

<!-- tags: notes, mod:optimizedfps-sodium-menu, sodium, config-menu, gui, neoforge, mc-1.21.1 -->

## Короткий вывод

Да, меню `optimizedfpsmenu` можно превратить в центральную панель настроек сборки. Sodium Options API подходит для UI-слоя: он умеет добавлять целые страницы, группы опций и отдельные опции в уже существующие страницы Sodium.

Но это не универсальная кнопка "выключить любой мод прямо сейчас". В запущенной игре jar-мод уже загружен в JVM, его mixin-код уже применён, классы уже зарегистрированы. Поэтому безопасный будущий смысл таких переключателей:

- менять runtime-настройки модов, если мод читает конфиг живьём или даёт API;
- менять конфиг-файл и честно показывать "нужен перезапуск/перезаход/перезагрузка ресурсов";
- управлять нашими собственными pack-level настройками, которые потом применяются нашим же кодом.

## Что есть в текущем инстансе

- Minecraft `1.21.1`, NeoForge `21.1.234`.
- Sodium `0.6.13+mc1.21.1`.
- Sodium Options API `1.0.10` для NeoForge `1.21.1`.
- Reese's Sodium Options установлен.
- Forgified Fabric API установлен; Sodium Options API использует Fabric Event API внутри NeoForge-сборки.
- В `minecraft/config` уже есть много кандидатов под будущую панель: `sodiumextras-client.toml`, `entityculling.json`, `lambdynlights.toml`, `dynamic_fps.json`, `fallingleaves-client.toml`, `moreculling.toml`, `modernfix-mixins.properties`, `c2me.toml`, `asyncparticles/asyncparticles.json` и другие.

## Что даёт Sodium Options API

API предоставляет три события:

- `OptionGUIConstruction.EVENT`: добавить целую страницу в Sodium options. Для нашей панели это основной путь.
- `OptionPageConstruction.EVENT`: добавить группу настроек в существующую страницу.
- `OptionGroupConstruction.EVENT`: добавить или изменить отдельные опции внутри существующей группы.

Sodium-опция строится через `OptionImpl.createBuilder(type, storage)`, получает контрол (`TickBoxControl`, `CyclingControl`, `SliderControl`), binding и storage. При нажатии Apply Sodium:

1. вызывает binding `setValue(...)` для изменённых опций;
2. собирает затронутые `OptionStorage`;
3. вызывает у каждого `OptionStorage.save()`.

Это хорошая модель для будущих адаптеров: binding меняет значение в памяти адаптера, storage сохраняет/применяет.

## Классы будущих настроек

### Green: можно делать хорошо

Настройка подходит для live-переключателя, если выполняется хотя бы одно:

- это наша собственная настройка в `optimizedfpsmenu`;
- мод даёт публичное API для изменения значения;
- мод использует NeoForge `ModConfigSpec.ConfigValue`, и его код читает значение через `.get()` без долгого кеша;
- мод уже сам добавляет такую настройку в Sodium или свой экран и сохраняет её без перезапуска.

Примеры-кандидаты:

- часть `sodiumextras-client.toml`, потому что Sodium Extras уже сам показывает и сохраняет свои опции через Sodium-style меню;
- простые клиентские визуальные toggles, если после изменения они читаются каждый кадр/тик.

### Yellow: можно, но с пометкой

Настройка подходит для UI, но после Apply надо показывать статус:

- `Нужен перезапуск игры`;
- `Нужен перезаход в мир`;
- `Нужна перезагрузка ресурсов`;
- `Применится при следующем создании чанков/частиц/событии`.

Сюда попадают обычные JSON/TOML/properties конфиги, если нет доказанного live API. Мы можем корректно изменить файл, но не обязаны ожидать, что мод перечитает его сразу.

Примеры:

- `entityculling.json` с `skipEntityCulling`, `skipBlockEntityCulling`;
- `lambdynlights.toml` с `mode` и light source toggles;
- `fallingleaves-client.toml`;
- `eg_particle_interactions_config.json`;
- `asyncparticles/asyncparticles.json`, если настройка влияет на уже созданные worker/tick механики.

### Red: не делать live-переключателем

Такие вещи можно менять только как "поменять файл для следующего запуска":

- включение/отключение самого jar-мода;
- mixin-конфиги (`*-mixins.properties`, `ferritecore-mixin.toml`, часть `modernfix-mixins.properties`);
- worldgen/content registration/startup options;
- настройки, которые создают/удаляют registry entries, меняют зависимости, классы, mixin application;
- server/common config, если мир уже запущен и значение влияет на серверную логику.

## Базовый workflow для будущей настройки

1. Выбрать конкретную настройку, а не "мод целиком".
2. Найти источник правды:
   - публичный API мода;
   - NeoForge `ModConfigSpec` поле;
   - JSON/TOML/properties файл;
   - собственный конфиг `optimizedfpsmenu`.
3. Классифицировать применяемость: live, resource reload, world rejoin, game restart.
4. Сделать адаптер:
   - `get()` читает текущее значение;
   - `set(value)` меняет значение в памяти адаптера или config object;
   - `save()` сохраняет файл/вызывает config save;
   - `applyHint()` возвращает текст статуса для UI.
5. Перед изменением активного `minecraft/config` сделать backup по правилам мастерской.
6. Если настройка должна стать дефолтом сборки, синхронизировать финальную копию в `конфиги_для_configuredefaults`.
7. Проверить:
   - JSON/TOML/properties валиден;
   - активная и финальная копии совпадают;
   - игра не падает при открытии Sodium options;
   - изменение реально работает или честно помечено как restart-required.

## Предлагаемая архитектура в `optimizedfpsmenu`

```text
dev.optimizedfps.sodiummenu
  OptimizedFpsSodiumMenu.java
  menu/
    PackOptionPage.java
    PackOptionGroups.java
  option/
    PackOptionAdapter<T>.java
    ApplyMode.java
    BoolFileOption.java
    EnumFileOption.java
    IntFileOption.java
    NeoForgeConfigValueOption.java
  file/
    JsonConfigFile.java
    TomlConfigFile.java
    PropertiesConfigFile.java
    ConfigBackups.java
  registry/
    PackOptionsRegistry.java
```

`PackOptionAdapter<T>` должен быть тонкой прослойкой между Sodium option и конкретным конфигом. Тогда каждая новая настройка добавляется декларативно: название, tooltip, тип контрола, путь к конфигу, путь внутри файла, способ применения.

## Как делать "включить/выключить мод"

Правильная формулировка почти всегда: "включить/выключить функцию мода".

Возможные варианты:

- если у мода есть `enabled = true/false`, выносим именно это значение;
- если у мода есть набор mixin toggles, показываем их только как restart-required;
- если нужно отключать jar, лучше делать это вне игры через `.disabled` и после явного подтверждения, не через Sodium UI;
- если мод не имеет master toggle, делаем наш собственный pack toggle и используем его только там, где мы контролируем эффект.

## Первый хороший тест-кандидат

Лучше начать не с опасных mixin/worldgen настроек, а с простого визуального клиента:

- `sodiumextras-client.toml` -> `embeddiumextras.quality.fog`;
- или `entityculling.json` -> `skipEntityCulling`/`skipBlockEntityCulling`;
- или `fallingleaves-client.toml` -> мягкие визуальные параметры.

Для первого настоящего теста надо добавить рядом с опцией маленький статус в tooltip: `Применяется сразу` или `Нужен перезапуск игры`.

## Источники

- Sodium Options API Modrinth page: https://modrinth.com/mod/sodium-options-api/version/neoforge-1.21.1-1.0.10
- Sodium Options API CurseForge description and events: https://www.curseforge.com/minecraft/mc-mods/sodium-options-api
- Sodium Options API GitHub source: https://github.com/txnimc/SodiumOptionsAPI
- NeoForge config docs 1.21.1: https://docs.neoforged.net/docs/1.21.1/misc/config/
- NeoForge mod file docs: https://docs.neoforged.net/docs/gettingstarted/modfiles/
