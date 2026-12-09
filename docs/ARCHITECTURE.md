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
| `LyphSleepingBagFabric` | fabric | Point d'entrée Fabric |
| `LyphSleepingBagNeoForge` | neoforge | Point d'entrée NeoForge |

## Prévu (étapes 1 à 3 de la ROADMAP)
| Élément | Package | Responsabilité |
|---|---|---|
| Règles pures (orphelin ou pas, ordre des refus, géométrie pied/tête) | `core` | Décisions testables sans Minecraft |
| `SleepingBagItem` | `item` | L'objet, une instance par couleur ; clic droit sur un bloc → `SleepService` |
| `SleepingBagBlock` (hérite d'`AbstractBedBlock`) | `block` | Le bloc déroulé, propriété `color`, sans objet, ne fait rien tomber, hauteur de sommeil basse |
| `SleepingBagBlockEntity` | `block` | Sur la tête : UUID du propriétaire ; à chaque tick serveur, disparaît si le propriétaire ne dort plus ici |
| `SleepService` | `sleep` | Vérifie le §6 de SPEC.md, pose les deux cases, appelle `startSleepInBed` avec la `BedRule` dérivée, annule la pose en cas de refus |
| `SleepingBags` | `api` | Façade publique (SPEC.md §11), délègue à `SleepService` |
| `platform` | common + loaders | Enregistrement des objets, blocs et entités de bloc (le seul point qui diffère entre loaders pour l'instant) |
