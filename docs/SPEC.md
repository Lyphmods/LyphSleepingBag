# Spécification de LyphSleepingBag

Ce que le mod fait, vu du joueur, et ce qui se passe dans les cas limites. Les choix marqués **(proposé)** attendent la validation de Lyphmeno (questions en bas de page) ; le reste est décidé (DECISIONS.md).

_Dernière mise à jour : 2026-12-09._

## 1. Les objets et le bloc

| Élément | Forme | Rôle |
|---|---|---|
| Sac de couchage | 16 objets, un par couleur (`lyph_sleepingbag:<couleur>_sleeping_bag`), pile de 1 comme un lit | Ce que le joueur possède et transporte |
| Sac de couchage déroulé | Un bloc **temporaire** de deux cases (pied et tête, comme un lit), couleur dans l'état du bloc | Existe seulement pendant que son propriétaire dort dedans |

- Le bloc déroulé n'a **pas d'objet** : on ne peut ni l'obtenir, ni le poser à la main, ni le prendre avec la pioche du créatif (clic molette → rien).
- Le bloc déroulé **ne contient pas l'objet** : l'objet reste là où il était (main, inventaire, case du sac à dos) pendant tout le sommeil. Le bloc ne fait donc **jamais rien tomber**, quelle que soit la façon dont il disparaît. C'est ce qui rend impossibles la duplication et la perte (DECISIONS.md).
- Bas et plat (hauteur proposée : 2/16 de bloc), le joueur y est couché plus bas que dans un lit.
- Statistique : celle que le jeu donne par défaut à un `AbstractBedBlock` (pour l'instant). Une statistique propre, « Nuits passées dans un sac de couchage », comme le lit de paille de 26.3 a la sienne, reste possible plus tard.
- Visuels provisoires : couleur unie de la laine correspondante, en attendant le design (STYLE.md du handbook).
- Onglet créatif : « Blocs colorés » à côté des lits **(proposé)**, et « Fonctionnel ».

## 2. Utilisation seul, sans sac à dos
Sac de couchage en main, **clic droit sur le dessus d'un bloc** :
1. le sac se déroule : le pied sur la case au-dessus du bloc visé, la tête dans la direction du regard du joueur ;
2. le joueur se couche aussitôt ;
3. au réveil, le bloc disparaît ; **l'objet n'a jamais quitté la main**, il n'y a donc rien à « rendre ».

Si une condition n'est pas remplie (§3, §6), rien ne se déroule et le joueur voit le message du lit vanilla (ou le nôtre, §6). Accroupi + clic droit sur un bloc avec interaction (coffre, porte…) : l'interaction du bloc passe d'abord, comme pour tout objet.

Écarté (Lyphmeno, 2026-12-09) : poser le sac comme un lit permanent puis cliquer dessus. Il faudrait alors gérer un bloc posé dans le monde (casse, explosion, vol par un autre joueur), ce que la règle « jamais de bloc oublié au sol » cherche justement à éviter.

## 3. Règles du sommeil : celles du lit
Le sommeil passe par le **code vanilla du lit** (`ServerPlayer#startSleepInBed`), donc ces règles sont exactement celles du lit, y compris leurs messages et leurs évolutions futures :
- la **nuit ou par orage** seulement (« Vous ne pouvez dormir que la nuit ou pendant un orage ») ;
- **pas de monstre proche** (même zone que le lit) ;
- compte pour le **pourcentage de joueurs endormis** (`playersSleepingPercentage`) ;
- fait **passer la nuit** (et l'orage) quand assez de joueurs dorment ;
- remet à zéro le **compteur des phantoms** (statistique « temps depuis le dernier repos ») ;
- statistiques et progrès du sommeil vanilla : comptés comme pour un lit.

Seule différence avec un lit : le sac de couchage suit la **règle du lit de paille** de 26.3 (`minecraft:gameplay/straw_bed_rule`), pas celle du lit. Dans le jeu de base, elle est identique pour le sommeil (« quand il fait sombre ») mais **ne définit jamais le point de réapparition** (§4). Un modpack peut la régler par dimension (DECISIONS.md).

## 4. Point de réapparition : jamais
Dormir dans un sac de couchage ne crée aucun point, n'affiche aucun message (« Point de réapparition défini »), et **ne touche pas** au point existant (lit, ancre de réapparition, ou aucun). C'est ce que dit la règle du lit de paille vanilla (`can_set_spawn: never`) dans les trois dimensions du jeu.

## 5. Dimensions
- On ne peut dormir que là où **la règle du lit de paille de la dimension** permet de dormir (attribut d'environnement du jeu).
- **Nether, End, et toute dimension où les lits explosent** : refus simple, **sans explosion**. Message : « Vous ne pouvez pas dormir ici » (le nôtre, traduit), en barre d'action.
- Dimension d'un autre mod : sa règle du lit de paille s'applique, sans explosion.

## 6. Où on peut le dérouler
Refus, avec un message en barre d'action, si :
- **Place insuffisante** : les deux cases (pied et tête) doivent être vides ou remplaçables (herbe haute, fleurs, neige fine…). Ce qui est remplacé est perdu, comme quand on pose un lit. « Pas assez de place ici ».
- **Pas de sol** : les deux cases doivent reposer sur un dessus de bloc plein. « Il faut un sol plat ».
- **Eau, lave, tout fluide** dans une des deux cases (y compris un bloc immergé) : refus. Pas de sac de couchage immergé. « Impossible de dormir dans l'eau ».
- **Plafond** : la même vérification que le lit vanilla (pas d'étouffement au-dessus).
- **Le joueur n'est pas au sol** : en l'air, en train de nager, de planer en élytres, ou sur une monture/un véhicule → refus. « Il faut être au sol ».
- **Déjà couché** (dans un lit ou un autre sac de couchage) : rien ne se passe.

## 7. Réveil et réenroulement
Le bloc disparaît **dès** le réveil de son propriétaire (comme le lit de paille, qui se détruit quand on le quitte), et au plus tard au tick suivant, quelle qu'en soit la cause :
- **le matin** (nuit passée) ;
- bouton **« Quitter le lit »** ;
- **dégâts** (le jeu réveille un dormeur blessé) ;
- **mort** pendant le sommeil (les objets tombent comme d'habitude, sac de couchage compris ; le bloc disparaît sans rien laisser) ;
- **déconnexion** ;
- **téléportation** ou changement de dimension (commande, autre mod) ;
- tout autre mod qui réveille le joueur.

**Bloc orphelin** (crash du serveur, chunk déchargé pendant le sommeil, mod qui déplace le bloc) : chaque bloc déroulé vérifie à chaque tick que son propriétaire est en ligne, dort, et dort **à cet endroit** ; sinon il disparaît. Au redémarrage après un crash, il disparaît dès que son chunk est chargé.

## 8. Multijoueur
- **Personne d'autre ne peut s'y coucher** : clic droit d'un autre joueur sur un sac de couchage déroulé → rien (message proposé : « Ce sac de couchage est occupé », comme un lit occupé).
- Deux joueurs peuvent dormir côte à côte, chacun dans le sien, sur des cases différentes.
- Le propriétaire est identifié par son UUID, enregistré dans le bloc ; le bloc ne connaît rien d'autre de lui.
- Toutes les règles sont appliquées par le serveur. Un client sans le mod ne peut pas rejoindre (contenu enregistré).

## 9. Le sac déroulé face au monde
Le bloc ne vit que pendant le sommeil, mais un autre joueur ou le monde peut le toucher :
- **Incassable par les autres joueurs** (Lyphmeno, 2026-12-09) en survie et en aventure, pour protéger le sommeil contre les farces. Un joueur en créatif peut le casser (nettoyage par un administrateur) : le dormeur se réveille, rien ne tombe.
- **Explosion** : le bloc est détruit, le dormeur se réveille, rien ne tombe.
- **Piston** : le bloc est détruit (comme un lit), même effet.
- **Eau ou lave qui coule dessus** : emporté (tag `minecraft:washed_away_by_fluids`, comme le lit de paille), même effet. Pas inflammable.
- **Entonnoirs, comparateurs, redstone** : aucun effet.
- Ne compte jamais comme un lit pour les villageois (pas de point d'intérêt), et n'est pas dans le tag `#minecraft:beds`.

## 10. Couleurs et recettes
- 16 couleurs, celles de la laine et des lits.
- **Recette** (Lyphmeno, 2026-12-09) : **3 laines de la même couleur en ligne** → 1 sac de couchage de cette couleur. Pas de conflit vanilla (le tapis demande 2 laines, le lit 3 laines au-dessus de 3 planches).
- **Teinture** : sac de couchage d'une autre couleur + colorant → sac de cette couleur (sans forme), exactement comme les lits (le nom donné à l'enclume est perdu, comme pour un lit).
- Tag d'objet `lyph_sleepingbag:sleeping_bags` : les 16 sacs (filtre de la case de LyphBackpack, modpacks).

## 11. API publique (pour LyphBackpack)
Package `io.github.lyphmods.sleepingbag.api`, **stable** : n'importe quel mod l'utilise sans dépendre de LyphSleepingBag à l'exécution, en vérifiant d'abord que le mod est chargé (`FabricLoader.isModLoaded` / `ModList.isLoaded("lyph_sleepingbag")`) puis en n'appelant l'API que depuis une classe chargée à ce moment-là (`compat/`).

Ce que LyphBackpack attend (son SPEC.md §5 : case dédiée, rendu sur le sac, touche pour dormir qui délègue, réenroulement sur le sac) et que l'API offre :

| Besoin | API (proposée, noms définitifs à l'étape 3) |
|---|---|
| Savoir si un objet est un sac de couchage (filtre de la case dédiée) | `SleepingBags.isSleepingBag(ItemStack)` |
| Connaître sa couleur (rendu sur le sac) | `SleepingBags.color(ItemStack) → Optional<DyeColor>` |
| Dérouler et dormir ici avec ce sac de couchage (touche) | `SleepingBags.trySleep(ServerPlayer, ItemStack) → SleepResult` |
| Savoir si un joueur dort dans un sac de couchage (cacher le rouleau sur le sac pendant le sommeil), côté serveur **et client** | `SleepingBags.isInSleepingBag(Player)` |
| Réenrouler, réveiller le joueur (si le sac à dos est retiré, par exemple) | `SleepingBags.rollUp(ServerPlayer)` |

- `trySleep` applique **toutes** les règles des §3 à §6 : place devant le joueur, dans la direction de son regard, à ses pieds. L'objet reste où l'appelant le garde (la case du sac à dos) ; le sac de couchage « revient sur le sac » au réveil sans que LyphBackpack ait rien à faire.
- `SleepResult` : succès, ou la raison du refus (dans l'ordre du §6, puis celles du lit), avec le message à afficher ; `trySleep` affiche lui-même le message, l'appelant n'a qu'à ignorer le résultat s'il n'en a pas besoin.
- `isInSleepingBag` côté client lit la position de sommeil du joueur (synchronisée par le jeu) et le bloc qui s'y trouve : pas de réseau en plus.
- Seuls des types de Minecraft stables et de l'API sont exposés (`ItemStack`, `ServerPlayer`, `Player`, `DyeColor`, `Component`). Une signature publique ne change pas sans version majeure (CLAUDE.md).
- Distribution de l'API pour la compilation de LyphBackpack : à décider avant son étape 5 (DECISIONS.md, « Ouvert »).

## 12. Hors périmètre (pour l'instant)
Point de réapparition optionnel (règle de jeu), soins ou effets pendant le sommeil, sac de couchage pour deux, dormir le jour (sieste) : rien de tout cela sans décision explicite.

## Questions ouvertes (Lyphmeno)
Répondues le 2026-12-09 (DECISIONS.md) : utilisation seul, recette, casse par les autres. Reste :
1. Licence du mod.
