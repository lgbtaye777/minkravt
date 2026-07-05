# Systrace notes for this workspace

Source repo: https://github.com/AweiMC/Systrace

Local source mirror: `C:\Users\godbless\Desktop\dsds\_work\tools\Systrace`

Checked commit: `af298dafd233109a2cfd57ee9f92aaccbf9a9881`

CurseForge page checked on 2026-07-01: https://www.curseforge.com/minecraft/mc-mods/systrace

Modrinth page checked on 2026-07-01: https://modrinth.com/mod/systrace

## What It Is

Systrace is a diagnostic tool mod for exporting:

- loaded Mixin configs and target summaries
- all JVM thread names, states, and stack traces
- Java/class-loading/memory/GC MXBean snapshots
- CPU/RAM/disk/OS info through OSHI
- Java Flight Recorder recordings (`.jfr`)

It is useful as a companion to Spark, not as a replacement.

Spark is better for Minecraft-facing CPU sampling, TPS/MSPT, allocation profiling, and quick profile comparison. Systrace is better when we need a JVM-level artifact: thread state dumps, Mixin overlap visibility, GC/allocation/file/socket/lock events through JFR, or a support bundle to inspect after a crashy/stuttery session.

## Compatibility Notes

- Project target: Minecraft `1.21.1`, Java `21`.
- NeoForge metadata requires `neoforge >= 21.1` and `minecraft >= 1.21.1`.
- Source gradle properties currently reference NeoForge `21.1.172`; this workspace instance uses NeoForge `21.1.234`. That should be in-range, but test before adding it to the main instance.
- CurseForge and Modrinth list the project as client and server side, with game versions including `1.21.1` and `1.20.1`.
- The repo contains branches for `1.20.1`, `1.21.1`, and `main`.

## Commands

For the current NeoForge client instance, prefer client command:

```text
/stec
```

Exports a snapshot to:

```text
<minecraft folder>\logs\class_tracker_YYYYMMDD_HHMMSS\
```

Expected files:

- `system_info.log`
- `class_loading.log`
- `threads.log`
- `hardware_info.log`
- `mixin_info.log`
- `memory_info.log`

JFR:

```text
/stec jfr start
/stec jfr stop
```

JFR output path:

```text
<minecraft folder>\systrace_jfr\Systrace_recording_YYYYMMDD_HHMMSS.jfr
```

Server/admin command also exists:

```text
/ste
/ste jfr start
/ste jfr stop
```

`/ste` requires permission level `3`; `/stec` is client-side and registered with permission level `0`.

## JFR Events Enabled By The Mod

The source enables:

- `jdk.ExecutionSample` with `20 ms` threshold
- `jdk.ObjectAllocationInNewTLAB`
- `jdk.ObjectAllocationOutsideTLAB`
- `jdk.GarbageCollection`
- `jdk.GCHeapSummary`
- `jdk.GCPhasePause`
- `jdk.GCReferenceStatistics`
- `jdk.ThreadSleep`
- `jdk.ThreadPark`
- `jdk.JavaMonitorEnter`
- `jdk.JavaMonitorWait`
- `jdk.NativeMethodSample`
- `jdk.ClassLoadingStatistics`
- `jdk.ClassUnload`
- `jdk.ThreadStart`
- `jdk.ThreadEnd`
- `jdk.SocketRead`
- `jdk.SocketWrite`
- `jdk.FileRead`
- `jdk.FileWrite`

Because allocation stack traces and file/socket events can be noisy, use JFR for short targeted sessions first.

## When To Use

Good use cases:

- Spark says the server TPS/MSPT is healthy, but the user feels JVM/GC/thread stutter.
- Need to inspect Mixin density/overlap around a target class after a crash or weird compatibility issue.
- Need a snapshot of thread stacks while the game is in a bad state.
- Need GC/allocation/file IO evidence outside Spark's normal Web UI workflow.
- Need an artifact that can be opened in JDK Mission Control.

Avoid as the first tool when:

- The question is simple TPS/MSPT or hot CPU methods. Use Spark first.
- The user is doing a long casual play session. Systrace JFR can create large files and overhead.
- The instance is unstable on launch. Test Systrace in a copied/test instance before adding it to the main pack.

## Suggested Workflow

1. Run the normal Spark profile first.
2. If Spark is clean but stutter remains, install/test Systrace as a temporary diagnostic mod.
3. Start with `/stec` for a static snapshot.
4. For runtime stutter, run `/stec jfr start`, reproduce for `2-5` minutes, then `/stec jfr stop`.
5. Copy the `logs/class_tracker_*` folder or `.jfr` file into `_work/profiles/systrace/` for analysis.

Recommended workspace destination for captured artifacts:

```text
C:\Users\godbless\Desktop\dsds\_work\profiles\systrace\
```

## Cautions

- Do not leave JFR recording running indefinitely.
- Do not install into the main instance until a launch test passes.
- The mod uses a Mixin into `ListCommand.register` for `/ste` and a client command event for `/stec`.
- It reflectively reads Sponge Mixin internals (`Config.allConfigs`), so it may break if Mixin internals change.
- The README says output goes to `./systrace`, but source code currently writes the static snapshot to `logs/class_tracker_*` and JFR to `systrace_jfr`.
