# AtmosphericA 1.0.0: troubleshooting

<!-- tags: notes, mod:atmospherics, atmospherics, config, fog, weather, sky, client, neoforge, mc-1.21.1 -->

## Skybox, солнце, луна или звёзды видны в пещерах

Симптомы:

- игрок находится в `minecraft:dripstone_caves`, `minecraft:lush_caves` или другой подземной зоне;
- на дальнем плане виден горизонт/skybox;
- солнце, луна или звёзды полупрозрачно накладываются поверх пещеры;
- при выключении `Fog: OFF` в AtmosphericA проблема исчезает.

### Наиболее вероятная причина

AtmosphericA перехватывает `ViewportEvent.RenderFog`, выставляет свои `near/far` значения и отменяет vanilla-настройку тумана:

```java
event.setNearPlaneDistance(currentStart);
event.setFarPlaneDistance(currentEnd);
event.setCanceled(true);
```

Этот код применяется для всех обычных состояний камеры, включая cave biomes. Он не проверяет, видит ли камера небо, находится ли игрок под землёй и должна ли vanilla-логика оставить особый подземный/закрытый туман.

В текущем модпаке проблему дополнительно усиливает `Chunks Fade In`: его параметр `fog-override = "cylindrical"` переиспользует цвет тумана/неба при fade-отрисовке чанков. В самом конфиге Chunks Fade In рядом с этим параметром указано, что если видно солнце/луну сквозь terrain, этот параметр стоит менять.

### Быстрый workaround: только отключить fog override

В файле:

```text
config/chunksfadein.properties
```

поменять:

```properties
fog-override = "cylindrical"
```

на:

```properties
fog-override = "none"
```

В проверенном инстансе это изменение уже внесено, а резервная копия лежит рядом:

```text
config/chunksfadein.properties.atmospherica-test-backup
```

После изменения нужно полностью перезапустить клиент.

### Более жёсткий профиль: оставить анимацию, убрать fade/fog

Если одного `fog-override = "none"` недостаточно, можно оставить сам Chunks Fade In включённым, но выключить часть, которая смешивает чанки с туманом:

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

В проверяемом инстансе сейчас выставлен именно этот профиль. Chunks Fade In снова включён как `.jar`, а не `.jar.disabled`.

Резервная копия предыдущего состояния:

```text
config/chunksfadein.properties.before-animation-only-20260626-212049
```

### Если workaround не помог

Проверять по очереди:

1. В `chunksfadein.properties` временно поставить `fade-enabled = false`.
2. Если артефакт исчез, конфликт точно связан с fade-отрисовкой чанков и цветом тумана.
3. Если не исчез, временно отключить `fabricskyboxes` / `fsb-interop` и проверить, остаётся ли наложение звёзд/луны.
4. Если исчезает только при `Fog: OFF` в AtmosphericA, корень остаётся в `RenderFog` override AtmosphericA.

### Правильное исправление в коде AtmosphericA

Мод должен пропускать vanilla fog setup в закрытых подземных условиях. Минимальная логика:

```java
BlockPos cameraBlock = BlockPos.containing(event.getCamera().getPosition());
boolean underground = !level.canSeeSky(cameraBlock);
boolean caveBiome = biomeId.getPath().contains("caves")
    || biomeId.getPath().contains("cave")
    || biomeId.getPath().contains("deep_dark");

if (underground && caveBiome) {
    return;
}
```

Такой guard нужен минимум в:

- `ClientOnly.onRenderFog`;
- `ClientOnly.onComputeFogColor`;
- желательно также в sky override, чтобы `ClientLevelMixin` не отдавал кастомный sky color там, где vanilla ожидает подземный рендер.

Более аккуратный вариант - добавить настройку вроде:

```json
"respectVanillaUndergroundFog": true
```

и включить её по умолчанию.

## Surface-biome fog в обычных пещерах после патча 1.0.1-underground

Если в пещере под `minecraft:forest`, `minecraft:plains` или другим surface-биомом виден цветной surface fog, проверьте:

1. В папке `mods` должен быть включён `atmospherica-1.0.1-underground.jar`, а старый `atmospherica-1.0.0.jar` должен быть отключён или удалён.
2. В меню `B -> Atmosphere -> Underground` должны быть включены `Enabled`, `Require no sky`, `Ignore night`, `Ignore weather` и `Suppress sky`.
3. `Threshold Y` по умолчанию `56`; если пещеры модпака начинаются выше, поднимите значение.
4. Если нужно проверить fallback принудительно, временно выключите `Require no sky`: тогда правило будет срабатывать только по высоте.
5. Для настоящих cave biomes проверьте `B -> Atmosphere -> Caves`: `dripstone_caves`, `lush_caves`, `deep_dark` должны быть в списке или должны матчиться через `Match cave names`.

Важно: workaround для Chunks Fade In остаётся совместимым. Рекомендуемый профиль по-прежнему держит `fog-override = "none"`, а fade/fog-части отключёнными, чтобы сторонний fade renderer не смешивал skybox и туман поверх пещер.
