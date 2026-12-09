# Feuille de route

Chaque étape se termine par une CI verte sur les deux loaders et une vérification en jeu par Lyphmeno (IN_GAME_TESTING.md). Comportement attendu : [SPEC.md](SPEC.md).

## Étape en cours : 0. Mise en place
- [x] Docs de départ et spécification
- [x] Dépôt multiloader (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3, CI verte sur les deux loaders
- [x] Réponses aux questions ouvertes de la spécification
- [ ] Vérification en jeu : le mod se charge sur les deux loaders

## Étapes suivantes
1. ✅ code, CI verte (2026-12-09), à vérifier en jeu — **L'objet** : enregistrement commun aux deux loaders (`platform`), 16 objets, textures provisoires, recette et teinture, onglets créatifs, traductions (anglais, français).
2. ✅ code, CI verte et serveur démarré sur les deux loaders (2026-12-09), à vérifier en jeu — **Dormir** : bloc déroulé (`AbstractBedBlock`) et son entité, pose depuis la main avec les refus du §6, sommeil par `startSleepInBed` avec la `BedRule` sans point de réapparition, refus sans explosion hors de l'Overworld, réenroulement au tick suivant, nettoyage des orphelins, propriétaire seul. Règles pures dans `core` avec tests ; GameTests serveur si le temps le permet.
3. ✅ code et CI verte (2026-12-09) ; testée en jeu avec LyphBackpack à son étape 5 — **API publique** : `SleepingBags` (SPEC.md §11), doc d'intégration pour LyphBackpack, choix de la distribution du jar d'API.
4. **Visuels définitifs** (design de Lyphmeno et de sa compagne).

## Dette technique
- Pas de progrès de déblocage des recettes (`advancement/recipes/...`) : le livre de recettes ne les montre qu'une fois faites. À ajouter avec l'étape 2 ou par génération de données.
