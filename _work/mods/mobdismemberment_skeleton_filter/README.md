# Mob Dismemberment Skeleton Filter

<!-- tags: mc-1.21.1, neoforge, mod:mobdismemberment, mod:mobdismemberment-skeleton-filter, skeletons, ragdoll, mixin, performance -->

Small client-side NeoForge companion for `Mob Dismemberment 1.21.1-1.2.0`.

It prevents Mob Dismemberment from creating ragdoll gibs for every entity except:

- `minecraft:skeleton`
- `minecraft:wither_skeleton`
- `minecraft:stray`
- `minecraft:bogged`

`minecraft:skeleton_horse` is intentionally not allowed.

The original mod has no built-in entity whitelist/blacklist in its generated `mobdismemberment-client.toml`; this companion adds the filter with a Mixin into `EventHandlerClient.dismember(...)`.
