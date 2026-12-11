# Porting to a new Minecraft version

## Procedure
1. Update `gradle.properties`: `minecraft_version`, `minecraft_version_range`, `neo_form_version`, then Fabric (https://fabricmc.net/develop) and NeoForge (https://projects.neoforged.net/neoforged/neoforge), and Loom and ModDevGradle if needed. First take the configuration changes made in LyphBackpack if it has already been ported.
2. `./gradlew build`: fix the compile errors following the inventory below, `common` first, then each loader.
3. Check each mixin (COMPATIBILITY.md) in the new sources (none for now).
4. **Re-read `ServerPlayer#startSleepInBed` and `AbstractBedBlock`** in the new sources: they carry the bed rules (DECISIONS.md). Check that the straw bed rule (`EnvironmentAttributes.STRAW_BED_RULE`) still exists and still doesn't set the respawn point in the dimension data (misode/mcmeta repository, `data/minecraft/dimension_type/`).
5. Go through IN_GAME_TESTING.md again on both loaders.
6. Note in `DECISIONS.md` what changed. If the public API (`api/`) had to change, it is a breaking change for LyphBackpack (API.md, "Stability").

## Pending
- **26.4**: released on 2026-12-08; to do as soon as NeoForge publishes a 26.4 version (Fabric API already follows it).

## Inventory of contact points with Minecraft and the loaders
| Class or method | Module | Used by | Why |
|---|---|---|---|
| `net.fabricmc.api.ModInitializer` | fabric | `LyphSleepingBagFabric` | Fabric entry point |
| `net.neoforged.fml.common.Mod` | neoforge | `LyphSleepingBagNeoForge` | NeoForge entry point |
| `Item`, `Item.Properties#setId`, `DyeColor`, `ResourceKey`, `Identifier` | common | `SleepingBagItems` | Items, identifiers |
| Vanilla tabs `minecraft:colored_blocks`, `minecraft:functional_blocks`; the `minecraft:pink_bed` item (looked up by id: `Items.PINK_BED` doesn't exist in 26.3) | common | `SleepingBagItems`, both loaders | Bags placed after the beds |
| `Registry.register`, `BuiltInRegistries.ITEM` | fabric | `LyphSleepingBagFabric` | Registration |
| `CreativeModeTabEvents.modifyOutputEvent` (Fabric API) | fabric | `LyphSleepingBagFabric` | Creative tabs |
| `RegisterEvent`, `BuildCreativeModeTabContentsEvent` | neoforge | `LyphSleepingBagNeoForge` | Registration, creative tabs |
| JSON formats: item definition (`minecraft:constant` tint), `crafting_shaped`, `crafting_shapeless` | resources | — | Checked against the vanilla 26.3 data (misode/mcmeta repository, tags `26.3-data` and `26.3-assets`) |
| `AbstractBedBlock`: `getBedEnvironmentAttribute`, `destroyOnUse`, `destroyOnLeave`, `useWithoutItem`, `getDestroyProgress`, `updateShape`, `getShape`, `getCloneItemStack`, `createBlockStateDefinition` | common | `SleepingBagBlock` | The unrolled block; the game checks every tick that an `AbstractBedBlock` is at the sleeping position (`LivingEntity#checkBedExists`) |
| `EnvironmentAttributes.STRAW_BED_RULE`, `BedRule#canSleep()`, `BedRule#errorMessage()` | common | `SleepingBagBlock`, `SleepService` | Straw bed rule |
| `ServerPlayer#startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)`, `Player.BedSleepingProblem#message()` | common | `SleepService` | Vanilla sleeping |
| `BlockStateProperties.HORIZONTAL_FACING`, `BED_PART`, `OCCUPIED`; `EnumProperty.create` | common | `SleepingBagBlock` | Block states |
| `BlockEntity#saveAdditional(ValueOutput)`, `loadAdditional(ValueInput)`, `UUIDUtil.CODEC`, `new BlockEntityType<>(factory, Set<Block>)` | common | `SleepingBagBlockEntity`, `SleepingBagBlocks` | The bag's owner |
| `BlockBehaviour.Properties`: `noLootTable`, `pushReaction(PushReaction.POPPED)` (formerly `DESTROY`), `mapColor(Function)` | common | `SleepingBagBlocks` | Nothing drops, destroyed by pistons |
| `ServerPlayer#stopSleepInBed(boolean, boolean)`, `LivingEntity#getSleepingPos()`, `Entity#blockPosition()`, `Entity#getDirection()` | common | `SleepingBags` | API: wake up, know where the player sleeps, where to unroll |
| `Item#useOn(UseOnContext)` | common | `SleepingBagItem` | Unroll from the hand |
| Tag `minecraft:washed_away_by_fluids` | resources | — | Washed away by water, like the straw bed |

26.3 changes met: blocks no longer have a `codec()`; `PushReaction.DESTROY` became `POPPED`; `Items.PINK_BED` no longer exists.
