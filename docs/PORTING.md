# Portage vers une nouvelle version de Minecraft

## Procédure
1. Mettre à jour `gradle.properties` : `minecraft_version`, `minecraft_version_range`, `neo_form_version`, puis Fabric (https://fabricmc.net/develop) et NeoForge (https://projects.neoforged.net/neoforged/neoforge), et au besoin Loom et ModDevGradle. Reprendre d'abord les changements de configuration faits dans LyphBackpack s'il a déjà été porté.
2. `./gradlew build` : corriger les erreurs de compilation en suivant l'inventaire ci-dessous, `common` d'abord, puis chaque loader.
3. Vérifier chaque mixin (COMPATIBILITY.md) dans les nouvelles sources (aucun pour l'instant).
4. **Relire `ServerPlayer#startSleepInBed` et `AbstractBedBlock`** dans les nouvelles sources : ils portent les règles du lit (DECISIONS.md). Vérifier que la règle du lit de paille (`EnvironmentAttributes.STRAW_BED_RULE`) existe toujours et ne définit toujours pas le point de réapparition dans les données des dimensions (dépôt misode/mcmeta, `data/minecraft/dimension_type/`).
5. Repasser IN_GAME_TESTING.md sur les deux loaders.
6. Noter dans `DECISIONS.md` ce qui a changé. Si l'API publique (`api/`) a dû changer, c'est un changement cassant pour LyphBackpack (API.md, « Stabilité »).

## En attente
- **26.4** : sorti le 2026-12-08 ; à faire dès que NeoForge publie une version 26.4 (Fabric API la suit déjà).

## Inventaire des points de contact avec Minecraft et les loaders
| Classe ou méthode | Module | Utilisée par | Pourquoi |
|---|---|---|---|
| `net.fabricmc.api.ModInitializer` | fabric | `LyphSleepingBagFabric` | Point d'entrée Fabric |
| `net.neoforged.fml.common.Mod` | neoforge | `LyphSleepingBagNeoForge` | Point d'entrée NeoForge |
| `Item`, `Item.Properties#setId`, `DyeColor`, `ResourceKey`, `Identifier` | common | `SleepingBagItems` | Objets, identifiants |
| Onglets vanilla `minecraft:colored_blocks`, `minecraft:functional_blocks` ; l'objet `minecraft:pink_bed` (cherché par identifiant : `Items.PINK_BED` n'existe pas en 26.3) | common | `SleepingBagItems`, les deux loaders | Place des sacs après les lits |
| `Registry.register`, `BuiltInRegistries.ITEM` | fabric | `LyphSleepingBagFabric` | Enregistrement |
| `CreativeModeTabEvents.modifyOutputEvent` (Fabric API) | fabric | `LyphSleepingBagFabric` | Onglets créatifs |
| `RegisterEvent`, `BuildCreativeModeTabContentsEvent` | neoforge | `LyphSleepingBagNeoForge` | Enregistrement, onglets créatifs |
| Formats JSON : définition d'objet (teinte `minecraft:constant`), `crafting_shaped`, `crafting_shapeless` | ressources | — | Vérifiés sur les données vanilla 26.3 (dépôt misode/mcmeta, tags `26.3-data` et `26.3-assets`) |

| `AbstractBedBlock` : `getBedEnvironmentAttribute`, `destroyOnUse`, `destroyOnLeave`, `useWithoutItem`, `getDestroyProgress`, `updateShape`, `getShape`, `getCloneItemStack`, `createBlockStateDefinition` | common | `SleepingBagBlock` | Le bloc déroulé ; le jeu vérifie à chaque tick qu'un `AbstractBedBlock` est à la position de sommeil (`LivingEntity#checkBedExists`) |
| `EnvironmentAttributes.STRAW_BED_RULE`, `BedRule#canSleep()`, `BedRule#errorMessage()` | common | `SleepingBagBlock`, `SleepService` | Règle du lit de paille |
| `ServerPlayer#startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)`, `Player.BedSleepingProblem#message()` | common | `SleepService` | Le sommeil vanilla |
| `BlockStateProperties.HORIZONTAL_FACING`, `BED_PART`, `OCCUPIED` ; `EnumProperty.create` | common | `SleepingBagBlock` | États du bloc |
| `BlockEntity#saveAdditional(ValueOutput)`, `loadAdditional(ValueInput)`, `UUIDUtil.CODEC`, `new BlockEntityType<>(factory, Set<Block>)` | common | `SleepingBagBlockEntity`, `SleepingBagBlocks` | Propriétaire du sac |
| `BlockBehaviour.Properties` : `noLootTable`, `pushReaction(PushReaction.POPPED)` (ancien `DESTROY`), `mapColor(Function)` | common | `SleepingBagBlocks` | Rien ne tombe, détruit par les pistons |
| `ServerPlayer#stopSleepInBed(boolean, boolean)`, `LivingEntity#getSleepingPos()`, `Entity#blockPosition()`, `Entity#getDirection()` | common | `SleepingBags` | API : réveiller, savoir où dort le joueur, où dérouler |
| `Item#useOn(UseOnContext)` | common | `SleepingBagItem` | Dérouler depuis la main |
| Tag `minecraft:washed_away_by_fluids` | ressources | — | Emporté par l'eau, comme le lit de paille |

Changements de 26.3 rencontrés : les blocs n'ont plus de `codec()` ; `PushReaction.DESTROY` est devenu `POPPED` ; `Items.PINK_BED` n'existe plus.
