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
| `item.SleepingBagItem` | common | L'objet d'une couleur (une instance par couleur, comme les lits) |
| `item.SleepingBagItems` | common | Les 16 objets en ordre des colorants, leur enregistrement, les onglets créatifs où ils vont |
| `LyphSleepingBagFabric` | fabric | Point d'entrée Fabric : enregistre directement, ajoute aux onglets (`CreativeModeTabEvents`) |
| `LyphSleepingBagNeoForge` | neoforge | Point d'entrée NeoForge : enregistre dans `RegisterEvent`, ajoute aux onglets (`BuildCreativeModeTabContentsEvent`) |

## Ressources (`common/src/main/resources`)
Par couleur : définition d'objet `items/<couleur>_sleeping_bag.json` (un seul modèle, teinte constante = couleur de colorant du jeu), recette `<couleur>_sleeping_bag.json`, teinture `dye_<couleur>_sleeping_bag.json` (forme des recettes `dye_<couleur>_bed` vanilla). Communs : modèle `item/sleeping_bag` (calque 0 teinté, calque 1 sangles), tag `sleeping_bags`, traductions anglais et français. Textures provisoires (STYLE.md).

## Prévu (étapes 1 à 3 de la ROADMAP)
| Élément | Package | Responsabilité |
|---|---|---|
| Règles pures (orphelin ou pas, ordre des refus, géométrie pied/tête) | `core` | Décisions testables sans Minecraft |
| `SleepingBagItem#useOn` | `item` | Clic droit sur un bloc → `SleepService` |
| `SleepingBagBlock` (hérite d'`AbstractBedBlock`) | `block` | Le bloc déroulé, propriété `color`, sans objet, ne fait rien tomber, hauteur de sommeil basse |
| `SleepingBagBlockEntity` | `block` | Sur la tête : UUID du propriétaire ; à chaque tick serveur, disparaît si le propriétaire ne dort plus ici |
| `SleepService` | `sleep` | Vérifie le §6 de SPEC.md, pose les deux cases, appelle `startSleepInBed` avec la `BedRule` dérivée, annule la pose en cas de refus |
| `SleepingBags` | `api` | Façade publique (SPEC.md §11), délègue à `SleepService` |
