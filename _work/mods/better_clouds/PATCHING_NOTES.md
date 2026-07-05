# Cloud Tweaks patching notes

<!-- tags: patch-notes, mod:better-clouds, better-clouds, clouds, rendering, neoforge, mc-1.21.1 -->

Working branch: `patch/1.21.1-neoforge`

Target:

- Minecraft: `1.21.1`
- NeoForge: `21.1.234`
- Java: `21`
- Mod id: `cloud_tweaks`

Build commands:

```powershell
.\gradlew.bat :neoforge:build
```

Output jar:

```text
neoforge/build/libs/cloud_tweaks+1.21.1-0.3.1-neoforge.jar
```

Notes:

- The upstream `1.21` branch used Architectury/Loom snapshot plugins that no longer resolve reliably.
- This workspace is prepared as a NeoForge-focused patch environment with `net.neoforged.moddev`.
- `common/src/main/java` and `common/src/main/resources` are wired directly into the `neoforge` source set.
- Fabric and Forge modules remain in the repository, but they are not included in this Gradle workspace.
- No jar has been copied into the Minecraft instance yet.
