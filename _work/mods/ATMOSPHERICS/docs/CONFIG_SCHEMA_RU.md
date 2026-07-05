# AtmosphericA 1.0.0: формат `atmospherica.json`

<!-- tags: notes, mod:atmospherics, atmospherics, config, fog, weather, sky, client, neoforge, mc-1.21.1 -->

Файл создаётся в папке конфигов Minecraft/NeoForge:

```text
config/atmospherica.json
```

Файл записывается pretty-printed JSON через Gson. Мод терпимо относится к отсутствующим новым полям и пересоздаёт дефолты.

## Верхний уровень

```json
{
  "byBiome": {},
  "weatherByBiome": {},
  "weather": {},
  "stars": {},
  "fogEnabled": true,
  "skyEnabled": true
}
```

Поля:

- `byBiome` - настройки тумана/неба по ID биома.
- `weatherByBiome` - погодные настройки по ID биома.
- `weather` - глобальный шаблон погоды, используется при создании нового погодного профиля биома.
- `stars` - настройки звёзд.
- `fogEnabled` - глобальный тумблер тумана. Если поле отсутствует или `null`, считается `true`.
- `skyEnabled` - глобальный тумблер неба. Если поле отсутствует или `null`, считается `true`.

## `byBiome`

Ключ - строковый ID биома, например `minecraft:plains`.

```json
{
  "byBiome": {
    "minecraft:plains": {
      "start": 0.0,
      "end": 128.0,
      "density": 1.0,
      "transitionSpeed": 1.0,
      "color": 12638463,
      "skyColor": 8037631,
      "nightStart": 0.0,
      "nightEnd": 96.0,
      "nightDensity": 1.25,
      "nightColor": 1973807,
      "nightSkyDarken": 1.0
    }
  }
}
```

Цвета хранятся десятичными числами, но логически это `0xRRGGBB`:

- `12638463` = `#C0D8FF`;
- `8037631` = `#7AA4FF`;
- `1973807` = `#1E1E2F`.

Дефолты для нового биома:

- `start`: `0.0`;
- `end`: `128.0`;
- `density`: `1.0`;
- `transitionSpeed`: `1.0`;
- `color`: vanilla fog color текущего биома;
- `skyColor`: vanilla sky color текущего биома;
- `nightStart`: `0.0`;
- `nightEnd`: `96.0`;
- `nightDensity`: `1.25`;
- `nightColor`: `1973807` / `#1E1E2F`;
- `nightSkyDarken`: `1.0`.

Sanitize-правила:

- цвета маскируются через `& 0xFFFFFF`;
- `transitionSpeed < 0` заменяется на `1.0`;
- `start < 0` заменяется на `0`;
- `end` поднимается минимум до `start + 1`;
- `density` поднимается минимум до `0.05`;
- `nightStart` поднимается минимум до `0`;
- `nightEnd` поднимается минимум до `nightStart + 1`;
- `nightDensity` поднимается минимум до `0.05`;
- `nightSkyDarken` ограничивается `0..1`.

## `weatherByBiome`

```json
{
  "weatherByBiome": {
    "minecraft:plains": {
      "rain": {
        "fog": 0.15,
        "sky": 0.15,
        "fogStart": 1.0,
        "fogEnd": 1.0,
        "fogColor": null
      },
      "thunder": {
        "fog": 0.18,
        "sky": 0.18,
        "fogStart": 1.0,
        "fogEnd": 1.0,
        "fogColor": null
      }
    }
  }
}
```

Поля `rain` и `thunder` имеют одинаковую схему:

- `fog`: `0..1`;
- `sky`: `0..1`;
- `fogStart`: `0..5`;
- `fogEnd`: `0..5`;
- `fogColor`: `null` или число `0..16777215`.

Дефолты:

- дождь: `fog = 0.15`, `sky = 0.15`;
- гроза: `fog = 0.18`, `sky = 0.18`;
- для обоих: `fogStart = 1.0`, `fogEnd = 1.0`, `fogColor = null`.

## `stars`

```json
{
  "stars": {
    "enabled": true,
    "amount": 100.0,
    "brightness": 1.0,
    "twinkle": 0.35,
    "dayStars": false,
    "dayAmount": 100.0,
    "dayBrightness": 1.0,
    "dayTwinkle": 0.35
  }
}
```

Диапазоны:

- `amount`: `0..1000`;
- `brightness`: `0..2`;
- `twinkle`: `0..1`;
- `dayAmount`: `0..1000`;
- `dayBrightness`: `0..2`;
- `dayTwinkle`: `0..1`.

## Минимальный пример ручной настройки

```json
{
  "byBiome": {
    "minecraft:swamp": {
      "start": 2.0,
      "end": 80.0,
      "density": 1.4,
      "transitionSpeed": 1.0,
      "color": 7697781,
      "skyColor": 7055140,
      "nightStart": 0.0,
      "nightEnd": 55.0,
      "nightDensity": 1.8,
      "nightColor": 1710618,
      "nightSkyDarken": 0.85
    }
  },
  "weatherByBiome": {
    "minecraft:swamp": {
      "rain": {
        "fog": 0.25,
        "sky": 0.3,
        "fogStart": 0.8,
        "fogEnd": 0.65,
        "fogColor": 6250335
      },
      "thunder": {
        "fog": 0.4,
        "sky": 0.45,
        "fogStart": 0.65,
        "fogEnd": 0.45,
        "fogColor": 3751247
      }
    }
  },
  "stars": {
    "enabled": true,
    "amount": 120.0,
    "brightness": 1.1,
    "twinkle": 0.4,
    "dayStars": false,
    "dayAmount": 100.0,
    "dayBrightness": 1.0,
    "dayTwinkle": 0.35
  },
  "fogEnabled": true,
  "skyEnabled": true
}
```


## AtmosphericA 1.0.1-underground: `atmosphereRules`

Patched-версия добавляет верхнеуровневую секцию `atmosphereRules`:

```json
{
  "atmosphereRules": {
    "underground": {
      "enabled": true,
      "thresholdY": 56,
      "requireNoSky": true,
      "ignoreNight": true,
      "ignoreWeather": true,
      "suppressSkyOverride": true,
      "profile": {
        "start": 0.0,
        "end": 96.0,
        "density": 1.65,
        "transitionSpeed": 0.8,
        "color": 2434861,
        "skyColor": 1514016,
        "nightStart": 0.0,
        "nightEnd": 96.0,
        "nightDensity": 1.65,
        "nightColor": 2434861,
        "nightSkyDarken": 0.0
      }
    },
    "caveBiomes": {
      "enabled": true,
      "matchCaveName": true,
      "ignoreNight": true,
      "ignoreWeather": true,
      "suppressSkyOverride": true,
      "biomeIds": [
        "minecraft:dripstone_caves",
        "minecraft:lush_caves",
        "minecraft:deep_dark"
      ]
    },
    "dimensionRules": {
      "minecraft:the_nether": {
        "ignoreNight": true,
        "ignoreWeather": true,
        "suppressSkyOverride": true
      },
      "minecraft:the_end": {
        "ignoreNight": true,
        "ignoreWeather": true,
        "suppressSkyOverride": true
      }
    }
  }
}
```

Порядок resolver-а: Nether/End dimension rule -> explicit cave biome -> underground fallback -> обычный biome profile.

- `underground.enabled` включает fallback для обычных surface-биомов под землёй.
- `thresholdY` по умолчанию `56`: ниже или равно этой высоте fallback может сработать.
- `requireNoSky` требует, чтобы камера не видела небо через vanilla-проверку `canSeeSkyFromBelowWater`.
- `ignoreNight` и `ignoreWeather` зануляют night/weather слои для стабильного подземного вида.
- `suppressSkyOverride` запрещает custom sky/sunrise blend в этом контексте, чтобы в пещере не протягивался surface skybox.
- `profile` — обычный `FogSettings`, редактируемый через GUI `B -> Atmosphere -> Underground`.
- `caveBiomes.biomeIds` задаёт явные cave-biome ID; `matchCaveName=true` дополнительно ловит ID, где path содержит `cave`/`caves`, и `deep_dark`.
- `dimensionRules` по умолчанию стабилизируют Nether и End: biome-профили остаются, но night/weather не применяются.

### Weather density в версии 1.0.2-underground-density

В `WeatherProfile` добавлено поле:

```json
"density": 1.0
```

Это погодный множитель плотности тумана. `1.0` сохраняет старое поведение, значения выше `1.0` делают дождь/грозу гуще, значения ниже `1.0` разрежают погодный туман. Диапазон GUI: `0.05..5.0`.

Погода по-прежнему работает как модификатор поверх текущего biome/underground профиля: сначала выбирается базовый fog profile, затем night layer, затем rain/thunder layer. Для cave/underground/Nether/End контекстов, где включён `ignoreWeather`, этот слой не применяется.
