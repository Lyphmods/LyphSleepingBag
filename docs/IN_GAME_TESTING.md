# Tests en jeu

Ce que Lyphmeno doit vérifier lui-même, une section par fonctionnalité, **sur les deux loaders** : `./gradlew :fabric:runClient` et `./gradlew :neoforge:runClient`.

## Mise en place (2026-12-09)
- Le jeu démarre sur chaque loader, et LyphSleepingBag apparaît dans la liste des mods (Mod Menu sur Fabric si installé, bouton « Mods » sur NeoForge).
- Le journal contient la ligne `LyphSleepingBag loaded`.
- Limite connue : le mod n'ajoute encore rien en jeu.

## Étape 1 — L'objet (2026-12-09)
- Onglets créatifs « Blocs colorés » et « Blocs fonctionnels » : les 16 sacs de couchage juste après le lit rose, dans l'ordre des lits.
- Chaque sac a sa couleur (texture provisoire : un rouleau teinté avec deux sangles en cuir), et son nom en français et en anglais (« Sac de couchage rouge », « Red Sleeping Bag »).
- Pile de 1.
- Établi : 3 laines de même couleur en ligne (n'importe quelle ligne) → 1 sac de cette couleur. 2 laines donnent toujours des tapis.
- Établi : un sac + un colorant d'une autre couleur → le sac de la couleur du colorant.
- Limites connues : clic droit avec le sac ne fait encore rien (étape 2) ; les recettes n'apparaissent dans le livre de recettes qu'après avoir été faites une fois (pas encore de déblocage, ROADMAP « Dette technique »).
