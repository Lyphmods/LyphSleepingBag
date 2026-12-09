# Compatibilité avec les autres mods

Règles : Lyphmods/handbook, ENGINEERING.md (API du loader avant les mixins, jamais `@Overwrite`, MixinExtras plutôt que `@Redirect`, `compat/` isolé, dépendances de compilation seulement).

## Nos mixins
| Mixin | Loader | Cible | Type | Pourquoi aucune API ne convient | Risque de conflit |
|---|---|---|---|---|---|

_(Aucun, et aucun prévu : le sommeil passe par `AbstractBedBlock` et `startSleepInBed`, DECISIONS.md.)_

## Mods Lyph
| Mod | Relation | Ce qui est utilisé |
|---|---|---|
| LyphBackpack | Utilise LyphSleepingBag (dépendance optionnelle de son côté) | Le package `api` seulement (SPEC.md §11) |

## Mods qui touchent au sommeil
Le sac de couchage passe par le chemin vanilla du lit, donc ces mods devraient s'appliquer à lui comme à un lit. À vérifier en jeu quand ils existent en 26.3.

| Mod | Version testée | État | Notes |
|---|---|---|---|
| Mods de pourcentage ou d'accélération de la nuit | | Non testé | Comptage des dormeurs |
| Comforts (sacs de couchage et hamacs) | | Non testé | Même idée : pas de conflit d'identifiants attendu, vérifier qu'aucun de ses mixins ne casse le nôtre |

## Mods cibles
| Mod | Version testée | État | Notes |
|---|---|---|---|
| Sodium | | Non testé | Rendu du bloc déroulé |
| Iris + Bliss | | Non testé | Rendu du bloc déroulé |
| ImmediatelyFast | | Non testé | |
| Entity Culling | | Non testé | |
| Lithium | | Non testé | |
