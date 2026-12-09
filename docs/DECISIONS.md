# Décisions

Une entrée par décision : date, titre, ce qui est décidé, pourquoi, ce qui a été écarté. Ce qui est décidé ici ne change pas sans accord explicite de Lyphmeno. Les décisions communes à tous les mods sont dans Lyphmods/handbook.

## 2026-12-09 — Fabric + NeoForge, Minecraft 26.3, Java 25
Règle commune Lyph (handbook, ENGINEERING.md) : deux loaders dès le départ, organisation multiloader (Fabric Loom, ModDevGradle), sans Architectury. Configuration Gradle reprise de LyphBackpack (template/README.md du handbook), mêmes versions épinglées.
Version : 26.3, la dernière disponible sur les deux loaders ; portage vers 26.4 dès que NeoForge le publie (PORTING.md).

## 2026-12-09 — Organisation des modules
Même organisation que LyphBackpack (son DECISIONS.md, 2026-12-08) : `common/` compilé contre Minecraft vanilla (NeoForm) et inclus dans le jar de chaque loader ; `core` est un package vérifié par `CoreIsolationTest` ; séparation client par package (`client/`).

## 2026-12-09 — Identifiants
Mod ID `lyph_sleepingbag`, package `io.github.lyphmods.sleepingbag` (BRAND.md : `lyph_<nom>`, le nom en un mot comme dans le nom du mod). Objets `lyph_sleepingbag:<couleur>_sleeping_bag`, sur le modèle des lits (`minecraft:<couleur>_bed`). À ne plus changer après la première sortie.

## 2026-12-09 — Comportement de base (demande de Lyphmeno)
- Un objet sac de couchage en 16 couleurs, comme les lits.
- Mêmes règles qu'un lit : la nuit ou par orage, pas de monstre proche, compte pour le pourcentage de joueurs endormis, fait passer la nuit, remet à zéro le compteur des phantoms.
- **Jamais de point de réapparition** : ni nouveau point, ni message, et le point existant n'est pas touché.
- Nether, End et dimensions où les lits explosent : refus simple, sans explosion.
- Au réveil (matin, « Quitter le lit », dégâts, déconnexion), il se réenroule : pas de bloc oublié au sol. Un sac déroulé sans dormeur (après un crash) disparaît.
- Personne d'autre ne peut se coucher dans le sac de couchage d'un joueur.
- Une API publique et stable pour LyphBackpack (dérouler et dormir avec ce sac de couchage, couleur, réenroulement), utilisable sans dépendance à l'exécution.
- Visuels provisoires ; le design viendra plus tard (Lyphmeno et sa compagne).

## 2026-12-09 — Le sommeil passe par le code vanilla du lit
Depuis 26.x, le jeu a une classe `AbstractBedBlock` et `ServerPlayer#startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)` reçoit la règle de lit en paramètre (vérifié dans les patchs NeoForge 26.3.x et les mixins de Fabric API 26.3). Le bloc déroulé hérite d'`AbstractBedBlock`, et on appelle `startSleepInBed` avec une `BedRule` dérivée de celle de la dimension : « peut dormir » repris tel quel, « peut définir le point » forcé à non, « explose » forcé à non.
Pourquoi : toutes les règles du lit (heure, orage, monstres, plafond, pourcentage, phantoms, statistiques, progrès) restent exactement celles du jeu, sur les deux loaders, **sans mixin ni événement de loader**, et suivent les versions futures. Les événements des loaders (`EntitySleepEvents` de Fabric, `CanPlayerSleepEvent` de NeoForge) restent appliqués comme pour un lit, donc les autres mods qui modifient le sommeil fonctionnent aussi avec le sac de couchage.
Écarté : réécrire les vérifications du lit (divergence à chaque version) ; dormir sans bloc (le jeu vérifie à chaque tick qu'un lit existe à la position de sommeil) ; interdire le point de réapparition par les événements des loaders (deux implémentations au lieu d'une règle).

## 2026-12-09 — L'objet ne quitte jamais l'inventaire
Le bloc déroulé est temporaire et ne contient pas l'objet : il ne garde que la couleur (état du bloc) et l'UUID du propriétaire. L'objet reste dans la main, l'inventaire ou la case du sac à dos pendant le sommeil.
Pourquoi : aucune duplication ni perte possible, quoi qu'il arrive au bloc (casse, explosion, crash) ; rien à « rendre » au réveil ; LyphBackpack n'a rien à gérer pour que le sac de couchage revienne sur le sac.
Écarté : stocker l'objet dans le bloc et le rendre au réveil (cas de perte à la déconnexion, au crash, à la mort, inventaire plein).

## 2026-12-09 — Réponses de Lyphmeno aux questions de la spécification
- **Utilisation seul** : déroulé depuis la main (clic droit sur le sol) ; l'objet ne quitte jamais l'inventaire (entrée précédente). Écarté : le poser comme un lit permanent.
- **Recette** : 3 laines de la même couleur en ligne. Teinture comme les lits.
- **Casse** : le sac déroulé est incassable par les autres joueurs (sauf en créatif) ; explosions et pistons le détruisent toujours, ce qui réveille le dormeur sans rien faire tomber.

## 2026-12-09 — La règle du lit de paille de 26.3
Minecraft 26.3 ajoute un lit de paille, qui a sa propre règle d'environnement par dimension, `minecraft:gameplay/straw_bed_rule` : dans l'Overworld, sommeil quand il fait sombre, **point de réapparition jamais**, détruit quand on le quitte ; dans le Nether et l'End, pas de sommeil, sans explosion (vérifié dans les données 26.3, dépôt misode/mcmeta). C'est exactement le sac de couchage : `SleepingBagBlock` déclare cette règle (`getBedEnvironmentAttribute`) au lieu de construire la sienne.
Pourquoi : aucune règle à maintenir, aucun événement de loader, et un modpack qui règle le lit de paille règle le sac de couchage du même coup. Le réenroulement passe par `destroyOnLeave` du jeu ; l'entité de bloc le rattrape si une règle d'un modpack ne détruit pas au départ.
Écarté : créer notre propre attribut d'environnement (il faudrait des valeurs pour chaque dimension, y compris celles des autres mods).

## 2026-12-09 — Démarrage d'un serveur dans la CI
La CI démarre un serveur dédié sur chaque loader (`.github/smoke-server.sh`) et échoue si le serveur n'atteint pas « Done » ou si son journal signale une erreur qui nous concerne. Pourquoi : la compilation ne voit pas les erreurs d'enregistrement, d'états de blocs, ni de recettes et tags JSON ; une session cloud ne peut pas lancer le jeu. Proposé au template du handbook.

## 2026-12-09 — Forme de l'API publique (version 1)
Une seule classe de méthodes statiques, `SleepingBags`, et une énumération `SleepResult` (API.md). Le refus est déjà expliqué au joueur par `trySleep` : l'appelant n'a pas de message à gérer, d'où une énumération plutôt qu'un objet riche. `MOD_ID` et `API_VERSION` sont des constantes pour que l'appelant puisse vérifier la présence et la version. Le build produit un jar `api` (classes et sources du package `api` seulement) contre lequel un autre mod compile en `compileOnly`.
Écarté : une interface obtenue par un registre de services (plus lourd, sans gain tant qu'il n'y a qu'une implémentation) ; un `SleepResult` avec le message (l'appelant n'en a pas besoin).

## Ouvert
- Comment le jar `api` arrive dans LyphBackpack (à décider à son étape 5) : copie dans `libs/`, version GitHub, ou Maven de Modrinth une fois publié.
- Licence du mod (provisoirement « All Rights Reserved », comme LyphBackpack).
