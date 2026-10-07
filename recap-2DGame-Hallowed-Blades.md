# Récap projet – 2D Game « Hallowed Blades »

## Contexte
- Projet EPITECH **2D Game** : faire un jeu 2D en **Java** en respectant la **POO**. La conception est évaluée plus que le nombre de features.
- Attendus du sujet : GDD, diagrammes UML qui montrent les design patterns, tests + couverture **JaCoCo**, **Javadoc** complète, README, soutenance avec démo jouable.
- Le jury vérifie : une partie complète, victoire et défaite déclenchées exprès (mode debug), une option changée en direct, une classe prise au hasard expliquée, les tests lancés devant lui, le GDD confronté à la démo.
- Binôme : **Tom Ostermann** et **Arthur Fabbri**.
- Lib graphique : **LibGDX** (projet généré avec gdx-liftoff, modules `core` et `lwjgl3`, Gradle).

## Dates clés
- 28/09 : début du projet
- **14/10 : mid-term défense** (le jeu doit déjà être bien avancé)
- **25/10 : rendu final**

## Liens et fichiers
- GDD en ligne (version de référence) : https://claude.ai/code/artifact/d5e60060-f1a8-4c8d-a0bb-dd5e3a988c88
- GDD exporté dans le repo : `docs/GDD-Hallowed-Blades.pdf`
- Diagrammes UML à mettre dans : `docs/uml/`
- Trello : https://trello.com/b/bz9zM70b/2dgame-hallowed-blades (connecteur Trello OK, espace « Projet 2DGame »)
- Dossier local : `~/EPITECH/BACH-2-ANNEE/2D-Game`

## Le jeu (résumé du GDD)
- **Roguelike d'action 2D vue de dessus**, thème Halloween, style chibi. Fausse 3D seulement en bonus.
- **2 classes** au choix (une par partie) :
  - **Guerrier** (mêlée, PV élevés, dégâts moyens) : Charge (+50 % vitesse 2 s, 150 % dégâts à l'impact, recharge 3 s) ; Tournoiement (dégâts de zone 2 s + bouclier = 125 % défense, recharge 5 s).
  - **Assassin** (mêlée, rapide, fragile, gros dégâts) : 3 shurikens boomerang (ralentissement 1 s, défense réduite 3 s, recharge 3 s) ; cercle de shurikens (ralentit, invisibilité dans la zone, se referme à l'attaque, recharge 7 s).
- Stats communes : PV, dégâts, défense, vitesse de déplacement, vitesse d'attaque, temps de recharge des compétences.
- **2 stages**, chacun : petite map ouverte faite à la main, 2 à 3 camps (3 à 5 monstres), arène du boss fermée par un portail qui s'ouvre quand tous les camps sont vaincus.
- **Monstres** : Squelette (fonce, contact), Fantôme (distance, projectiles), Loup (saute quand le joueur attaque, mord), Citrouille explosive (lente, explose en zone). Pas de pathfinding.
- **Boss** : stage 1 Citrouille géante (2 phases, phase 2 sous 50 % PV) ; stage 2 Araignée géante (toiles qui ralentissent, petite araignée explosive toutes les 5 s).
- **Bonus de run** après chaque camp, 1 parmi 3 : 80 % stats (+15 % dégâts / défense / PV / accélération des compétences, soin instantané 25 %) ; 20 % spéciaux (Vol de vie 5 %, Exécution +50 % sous 20 % PV, Seconde chance retour à 30 % PV, une fois par partie).
- **Fin** : boss tué = stage suivant (bonus gardés) ; dernier boss = victoire ; PV à 0 = game over, retour au stage 1 sans bonus. Mode debug (tuer le boss / mourir).
- **Contrôles** : ZQSD + souris, clic gauche attaque, A/E compétences, Échap pause. Manette Xbox (obligatoire) : stick gauche bouger, stick droit viser, RT attaque, LB/RB compétences, Menu pause, A valider / B retour.
- Options : volume, mode de contrôle (clavier/souris ou manette), touches, difficulté.
- Hors périmètre : fausse 3D, pathfinding, multijoueur, PNJ/quêtes, stage 3, héros en plus, critiques, sauvegarde en cours de partie. Les assets (sprites faits main ou packs libres) restent à décider.

## Conception OOP prévue (cartes Trello)
- Hiérarchie : `Entity` → `Character` → `Player` (`Warrior`, `Assassin`) / `Enemy` (`Monster`, `Boss`).
- Interfaces partagées : `Damageable`, `Stats`, `InputController` (`KeyboardMouseController`, `GamepadController`), `Skill`, `Bonus`, bus d'événements.
- Patterns : Strategy (compétences), State (IA, phases du boss, écrans), Factory (ennemis, bonus ; idée d'Abstract Factory par stage `StageFactory`), Decorator (modificateurs de stats), Observer (`CampCleared`, `PlayerDied`, `BossKilled`).
- Règle d'architecture : logique séparée de l'affichage pour être testable sans fenêtre.

## Organisation (Trello)
- Colonnes = sprints, étiquettes = avancement (🔵 À faire, 🟡 En cours, 🟠 En revue, 🟢 Terminé, 🔴 Bloqué, 🟣 Bonus), membres = qui fait quoi, date limite 18 h sur chaque carte.
- **Sprint 0** (28/09 → 06/10) : GDD validé ✅
- **Sprint 1** (07/10 → 13/10, prêt pour la mid-term) : setup, UML v1, assets, boucle de jeu, inputs, déplacement, map + collisions, caméra, attaque, stats, IA de base, Squelette + Fantôme.
- **Sprint 2** (14/10 → 19/10, une run complète) : compétences, Loup + Citrouille, camps, bonus, écran de bonus, HUD, portail, boss Citrouille, enchaînement des stages, mort / victoire / debug, tests.
- **Sprint 3** (20/10 → 25/10, finitions et rendu) : boss Araignée, menus, choix de classe, pause, options, fin de partie, manette, sons (bonus), Javadoc, UML final, équilibrage, build, soutenance.

### Répartition
- **Tom – joueur, bonus, interface** : assets, inputs (clavier + manette), déplacement, attaque, les 4 compétences, système de bonus, écran de bonus, HUD, menu, choix de classe, pause, fin de partie, UML final.
- **Arthur – monde, ennemis, déroulement** : setup, boucle de jeu, map, caméra, stats, IA, tous les monstres, camps, bonus spéciaux, portail, boss, stages, mort / victoire / debug, options, sons, équilibrage, build.
- **À deux** : UML v1 (à faire ensemble en premier pour fixer les interfaces partagées), tests, Javadoc, soutenance.
- Règle : chacun code derrière les interfaces partagées avec des classes bidon en attendant le code de l'autre ; on ne modifie pas une interface partagée sans prévenir.

## Comment m'aider (préférences de Tom)
- Échanges en français, informels et concis.
- Pour le **code** : Tom écrit tout lui-même, guidage par questions plutôt que réponses toutes faites (sauf s'il est bloqué).
- Pour l'**organisation / le projet** : réponses directes.
- **Ne jamais toucher à git** (aucune commande, aucun commit). Messages de commit sur une ligne, branches `feat/…`, aucune mention d'IA dans les commits.
