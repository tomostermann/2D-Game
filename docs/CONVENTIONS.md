# Conventions – Hallowed Blades

À lire avant de coder. Ce fichier fixe ce qui est commun à Tom et Arthur.

## 1. Git

- `main` : toujours jouable. On n'y touche qu'en mergeant `dev` quand c'est stable (avant le 14/10 et le 25/10).
- `dev` : intégration. Toutes les features y arrivent.
- `feat/<nom-court>` : une branche par carte Trello, créée depuis `dev` (ex. `feat/player-movement`, `feat/skeleton`).
- Branches courtes (1 à 2 jours). Avant d'ouvrir la PR : `git pull origin dev` dans ta branche et régler les conflits chez toi.
- PR vers `dev`, relue par l'autre.
- Commits sur une ligne : `feat(player): ...`, `fix(camp): ...`, `test(bonus): ...`, `docs: ...`.

## 2. Le socle commun (ne pas modifier sans prévenir l'autre)

| Fichier | Rôle | Pattern |
|---|---|---|
| `entities/Entity` | position (centre), hitbox, `update`, suppression | — |
| `entities/GameCharacter` | PV, stats, équipe, effets, dégâts | Template Method |
| `entities/Damageable` | prendre des dégâts / soigner | — |
| `entities/Stats`, `BaseStats`, `StatsDecorator` | stats de base et bonus de stats | Decorator |
| `entities/effects/StatusEffect(Type)` | ralentissement, défense réduite, bouclier, invisibilité | — |
| `entities/Team` | joueur / ennemis | — |
| `entities/player/Player`, `PlayerClass` | base du Guerrier et de l'Assassin | — |
| `entities/enemies/Enemy` | base des monstres et boss | — |
| `entities/projectiles/Projectile` | fantômes, shurikens | — |
| `skills/Skill` | compétences | Strategy |
| `input/InputController`, `GameAction` | clavier/souris ou manette | Strategy |
| `events/*` | `EventBus` + événements | Observer |
| `bonus/Bonus`, `BonusRarity`, `BonusFactory`, `RunState` | bonus de run | Factory |
| `world/GameWorld` | ce qu'une entité peut demander au monde | — |
| `engine/GameStateManager`, `ScreenType`, `GameConfig` | écrans et constantes | State |
| `settings/*` | options | — |
| `debug/Dummy*` | faux joueur, faux ennemi, faux monde pour tester seul | — |

Ajouter quelque chose (un nouvel événement, une méthode `default`) ne casse rien : on prévient juste. Renommer ou changer une signature existante : on en parle avant.

## 3. Règles de code

- **Logique ≠ affichage.** Les entités n'ont pas de `render` ni de `Texture`. Le dessin est fait dans des classes à part (écran, HUD). Résultat : tout est testable sans fenêtre.
- **Unités.** 1 unité monde = 1 pixel du sprite d'origine (tuiles et personnages en 16 × 16). Écran virtuel 320 × 180 (`GameConfig`). Vitesses en unités/seconde, durées en secondes.
- **Position = centre** de l'entité. `getBounds()` donne la hitbox.
- **`update(float delta)`** pour toute logique. Jamais de logique dans `render`.
- **Dégâts :** toujours `attaquant.dealDamage(cible, degats)`, jamais `cible.takeDamage` directement (sinon les bonus ne s'appliquent pas). Un projectile appelle `owner.dealDamage(...)`.
- **Supprimer une entité :** `markForRemoval()`, le monde la retire en fin de frame.
- **Inputs :** on demande `input.isJustPressed(GameAction.ATTACK)`, jamais une touche directement.
- **Options :** on lit `settings.getX()` au moment où on en a besoin, sans copier la valeur (changement en direct).
- **Événements :** qui s'abonne se désabonne dans son `dispose()`.
- **Pause et choix de bonus** sont des overlays par-dessus `GameScreen`, pas des écrans (sinon la partie est perdue).
- **Nommage :** code, noms et Javadoc en anglais. `getX()` / `isX()`, constantes en `UPPER_SNAKE_CASE`, une classe par fichier.
- **Javadoc** sur tout ce qui est public ou protected.
- **Tests :** `./gradlew core:test`, rapport de couverture dans `core/build/reports/jacoco/test/html/index.html`.

## 4. Qui possède quoi

- **Tom** : `input/*Controller`, `entities/player/Warrior|Assassin`, `skills/*Skill`, `bonus/StatBonus` + `BonusFactory.rollChoices`, `ui/Hud`, `screens/MainMenu|ClassSelect|End`, `BonusChoiceOverlay`, `PauseOverlay`.
- **Arthur** : `world/*` (sauf `GameWorld`), `ai/*`, `entities/enemies/*`, `entities/boss/*`, `bonus/LifeSteal|Execution|SecondChance`, `screens/GameScreen|OptionsScreen`, `engine/GameStateManager` (enregistrement des écrans).
- **À deux** : tout le socle (section 2), les tests, la Javadoc.

## 5. Comment les deux moitiés se parlent

- Une attaque du joueur : `world.findTargetsInRadius(...)` ou `findTargetsInArea(..., Team.ENEMY)`, puis `dealDamage` sur chaque cible.
- Le déplacement du joueur : `world.collidesWithMap(getBoundsAt(nx, y))`, puis pareil sur Y.
- Fin d'un camp : Arthur publie `CampClearedEvent`, Tom ouvre l'overlay de bonus.
- Mort du joueur : `Player` publie `PlayerDiedEvent`, Arthur gère le game over.
- Boss tué : Arthur publie `BossKilledEvent`, stage suivant ou écran de victoire.
- Le Loup : Tom publie `PlayerAttackedEvent` à chaque attaque, le Loup l'écoute.
- Les effets : shurikens et toiles font `cible.applyEffect(new StatusEffect(SLOW, 0.5f, 1f))`.
- Seconde chance, Vol de vie, Exécution : ce sont des `Bonus` qui redéfinissent `onLethalDamage`, `onDamageDealt`, `modifyOutgoingDamage`. `Player` les appelle tout seul.

## 6. Assets

- Pack de base : **Ninja Adventure** (CC0). On reste dans ce style pour que tout soit cohérent.
- Personnages : un seul atlas, `assets/sprites/characters.atlas`, chargé par `GameAssets`. Régions nommées `<perso>-<anim>-<direction>` (ex. `warrior-walk-down`, 4 images), `idle` et `attack` (1 image par direction), `dead` (sans direction). `Direction.fromVector(facing)` donne la direction à afficher.
- Ajouter un perso : une ligne dans `CHARACTERS` de `tools/pack_characters.py`, puis relancer le script.
- Tilesets Tiled (16 × 16) : `assets/maps/tilesets/` (`floor`, `floor-detail`, `nature`, `element`, `village-abandoned`), chacun avec son `.tsx`.
- Le zip du pack n'est pas versionné (`*.zip` dans `.gitignore`).

