# AtmosphericA 1.0.0: заметки по декомпиляции и совместимости

<!-- tags: notes, mod:atmospherics, atmospherics, config, fog, weather, sky, client, neoforge, mc-1.21.1 -->

## Метод

Исходный `.jar` был распакован и декомпилирован локально:

- входной файл: `atmospherica-1.0.0.jar`;
- декомпилятор: CFR `0.152`;
- результат: `../_analysis/decompiled/`;
- ресурсы `.jar`: `../_analysis/jar/`.

Код читаемый, имена пакетов и классов сохранены:

```text
com.beash.atmospherica
com.beash.atmospherica.client
com.beash.atmospherica.config
com.beash.atmospherica.mixin
```

## Метаданные `.jar`

Из `META-INF/neoforge.mods.toml`:

- `modLoader = javafml`;
- `loaderVersion = [4,)`;
- `modId = atmospherica`;
- `version = 1.0.0`;
- `displayName = AtmosphericA`;
- `authors = Beash`;
- `license = All Rights Reserved`;
- описание: настройка тумана по биомам через меню на клавише `B`;
- Minecraft dependency: `[1.21.1]`, side `CLIENT`;
- NeoForge dependency: `[21.1.202,)`, side `CLIENT`.

Из `atmospherica.mixins.json`:

```json
{
  "required": true,
  "package": "com.beash.atmospherica.mixin",
  "compatibilityLevel": "JAVA_21",
  "mixins": [],
  "client": [
    "ClientLevelMixin",
    "DimensionSpecialEffectsMixin",
    "LevelRendererStarsMixin"
  ],
  "injectors": {
    "defaultRequire": 1
  }
}
```

## Активные mixin-точки

### `ClientLevelMixin`

Цель: `ClientLevel.getSkyColor`.

Поведение: если кастомное небо включено и рассчитан текущий цвет, vanilla-цвет неба заменяется на цвет AtmosphericA.

### `DimensionSpecialEffectsMixin`

Цель: `DimensionSpecialEffects.getSunriseColor`.

Поведение: во время дождя или грозы возвращает `null`, отключая vanilla sunrise color. Это нужно, чтобы погодные цвета не смешивались с восходом/закатом.

### `LevelRendererStarsMixin`

Цель: `LevelRenderer.renderSky`.

Поведение:

- запоминает `partialTick`;
- меняет яркость звёзд для дневного режима;
- перехватывает отрисовку `starBuffer`;
- рисует дополнительные слои звёзд в зависимости от `amount`;
- добавляет мерцание через синусоиды.

## Неактивный класс

В `.jar` есть `ClientLevelStarsMixin.class`, но он не перечислен в `atmospherica.mixins.json`. В обычной загрузке mixin он не должен применяться.

Этот класс тоже меняет `ClientLevel.getStarBrightness`, поэтому если вручную добавить его в mixin-конфиг, поведение звёзд может измениться и частично задвоиться с `LevelRendererStarsMixin`.

## Риски совместимости

Потенциальные конфликты:

- моды, которые тоже отменяют или меняют `ViewportEvent.RenderFog`;
- моды, которые меняют `ViewportEvent.ComputeFogColor`;
- моды, которые подменяют `ClientLevel.getSkyColor`;
- моды, которые делают redirect `LevelRenderer.renderSky` или меняют `starBuffer`;
- shader-паки и рендер-моды, которые обходят vanilla sky/fog pipeline.

Фактические эффекты:

- туман AtmosphericA не применяется к воде, лаве и рыхлому снегу;
- цвет неба подменяется глобально на клиенте через `getSkyColor`;
- погода отключает sunrise color только когда `rainLevel > 0` или `thunderLevel > 0`;
- настройки создаются автоматически при посещении биома, что может постепенно разрастить `byBiome`.

## Замечания по UI

- Экраны не ставят игру на паузу.
- `FogConfigScreen` и `WeatherConfigScreen` применяют часть значений сразу для live preview.
- `StarsConfigScreen` сохраняет изменения при движении слайдеров только в памяти, а на диск пишет при действиях, где вызывается `save(true)`. При обычной игре конфиг также сохраняется другими действиями главного меню.
- Боковые панели главного экрана включаются только если центральная область оставляет слева минимум `95` пикселей.
- В локализации есть `Import` и `Export`, но в коде версии 1.0.0 нет активных кнопок/логики для них.

## Рекомендации для будущей доработки

- Добавить реальный импорт/экспорт пресетов.
- Сделать кнопку `Stars` доступной и на узком экране.
- Добавить отдельную кнопку сохранения на экране звёзд или сохранять при `Done`.
- Не создавать запись биома автоматически, если пользователь ничего не менял, чтобы конфиг меньше разрастался.
- Явно подключить или удалить `ClientLevelStarsMixin`, чтобы в сборке не было неактивного поведения.

