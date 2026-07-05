# Current Build Spark Notes

<!-- tags: notes, spark, performance, current-build, mods, mc-1.21.1, neoforge -->

Контекст для текущего инстанса:

```text
C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft
Minecraft 1.21.1 / NeoForge 21.1.234
```

Перед выводами всегда проверяй свежий `minecraft\mods`, потому что состав сборки меняется.

## Визуал, рендер, чанковые меши

Моды/зоны, которые могут проявляться в `Render thread` и `Chunk Render Task Executor`:

- `sodium`
- `ImmediatelyFast`
- `continuity`
- `polytone`
- `entityculling`
- `moreculling`
- `entity_model_features`
- `entity_texture_features`
- `lambdynamiclights`
- `particlerain`
- `SubtleEffects`
- `eg_particle_interactions`
- `sodiumcoreshadersupport`
- ресурспаки с CTM/overlay/emissive/textures

Полезные профили:

```text
/sparkc profiler start --thread "Render thread" --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment render_thread_visuals
```

```text
/sparkc profiler start --thread * --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment visuals_chunk_rebuild_allthreads
```

Ищи классы Sodium/Continuity/EMF/ETF/MoreCulling/Polytone и Minecraft renderer classes.

## Worldgen, чанки, биомы

Моды/зоны:

- `c2me`
- `TerraBlender`
- `biolith`
- `lithostitched`
- `YungsApi`, `YungsCaveBiomes`
- `Oh-The-Trees-Youll-Grow`
- `gardens-of-the-dead`
- `ClimateRivers`
- `underground-rivers`
- `riverinjungle`
- `subwild`
- `zfastnoise`

Полезный профиль:

```text
/sparkc profiler start --thread "c2me.*|.*worker.*|Server thread" --regex --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment worldgen_workers_regex
```

Если проблема редкая и заметна как лаг сервера:

```text
/sparkc tickmonitor --threshold-tick 120 --without-gc
/sparkc profiler start --thread "Server thread" --interval 2 --only-ticks-over 120
/sparkc profiler stop --save-to-file --comment server_spikes_worldgen
```

Note 2026-07-01: avoid `/sparkc tickmonitor --threshold-tick 50` in this build. It reported almost every normal tick, spammed Spark chat messages, `Sounds` played chat sounds from Spark worker threads, and the client crashed in the sound engine. For worldgen checks, prefer the saved profiler command above without tickmonitor unless a higher threshold is needed.

## Сущности, AI, игровой тик

Моды/зоны:

- `TreeChop`
- `scary-creepers`
- `yyzsbackpack`
- `KubeJS`
- world/entity mods из текущего списка

Смотреть:

- `Server thread`
- `EntityTickList`
- `LivingEntity.tick`
- `Mob.aiStep`
- `PathNavigation`
- `Brain.tick`
- классы конкретного мода.

## Звук и частицы

Моды/зоны:

- `sounds`
- `sound_physics_perfected`
- `particlerain`
- `SubtleEffects`
- `eg_particle_interactions`

Смотреть:

- `Sound engine`
- `AsyncParticleTicker`
- `Render thread`
- allocation profile, если фризы совпадают с большим количеством эффектов.

## Память и GC

Оптимизационные/памятные зоны:

- `ferritecore`
- `modernfix`
- `lithium`
- `ImmediatelyFast`
- `c2me`

Проверять не “работает ли мод вообще”, а метрики до/после:

- heap used/committed/max;
- `gc`/`gcmonitor`;
- allocation profile;
- Render/Server/worker totals на одинаковом маршруте.
