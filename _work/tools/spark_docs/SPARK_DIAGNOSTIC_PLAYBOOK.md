# Spark Diagnostic Playbook

<!-- tags: playbook, spark, performance, profiler, lag, tps, mspt, gc, mc-1.21.1, neoforge -->

Русская карта решений для использования Spark в мастерской `dsds`.

Перед тем как давать пользователю команду Spark, прочитай актуальные локальные доки:

- `spark-docs/docs/commands.mdx`
- релевантный guide из `spark-docs/docs/guides/`
- при работе с JSON/raw: `spark-docs/docs/misc/spark-raw-data.md`

Для текущего клиентского инстанса используется префикс `/sparkc`, потому что Spark установлен в клиент NeoForge/Fabric-подобного окружения. На выделенном сервере будет `/spark`.

## Базовый пользовательский маршрут

1. Запустить bridge:

```text
C:\Users\godbless\Desktop\dsds\_work\tools\spark_profile_bridge\start-spark-json-bridge.cmd
```

2. В игре запустить профиль.
3. Побегать по воспроизводимому сценарию.
4. Остановить профиль с `--save-to-file`.
5. Анализировать:

```text
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\json\latest.json
```

## Команды по симптомам

### Общая клиентская база после добавления мода

```text
/sparkc profiler start --thread * --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment baseline_client_allthreads
```

Использовать после добавления любого мода, если непонятно, где искать. В анализе сравнить с предыдущим baseline.

### Микрофризы при повороте камеры, прогрузке чанков, CTM/ресурспаках

```text
/sparkc profiler start --thread "Render thread" --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment render_thread_camera_or_visuals
```

Потом отдельный прогон всех потоков, потому что сборка чанковых мешей часто уходит в worker-потоки:

```text
/sparkc profiler start --thread * --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment visuals_allthreads_chunk_rebuild
```

Ищи в JSON/Viewer:

- `Render thread`
- `Chunk Render Task Executor`
- Sodium classes: `net.caffeinemc.mods.sodium`
- Continuity classes: `me.pepperbell.continuity`
- MoreCulling hooks/classes
- Polytone/resourcepack-related packages
- entity rendering: `LivingEntityRenderer`, `EntityRenderDispatcher`

### Серверные лаг-спайки / задержки логики

Сначала включить монитор тиков:

```text
/sparkc tickmonitor --threshold-tick 120 --without-gc
```

Note for this instance: do not use `/sparkc tickmonitor --threshold-tick 50` as the default. A normal Minecraft server tick targets 50 ms, so this can spam chat. On 2026-07-01 it triggered a `spark tickmonitor` + `Sounds` + `AsyncParticles`/sound stack conflict: Spark chat messages tried to play chat sounds from `spark-worker-pool`, produced `Accessing LegacyRandomSource from multiple threads`, then the client crashed in `SoundEngine.tickNonPaused` with `ConcurrentModificationException`.

Если спайки есть, профилировать только плохие тики:

```text
/sparkc profiler start --thread "Server thread" --interval 2 --only-ticks-over 120
/sparkc profiler stop --save-to-file --comment server_spikes_over_120ms
```

For this build, prefer `--only-ticks-over 120`/`100` and regular saved profiler files over noisy tickmonitor chat output.

Если спайки слабее, подобрать порог по выводу `tickmonitor`, например `25`, `35`, `70`.

### Worldgen, C2ME, генерация чанков, биомы

```text
/sparkc profiler start --thread * --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment worldgen_chunk_loading_allthreads
```

Если нужно сфокусироваться по потокам:

```text
/sparkc profiler start --thread "c2me.*|.*worker.*|Server thread" --regex --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment worldgen_workers_regex
```

Ищи:

- `c2me-worker`
- `C2ME Storage`
- `ChunkStep`
- `ChunkGenerator`
- `PlacedFeature`
- `BiomeSource`
- моды worldgen/biome из текущей сборки: `TerraBlender`, `Biolith`, `Lithostitched`, `YUNG`, rivers/biome mods.

### Подозрение на память, GC, allocation pressure

Сначала посмотреть состояние:

```text
/sparkc gc
/sparkc gcmonitor
```

Потом allocation profile:

```text
/sparkc profiler start --alloc --interval 524287
/sparkc profiler stop --save-to-file --comment allocations_baseline
```

Использовать, если есть фризы, совпадающие с GC, ростом памяти или подгрузкой визуальных ассетов.

### Проверка конкретного мода

Spark обычно не ограничивает сбор профиля “только модом X” напрямую. Правильный путь:

1. Понять, где мод работает: render thread, server thread, chunk workers, particles, network, IO.
2. Дать команду на релевантные потоки или `--thread *`.
3. В анализе искать классы/пакеты мода и пользоваться Sources View/Flat View.
4. Если вывод неочевиден, сделать A/B:
   - профиль с модом;
   - профиль в том же сценарии без мода или с отключенной функцией;
   - сравнить thread/method totals, MSPT, entity/chunk counts, allocation profile.

Примеры:

- визуальный мод/ресурспак/CTM: `Render thread` + allthreads на прогрузке чанков;
- AI/mob мод: `Server thread`, `--only-ticks-over`, область с мобами;
- worldgen мод: allthreads при генерации новых чанков;
- звук/частицы: allthreads + искать `Sound engine`, `AsyncParticleTicker`, classes мода.

### Проверка оптимизационного мода

Не оценивать оптимизационный мод только по наличию в списке модов.

Делать контролируемый сценарий:

1. Один и тот же мир/сид/позиция.
2. Одинаковый маршрут 2-5 минут.
3. Один профиль “до”, один профиль “после”.
4. Сравнить:
   - `Render thread`
   - `Server thread`
   - `Chunk Render Task Executor`
   - `c2me-worker`/worker-пулы
   - MSPT mean/max/95p
   - heap/GC/allocation profile

Если оптимизационный мод должен улучшать конкретную зону, проверять именно её. Например:

- culling-мод: entity/block render, `shouldRender`, occlusion/side checks;
- chunk/worldgen-мод: worker-потоки и генерация чанков;
- memory-мод: heap/GC/allocation;
- render-мод: render thread и chunk render task executor.

## Как читать результат

- `Server thread` важен для TPS/MSPT и игровой логики.
- `Render thread` важен для FPS, рендера мира, сущностей, UI, shader/post effects.
- `Chunk Render Task Executor` важен для перестройки чанковых мешей: Sodium, CTM, модели, текстурные/рендер-хуки.
- `c2me-worker` и похожие worker-потоки важны для чанков/worldgen/асинхронных задач.
- `AsyncParticleTicker` важен для частиц.
- `Sound engine` важен для звука.

Высокие значения в sleeping/waiting/accept/select потоках часто означают ожидание, а не проблему. Не обвинять `FileSystemWatchService`, `ServerSocketChannel.accept`, `Reference Handler`, `Netty ... IO` без подтверждения, что они реально держат CPU или связаны со спайком.

## Ограничения

- На Windows Spark использует Java sampler, async-profiler официально поддерживается на Linux/macOS. Для клиентской диагностики это всё равно полезно, но микрофризы GPU/драйвера/VSync лучше дополнительно проверять frametime-инструментом.
- Spark показывает Java call stacks. Он не видит чистую GPU-задержку напрямую.
- Для редких спайков обычный усреднённый профиль может размазать проблему. Используй `tickmonitor` и `--only-ticks-over`.
