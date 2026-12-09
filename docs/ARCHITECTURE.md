# Architecture

Organisation multiloader (handbook, ENGINEERING.md ; DECISIONS.md).

```
build-logic/   plugins Gradle partagés : lyph-common, lyph-loader
common/        Minecraft vanilla (NeoForm), aucun import de loader
  core/        Java pur (aucun import Minecraft ni loader), testé par JUnit
  api/         API publique et stable, pour LyphBackpack et les autres mods
  client/      code client uniquement (rendu, entrées)
fabric/        point d'entrée et code propre à Fabric
neoforge/      point d'entrée et code propre à NeoForge
```

## Classes
| Classe | Module | Responsabilité |
|---|---|---|
| `LyphSleepingBag` | common | Identifiant du mod, journal, `init()` appelé par chaque loader |
| `platform.Registrar` | common | Enregistre une valeur dans un registre ; chaque loader fournit la sienne |
| `item.SleepingBagItem` | common | L'objet d'une couleur (une instance par couleur, comme les lits) ; clic droit sur le dessus d'un bloc → `SleepService` |
| `item.SleepingBagItems` | common | Les 16 objets en ordre des colorants, leur enregistrement, les onglets créatifs où ils vont |
| `core.UnrollRefusal` | common | Règles pures : premier refus (sol, fluide, place, plancher) avant les règles du lit, testées par JUnit |
| `block.SleepingBagBlock` | common | Bloc déroulé (`AbstractBedBlock`) : pied et tête, couleur dans l'état, règle du lit de paille, réenroulement (`destroyOnLeave`), incassable sauf en créatif, refus sans explosion (`destroyOnUse`), « occupé » pour les autres |
| `block.SleepingBagBlockEntity` | common | Sur la tête : UUID du propriétaire ; réenroule le sac dès que le propriétaire ne dort plus ici (filet de sécurité) |
| `block.SleepingBagBlocks` | common | Enregistrement du bloc et de son type d'entité de bloc |
| `sleep.SleepService` | common | Dérouler et dormir : nos refus, puis `startSleepInBed` avec la règle du lit de paille ; annule la pose si le jeu refuse |
| `LyphSleepingBagFabric` | fabric | Point d'entrée Fabric : enregistre directement, ajoute aux onglets (`CreativeModeTabEvents`) |
| `LyphSleepingBagNeoForge` | neoforge | Point d'entrée NeoForge : enregistre dans `RegisterEvent`, ajoute aux onglets (`BuildCreativeModeTabContentsEvent`) |

## Ressources (`common/src/main/resources`)
Par couleur : définition d'objet `items/<couleur>_sleeping_bag.json` (un seul modèle, teinte constante = couleur de colorant du jeu), recette `<couleur>_sleeping_bag.json`, teinture `dye_<couleur>_sleeping_bag.json` (forme des recettes `dye_<couleur>_bed` vanilla). Communs : modèle `item/sleeping_bag` (calque 0 teinté, calque 1 sangles), tag `sleeping_bags`, traductions anglais et français. Textures provisoires (STYLE.md).

## API publique
| Classe | Responsabilité |
|---|---|
| `api.SleepingBags` | Façade publique stable (SPEC.md §11, API.md), délègue à `SleepService` |
| `api.SleepResult` | Résultat de `trySleep` |

Le jar `api` (`:common:apiJar`, dans `common/build/libs`) ne contient que ce package.

## CI
`.github/smoke-server.sh` : démarre un serveur dédié par loader (DECISIONS.md).
