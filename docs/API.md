# API publique — guide d'intégration

Pour LyphBackpack et tout autre mod qui veut utiliser le sac de couchage **sans dépendre de LyphSleepingBag à l'exécution**. Comportement : SPEC.md §11. Seul le package `io.github.lyphmods.sleepingbag.api` est public ; le reste du mod peut changer à tout moment.

_Version de l'API : 1 (2026-12-09)._

## Ce qu'elle offre
Classe `SleepingBags` (méthodes statiques) :

| Méthode | Côté | Usage dans LyphBackpack |
|---|---|---|
| `MOD_ID` (`"lyph_sleepingbag"`), `API_VERSION` (`1`) | les deux | Savoir si le mod est là, et quelle API il offre |
| `isSleepingBag(ItemStack)` | les deux | Filtre de la case dédiée |
| `color(ItemStack) → Optional<DyeColor>` | les deux | Couleur du rouleau dessiné sur le sac |
| `trySleep(ServerPlayer, ItemStack) → SleepResult` | serveur | La touche « dormir » : déroule le sac aux pieds du joueur, dans la direction de son regard, et le couche. Toutes les règles et tous les messages sont gérés ici |
| `isInSleepingBag(Player)` | les deux | Cacher le rouleau sur le sac pendant le sommeil (côté client, sans réseau en plus) |
| `rollUp(ServerPlayer)` | serveur | Réveiller et réenrouler, par exemple si le sac à dos est retiré ou posé pendant le sommeil |

`SleepResult` : `ASLEEP`, `ALREADY_SLEEPING`, `NOT_A_SLEEPING_BAG`, `REFUSED` (le joueur a déjà vu la raison). `isAsleep()` suffit en général.

**L'objet n'est jamais déplacé** : `trySleep` le lit seulement. Il reste dans la case du sac à dos pendant tout le sommeil, et il n'y a rien à rendre au réveil (DECISIONS.md, « L'objet ne quitte jamais l'inventaire »).

## Compiler contre l'API
Le build produit un jar qui ne contient que l'API (classes et sources) : `common/build/libs/lyph_sleepingbag-common-<version>-api.jar` (tâche `:common:apiJar`, lancée par `build`).

Dans le mod qui l'utilise, en dépendance de **compilation seulement** (jamais incluse dans son jar) :
```groovy
dependencies {
    compileOnly files('libs/lyph_sleepingbag-common-<version>-api.jar')
}
```
Comment le jar arrive dans `libs/` (copie à la main, version GitHub, Maven de Modrinth) : à décider à l'étape 5 de LyphBackpack (DECISIONS.md, « Ouvert »).

## L'appeler sans dépendance à l'exécution
1. Une classe de compat, par exemple `compat/sleepingbag/SleepingBagCompat`, est la **seule** à importer `io.github.lyphmods.sleepingbag.api`.
2. Le reste du mod ne la touche qu'après avoir vérifié que le mod est chargé, avec le texte de l'identifiant (pas la constante, qui chargerait la classe) :
   - Fabric : `FabricLoader.getInstance().isModLoaded("lyph_sleepingbag")`
   - NeoForge : `ModList.get().isLoaded("lyph_sleepingbag")`
3. Sans LyphSleepingBag, la classe de compat n'est jamais chargée : aucune erreur, et la case du sac de couchage n'existe pas.

Dans `fabric.mod.json`, déclarer `"suggests": { "lyph_sleepingbag": "*" }` ; dans `neoforge.mods.toml`, une dépendance `type = "optional"`. Ainsi le loader connaît la relation sans l'exiger.

## Stabilité
- Une signature publique ne change jamais sans version majeure du mod (`!` et `BREAKING CHANGE` dans le commit, entrée dans DECISIONS.md).
- Ajout d'une méthode ou d'une constante de `SleepResult` : version mineure, `API_VERSION` augmente.
- Seuls des types de Minecraft courants sont exposés (`ItemStack`, `ServerPlayer`, `Player`, `DyeColor`) : ils peuvent changer avec une version de Minecraft, comme pour tout mod.
