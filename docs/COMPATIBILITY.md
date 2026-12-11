# Compatibility with other mods

Rules: Lyphmods/handbook, ENGINEERING.md (loader API before mixins, never `@Overwrite`, MixinExtras rather than `@Redirect`, isolated `compat/`, compile-only dependencies).

## Our mixins
| Mixin | Loader | Target | Type | Why no API fits | Conflict risk |
|---|---|---|---|---|---|

_(None, and none planned: sleeping goes through `AbstractBedBlock` and `startSleepInBed`, DECISIONS.md.)_

## Lyph mods
| Mod | Relation | What is used |
|---|---|---|
| LyphBackpack | Uses LyphSleepingBag (optional dependency on its side) | The `api` package only (SPEC.md §11) |

## Mods touching sleep
The sleeping bag goes through the vanilla bed path, so these mods should apply to it as to a bed. To check in game when they exist for 26.3.

| Mod | Tested version | State | Notes |
|---|---|---|---|
| Night percentage or night speed-up mods | | Not tested | Sleeper count |
| Comforts (sleeping bags and hammocks) | | Not tested | Same idea: no id conflict expected, check that none of its mixins breaks ours |

## Target mods
| Mod | Tested version | State | Notes |
|---|---|---|---|
| Sodium | | Not tested | Rendering of the unrolled block |
| Iris + Bliss | | Not tested | Rendering of the unrolled block |
| ImmediatelyFast | | Not tested | |
| Entity Culling | | Not tested | |
| Lithium | | Not tested | |
