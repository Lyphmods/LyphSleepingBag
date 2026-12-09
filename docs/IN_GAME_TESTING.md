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
- Limite connue : les recettes n'apparaissent dans le livre de recettes qu'après avoir été faites une fois (pas encore de déblocage, ROADMAP « Dette technique »).

## Étape 2 — Dormir (2026-12-09)
Monde de test en survie, la nuit (`/time set night`). À faire sur les deux loaders ; la plupart des points se voient seul, ceux marqués **(2 joueurs)** demandent un second client (`./gradlew :fabric:runClient` deux fois, ou un ami sur le serveur `runServer`).

**Dormir**
- Sac en main, clic droit sur le dessus d'un bloc : le sac se déroule devant soi (pied sur la case visée, tête dans la direction du regard, oreiller blanc côté tête) et on se couche. L'objet reste dans la main.
- La nuit passe ; au matin le sac a disparu, rien au sol, l'objet toujours en main.
- **Point de réapparition** : dormir d'abord dans un vrai lit, puis aller loin et dormir dans le sac ; aucun message « Point de réapparition défini » ; `/kill` → on réapparaît au lit. Sans lit : réapparition au point du monde.
- Bouton « Quitter le lit » : le sac disparaît aussitôt.
- Se faire frapper pendant le sommeil (zombie, ou `/damage @s 1`) : réveil, le sac disparaît.
- Mort pendant le sommeil (`/kill`) : le sac de couchage tombe avec l'inventaire, le bloc disparaît, rien en double.
- Déconnexion pendant le sommeil, puis reconnexion : pas de sac au sol, l'objet toujours là.

**Refus (message en haut de la barre d'action)**
- Le jour : « Vous ne pouvez dormir que la nuit ou durant les orages ». Par orage en journée (`/weather thunder`) : on dort.
- Monstre proche : le message vanilla des monstres.
- Dans le Nether et l'End : « Vous ne pouvez pas dormir ici », **aucune explosion**.
- Dans l'eau ou en posant sur une case d'eau : « Impossible de dormir dans l'eau ».
- Mur ou bloc devant soi à la place de la tête : « Pas assez de place ici ». Herbe haute ou neige fine : remplacées, on dort.
- Bord du vide, demi-dalle ou barrière sous une des deux cases : « Il faut un sol plat ».
- En sautant, sur un bateau, en élytres : « Il faut être au sol ».
- Bloc d'un mètre de haut sous un plafond bas : le message vanilla « Ce lit est obstrué ».

**Le monde autour**
- **(2 joueurs)** Le second joueur clique sur le sac déroulé : « Ce lit est occupé ». Il essaie de le casser en survie : impossible. En créatif : il casse, le dormeur se réveille, rien ne tombe.
- **(2 joueurs)** Les deux joueurs dorment dans leur sac, ou un dans un lit et l'autre dans un sac : la nuit passe (pourcentage par défaut 100 %).
- TNT à côté du sac pendant le sommeil (`/summon tnt`, en créatif pour le placer) : le sac disparaît, le dormeur se réveille, rien ne tombe.
- Eau versée à côté du sac : il est emporté, le dormeur se réveille.
- Phantoms : rester éveillé 3 nuits (`/time add 72000` répété), dormir une nuit dans le sac, puis plus de phantoms la nuit suivante.

**Limites connues**
- Visuels provisoires : un matelas plat en laine de la couleur, avec un oreiller blanc.
- La statistique comptée est celle que le jeu donne par défaut à ce type de lit (à voir dans les statistiques : laquelle).

## Étape 3 — API publique (2026-12-09)
Rien de visible seul : elle se teste avec LyphBackpack à son étape 5 (touche « dormir » depuis le sac à dos, rouleau caché pendant le sommeil, réenroulement si le sac à dos est retiré). Les règles appliquées sont celles de l'étape 2.
