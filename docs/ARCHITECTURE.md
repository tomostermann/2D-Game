# Architecture technique – Hallowed Blades

Ce document décrit l'organisation interne du code et les design patterns utilisés. Les diagrammes
UML détaillés sont dans [`docs/uml/`](uml/README.md) (`uml-final.pdf` regroupe les 5 pages).

## 1. Vue d'ensemble

Le jeu est écrit en Java 17 avec LibGDX. Tout le code est dans le module `core`, le module
`lwjgl3` ne fait que lancer la fenêtre.

Deux règles guident le découpage :

- **La logique est séparée de l'affichage.** Les entités, les menus, le HUD et les overlays ne
  dessinent rien : ils exposent leur état, et des classes `*Renderer` le dessinent
  (`HudRenderer`, `MenuRenderer`, `EntityRenderer`, `BonusChoiceRenderer`, `PauseRenderer`). La
  logique se teste donc sans fenêtre ni OpenGL.
- **Les parties du jeu se parlent par interfaces.** Une entité ne connaît que `GameWorld`, le
  joueur ne connaît que `InputController` et `Skill`, les écrans ne connaissent que
  `GameStateManager`.

## 2. Les packages

| Package | Rôle |
|---|---|
| `engine` | Gestion des écrans (`GameStateManager`, `ScreenType`), constantes (`GameConfig`), chargement des sprites (`GameAssets`) |
| `entities` | Base de tout ce qui vit dans le monde : `Entity`, `GameCharacter`, `Stats`, `StatsDecorator`, effets de statut |
| `entities.player` | `Player`, `Warrior`, `Assassin`, `PlayerClass`, `PlayerFactory` |
| `entities.enemies` | `Enemy` et les monstres (Squelette, Fantôme, Loup, Citrouille, Araignées), `EnemyFactory` |
| `entities.boss` | `Boss`, `PumpkinBoss`, `SpiderBoss` |
| `entities.projectiles` | `Projectile`, `Shuriken`, `CircleShuriken`, `GhostBolt` |
| `ai` | États de l'IA des ennemis : `EnemyState`, `IdleState`, `ChaseState`, `AttackState` |
| `skills` | Compétences : `Skill`, `ChargeSkill`, `WhirlwindSkill`, `ShurikenSkill`, `ShurikenCircleSkill` |
| `bonus` | Bonus de run : `Bonus`, bonus de stats (`StatBonus` et ses sous-classes), bonus spéciaux, `BonusFactory`, `RunState` |
| `input` | Commandes du joueur : `InputController`, clavier/souris, manette, bascule automatique |
| `events` | `EventBus` et événements de jeu (camp vidé, boss tué, mort du joueur...) |
| `world` | Le stage : carte Tiled, camps, porte du boss, création des stages (`StageManager`), résultats de la partie |
| `screens` | Écrans (menu, choix de classe, jeu, options, fin) et overlays (pause, choix de bonus) |
| `ui` | HUD, menus réutilisables, choix et dessin des sprites |
| `settings` | Options du joueur : volumes, difficulté, touches |
| `debug` | Bac à sable pour tester une classe seule (faux monde, faux ennemi) |

## 3. Hiérarchie des classes

```
Entity
├── GameCharacter (implements Damageable)
│   ├── Player ── Warrior, Assassin
│   └── Enemy ── Skeleton, Ghost, Wolf, ExplodingPumpkin, GiantSpider, SmallSpider
│       └── Boss ── PumpkinBoss, SpiderBoss
├── Projectile ── Shuriken, CircleShuriken, GhostBolt
└── Web
```

`GameCharacter` gère ce qui est commun à tous les personnages : PV, stats, équipe, effets de
statut et calcul des dégâts. Les sous-classes ne redéfinissent que leur comportement
(`updateBehavior`) et leurs points d'accroche (`performAttack`, `onDeath`...).

## 4. Les design patterns

### Strategy : les compétences et les contrôles

**Où :** `skills/Skill` (implémenté par les 4 compétences) et `input/InputController`
(implémenté par `KeyboardMouseController`, `GamepadController` et `AutoInputController`).

**Comment :** le `Player` appelle `skill.activate(this)` et `input.getMoveDirection()` sans savoir
quelle compétence il a, ni si les commandes viennent du clavier ou de la manette.

**Pourquoi :** le Guerrier et l'Assassin partagent tout le code de `Player`, seules leurs
compétences changent. Ajouter une compétence ou un appareil, c'est ajouter une classe, sans
toucher au joueur. Les tests utilisent aussi de fausses entrées pour simuler le joueur.

### Factory : la création des objets

**Où :** `PlayerFactory.create(classe, x, y)`, `EnemyFactory.create(type, x, y)` et
`BonusFactory.rollChoices(3, joueur)`.

**Comment :** le reste du code demande « un Guerrier », « un Fantôme » ou « 3 bonus » sans
appeler les constructeurs. `BonusFactory` gère en plus le tirage : 80 % de bonus de stats, 20 % de
bonus spéciaux, sans doublon, et un bonus spécial n'est proposé qu'une fois.

**Pourquoi :** la création est au même endroit. L'écran de choix de classe et la partie créent le
joueur de la même façon, et `StageManager` remplit les camps à partir de simples listes de types.

### Decorator : les stats

**Où :** `entities/Stats`, `StatsDecorator`, les bonus `DamageBonus`, `DefenseBonus`,
`HealthBonus`, `CooldownBonus` (via `StatBonus`) et `world/DifficultyStats`.

**Comment :** un bonus enveloppe les stats actuelles : `new DamageBonus(stats)`. Chaque couche
modifie une valeur puis demande le reste à la couche du dessous, comme des poupées russes.

**Pourquoi :** les bonus s'empilent sans limite pendant la partie, dans n'importe quel ordre, et
les stats de base des classes ne sont jamais modifiées. Le même mécanisme rend les ennemis plus
forts selon le stage et la difficulté choisie dans les options.

### State : l'IA des ennemis

**Où :** `ai/EnemyState`, avec `IdleState`, `ChaseState` et `AttackState`. L'état courant est
gardé par `Enemy`.

**Comment :** à chaque frame, l'ennemi appelle `state.update(this, delta)`. L'état fait agir
l'ennemi puis renvoie l'état suivant :

- `IdleState` : l'ennemi rentre à son camp. S'il voit le joueur, il passe en `ChaseState`.
- `ChaseState` : il court vers le joueur. À portée, il passe en `AttackState`. S'il le perd de vue
  (trop loin, mort ou invisible), il revient en `IdleState`.
- `AttackState` : il attaque. Si le joueur s'éloigne, il repasse en `ChaseState`.

**Pourquoi :** `Enemy` ne contient pas de gros `if / else` : chaque comportement est dans sa
classe et chaque transition est testable seule. Tous les monstres et les boss réutilisent la
même machine à états, ils ne changent que leurs distances et leur attaque. Le diagramme d'états
est la page 4 de l'UML.

## 5. Déroulement d'une partie

1. `HallowedBlades` crée les options et enregistre les écrans dans `GameStateManager`, puis
   affiche le menu principal.
2. Après le choix de la classe, `GameScreen` crée une `RunState` et demande le premier stage à
   `StageManager` : la carte Tiled, 3 camps d'ennemis et le boss.
3. Chaque frame, `GameStage.update` met à jour toutes les entités puis vérifie les camps.
4. Quand un camp est vidé, un `CampClearedEvent` est publié sur l'`EventBus`. Le HUD met à jour son
   compteur, la porte du boss s'ouvre si c'était le dernier camp, et l'overlay de choix de bonus
   s'ouvre (jeu en pause). Le bonus choisi est ajouté au joueur. Cette séquence est la page 5 de
   l'UML.
5. Quand le boss meurt, `BossKilledEvent` lance le stage suivant (le joueur garde ses bonus) ou
   l'écran de victoire. Si le joueur meurt, `PlayerDiedEvent` mène à l'écran de défaite.

## 6. Tests et qualité

- Tests JUnit dans `core/src/test`, lancés par `./gradlew core:check`.
- Couverture mesurée par JaCoCo, avec un minimum de 80 % imposé par le build. Les classes qui ne
  font que dessiner (`*Renderer`, `*Screen`) sont exclues : leur logique est dans des classes
  testées à part.
- Les tests se lancent automatiquement avant chaque `git push` (hook `.githooks/pre-push`).
- Javadoc sur toutes les classes et méthodes publiques : `./gradlew javadoc`.
