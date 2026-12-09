# Portage vers une nouvelle version de Minecraft

## Procédure
1. Mettre à jour `gradle.properties` : `minecraft_version`, `minecraft_version_range`, `neo_form_version`, puis Fabric (https://fabricmc.net/develop) et NeoForge (https://projects.neoforged.net/neoforged/neoforge), et au besoin Loom et ModDevGradle. Reprendre d'abord les changements de configuration faits dans LyphBackpack s'il a déjà été porté.
2. `./gradlew build` : corriger les erreurs de compilation en suivant l'inventaire ci-dessous, `common` d'abord, puis chaque loader.
3. Vérifier chaque mixin (COMPATIBILITY.md) dans les nouvelles sources (aucun pour l'instant).
4. **Relire `ServerPlayer#startSleepInBed`** dans les nouvelles sources : c'est elle qui porte les règles du lit (DECISIONS.md). Vérifier que la `BedRule` reçue décide toujours du point de réapparition, et qu'aucune nouvelle règle n'y entre en conflit avec le sac de couchage.
5. Repasser IN_GAME_TESTING.md sur les deux loaders.
6. Noter dans `DECISIONS.md` ce qui a changé. Si l'API publique (`api/`) a dû changer, c'est un changement cassant pour LyphBackpack.

## En attente
- **26.4** : sorti le 2026-12-08 ; à faire dès que NeoForge publie une version 26.4 (Fabric API la suit déjà).

## Inventaire des points de contact avec Minecraft et les loaders
| Classe ou méthode | Module | Utilisée par | Pourquoi |
|---|---|---|---|
| `net.fabricmc.api.ModInitializer` | fabric | `LyphSleepingBagFabric` | Point d'entrée Fabric |
| `net.neoforged.fml.common.Mod` | neoforge | `LyphSleepingBagNeoForge` | Point d'entrée NeoForge |

Prévus à l'étape 2 (DECISIONS.md, « Le sommeil passe par le code vanilla du lit ») : `AbstractBedBlock` (et `getSleepHeight`, `findStandUpPosition`), `ServerPlayer#startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)`, `BedRule`, `Player.BedSleepingProblem`, `LivingEntity#checkBedExists` (vérifie `instanceof AbstractBedBlock`).
