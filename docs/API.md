# Public API — integration guide

For LyphBackpack and any other mod that wants to use the sleeping bag **without depending on LyphSleepingBag at runtime**. Behaviour: SPEC.md §11. Only the `io.github.lyphmods.sleepingbag.api` package is public; the rest of the mod can change at any time.

_API version: 1 (2026-12-09)._

## What it offers
Class `SleepingBags` (static methods):

| Method | Side | Use in LyphBackpack |
|---|---|---|
| `MOD_ID` (`"lyph_sleepingbag"`), `API_VERSION` (`1`) | both | Know whether the mod is there, and which API it offers |
| `isSleepingBag(ItemStack)` | both | Filter of the dedicated slot |
| `color(ItemStack) → Optional<DyeColor>` | both | Colour of the roll drawn on the backpack |
| `trySleep(ServerPlayer, ItemStack) → SleepResult` | server | The "sleep" key: unrolls the bag at the player's feet, in the direction they are looking, and lays them down. Every rule and every message is handled here |
| `isInSleepingBag(Player)` | both | Hide the roll on the backpack during sleep (client-side, without extra networking) |
| `rollUp(ServerPlayer)` | server | Wake up and roll up, for instance if the backpack is taken off or placed during sleep |

`SleepResult`: `ASLEEP`, `ALREADY_SLEEPING`, `NOT_A_SLEEPING_BAG`, `REFUSED` (the player has already seen the reason). `isAsleep()` is usually enough.

**The item is never moved**: `trySleep` only reads it. It stays in the backpack's slot during the whole sleep, and there is nothing to give back on waking (DECISIONS.md, "The item never leaves the inventory").

## Compiling against the API
The build produces a jar containing only the API (classes and sources): `common/build/libs/lyph_sleepingbag-common-<version>-api.jar` (task `:common:apiJar`, run by `build`).

It reaches other mods through the Lyph Maven repository (`Lyphmods/maven`, handbook, ENGINEERING.md), published from CI (still to set up). In the mod using it, as a **compile-only** dependency (never included in its jar):
```groovy
dependencies {
    compileOnly "io.github.lyphmods:lyph_sleepingbag-api:<version>"
}
```
(Exact coordinates to be fixed when publishing is set up.)

## Calling it without a runtime dependency
1. A compat class, for example `compat/sleepingbag/SleepingBagCompat`, is the **only** one importing `io.github.lyphmods.sleepingbag.api`.
2. The rest of the mod only touches it after checking that the mod is loaded, with the id as a string (not the constant, which would load the class):
   - Fabric: `FabricLoader.getInstance().isModLoaded("lyph_sleepingbag")`
   - NeoForge: `ModList.get().isLoaded("lyph_sleepingbag")`
3. Without LyphSleepingBag, the compat class is never loaded: no error, and the sleeping bag slot doesn't exist.

In `fabric.mod.json`, declare `"suggests": { "lyph_sleepingbag": "*" }`; in `neoforge.mods.toml`, a dependency with `type = "optional"`. The loader thus knows the relation without requiring it.

## Stability
- A public signature never changes without a major version of the mod (`!` and `BREAKING CHANGE` in the commit, entry in DECISIONS.md).
- Adding a method or a `SleepResult` constant: minor version, `API_VERSION` goes up.
- Only common Minecraft types are exposed (`ItemStack`, `ServerPlayer`, `Player`, `DyeColor`): they can change with a Minecraft version, as for any mod.
