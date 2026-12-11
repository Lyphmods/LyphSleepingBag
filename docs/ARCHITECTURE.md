# Architecture

Multiloader layout (handbook, ENGINEERING.md; DECISIONS.md).

```
build-logic/   shared Gradle plugins: lyph-common, lyph-loader
common/        vanilla Minecraft (NeoForm), no loader import
  core/        pure Java (no Minecraft or loader import), tested with JUnit
  api/         public and stable API, for LyphBackpack and other mods
  client/      client-only code (rendering, input)
fabric/        entry point and Fabric-specific code
neoforge/      entry point and NeoForge-specific code
```

## Classes
| Class | Module | Responsibility |
|---|---|---|
| `LyphSleepingBag` | common | Mod id, logger, `init()` called by each loader |
| `platform.Registrar` | common | Registers a value into a registry; each loader provides its own |
| `item.SleepingBagItem` | common | The item of one colour (one instance per colour, like beds); right-click on the top of a block → `SleepService` |
| `item.SleepingBagItems` | common | The 16 items in dye order, their registration, the creative tabs they go into |
| `core.UnrollRefusal` | common | Pure rules: first refusal (ground, fluid, room, floor) before the bed rules, tested with JUnit |
| `block.SleepingBagBlock` | common | Unrolled block (`AbstractBedBlock`): foot and head, colour in the state, straw bed rule, rolling up (`destroyOnLeave`), unbreakable except in creative, refusal without explosion (`destroyOnUse`), "occupied" for others |
| `block.SleepingBagBlockEntity` | common | On the head: the owner's UUID; rolls the bag up as soon as the owner no longer sleeps here (safety net) |
| `block.SleepingBagBlocks` | common | Registration of the block and its block entity type |
| `sleep.SleepService` | common | Unroll and sleep: our refusals, then `startSleepInBed` with the straw bed rule; cancels the placement if the game refuses |
| `LyphSleepingBagFabric` | fabric | Fabric entry point: registers directly, adds to the tabs (`CreativeModeTabEvents`) |
| `LyphSleepingBagNeoForge` | neoforge | NeoForge entry point: registers in `RegisterEvent`, adds to the tabs (`BuildCreativeModeTabContentsEvent`) |

## Resources (`common/src/main/resources`)
Per colour: item definition `items/<colour>_sleeping_bag.json` (a single model, constant tint = the game's dye colour), recipe `<colour>_sleeping_bag.json`, dyeing `dye_<colour>_sleeping_bag.json` (shape of the vanilla `dye_<colour>_bed` recipes). Shared: model `item/sleeping_bag` (layer 0 tinted, layer 1 straps), tag `sleeping_bags`, English and French translations. Placeholder textures (STYLE.md).

## Public API
| Class | Responsibility |
|---|---|
| `api.SleepingBags` | Stable public facade (SPEC.md §11, API.md), delegates to `SleepService` |
| `api.SleepResult` | Result of `trySleep` |

The `api` jar (`:common:apiJar`, in `common/build/libs`) contains only this package.

## CI
`.github/smoke-server.sh`: starts a dedicated server per loader (DECISIONS.md).
