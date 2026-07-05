# Spark Profile Bridge

<!-- tags: tools, spark, spark-profile, json, profiler, bridge, mc-1.21.1 -->

Мостик для низкоуровневого Spark-профилирования текущей сборки.

Он делает две вещи:

- подхватывает локальные `.sparkprofile` / `.sparkheap`, которые Spark сохраняет через `--save-to-file`;
- если ссылка `https://spark.lucko.me/...` попала в `latest.log`, скачивает raw-профиль через `spark2json`.

## Запуск

Двойной клик:

```text
C:\Users\godbless\Desktop\dsds\_work\tools\spark_profile_bridge\start-spark-json-bridge.cmd
```

Или из PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\godbless\Desktop\dsds\_work\tools\spark_profile_bridge\spark-profile-bridge.ps1" watch
```

## Команды в Minecraft

Клиент, все потоки:

```text
/sparkc profiler start --thread * --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment baseline_client_allthreads
```

Render thread:

```text
/sparkc profiler start --thread "Render thread" --interval 2 --ignore-sleeping
/sparkc profiler stop --save-to-file --comment baseline_render_thread
```

Integrated server / Server thread, только долгие тики:

```text
/sparkc profiler start --thread "Server thread" --interval 2 --only-ticks-over 50
/sparkc profiler stop --save-to-file --comment baseline_server_spikes_over_50ms
```

Allocation profile:

```text
/sparkc profiler start --alloc --interval 524287
/sparkc profiler stop --save-to-file --comment baseline_allocations
```

## Куда всё падает

```text
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\raw
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\json
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\logs
```

Последний профиль всегда дублируется сюда:

```text
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\json\latest.json
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\json\latest.meta.json
```

Если Spark сохранит файл в неожиданное место, можно просто перетащить `.sparkprofile` или `.sparkheap` сюда, и watcher его подхватит:

```text
C:\Users\godbless\Desktop\dsds\_work\profiles\spark\incoming
```

Разовая конвертация файла/ссылки:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\godbless\Desktop\dsds\_work\tools\spark_profile_bridge\spark-profile-bridge.ps1" convert -InputPathOrCode "C:\path\to\profile.sparkprofile"
```
