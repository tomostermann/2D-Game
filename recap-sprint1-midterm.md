# Hallowed Blades – Récap Sprint 1 et préparation de la mid-term (14/10)

*Mis à jour le 13/10, d'après le Trello et le code de `dev`.*

## 1. Où on en est

**Sprint 1 terminé : les 12 cartes sont en Done.** `./gradlew core:test` → **64 tests, tous verts** (56 de Tom + 8 d'Arthur).

| Carte | Qui | État |
|---|---|---|
| M0 · 01 – GDD (Sprint 0) | les deux | 🟢 Done |
| M0 · 03 – Setup du projet LibGDX | Arthur | 🟢 Done |
| M0 · 02 – Diagramme de classes UML v1 | Arthur + Tom | 🟢 Done |
| M0 · 04 – Direction artistique et assets | Tom | 🟢 Done |
| M1 · 05 – Boucle de jeu et delta time | Arthur | 🟢 Done |
| M1 · 06 – Inputs clavier/souris | Tom | 🟢 Done |
| M1 · 07 – Déplacement du joueur | Tom | 🟢 Done |
| M1 · 08 – Tilemap du stage 1 + collisions | Arthur | 🟢 Done |
| M1 · 09 – Caméra qui suit le joueur | Arthur | 🟢 Done |
| M1 · 10 – Attaque de base + hitbox | Tom | 🟢 Done |
| M2 · 11 – Système de stats | Tom | 🟢 Done |
| M2 · 16 – IA ennemie (machine à états) | Arthur | 🟢 Done |
| M2 · 17 – Squelette + Fantôme | Arthur | 🟢 Done |

**Hors carte :** la sandbox (`./gradlew sandbox`), une fenêtre de test séparée du jeu.

**Sprint 2 (tout en To Do, du 15 au 19/10) :**
- **Tom :** M2·12 Charge, M2·13 Tournoiement, M2·14 Shurikens boomerang, M2·15 Cercle de shurikens, M4·30 HUD, M3·20 Bonus de run, M3·22 Écran de choix de bonus.
- **Arthur :** M2·18 Loup + Citrouille explosive, M2·19 Camps, M3·21 Bonus spéciaux, M3·23 Portail du boss, M3·24 Boss Citrouille géante, M3·26 Enchaînement des stages, M3·27 Mort, victoire et mode debug.
- **Les deux :** M5·36 Couverture JaCoCo.

---

## 2. Ce qui a été fait, feature par feature

### Partie de Tom

**Socle commun (`feat/core-contracts`).** Les classes et interfaces partagées, posées avant tout le reste pour éviter les conflits :
- Entités : `Entity` → `GameCharacter` → `Player` / `Enemy`, plus `Damageable`, `Team` et `Projectile`.
- Stats : `Stats`, `BaseStats` et `StatsDecorator`.
- Effets temporaires : `StatusEffect` et `StatusEffectType` (ralentissement, défense réduite, bouclier, invisibilité).
- Inputs (`InputController`, `GameAction`), compétences (`Skill`), bonus (`Bonus`, `BonusRarity`, `BonusFactory`, `RunState`).
- Événements : `EventBus`, `EventListener` et 4 événements (`CampCleared`, `PlayerDied`, `BossKilled`, `PlayerAttacked`).
- Monde : `GameWorld`. Moteur : `GameStateManager`, `ScreenType`, `GameConfig`, `Settings`.
- Classes bidon pour tester sans l'autre : `DummyWorld`, `DummyPlayer`, `DummyEnemy`.
- JUnit 5 + JaCoCo, et `docs/CONVENTIONS.md`.

**Inputs – M1·06.** `KeyboardMouseController` lit clavier et souris une fois par frame et garde l'état précédent, ce qui donne « pressé » et « vient d'être pressé ». Les touches viennent de `Settings`, la diagonale est normalisée et la souris est convertie en coordonnées monde par le `Viewport`. 9 tests (`FakeInput`).

**Déplacement – M1·07.** Le joueur regarde la souris et avance à la vitesse de ses stats. Les collisions testent X puis Y séparément, donc il glisse le long des murs. `Warrior` (150 PV, 12 dégâts, 30 défense, vitesse 70) et `Assassin` (90 PV, 18 dégâts, 10 défense, vitesse 90), créés par `PlayerFactory`. 8 tests.

**Assets – M0·04.** Pack Ninja Adventure (CC0). Jeu en 16 × 16 sur un écran virtuel de 320 × 180. Un atlas unique (guerrier, assassin, squelette, fantôme ; repos, marche, attaque, mort ; 4 directions), 5 tilesets Tiled, `GameAssets`, `Direction` et `tools/pack_characters.py`. 8 tests.

**Attaque de base – M1·10.** Zone carrée devant le joueur dans la direction visée, qui touche **une seule cible**, la plus proche. Cooldown = `1 / vitesse d'attaque` ; maintenir le clic attaque en continu. Publie `PlayerAttackedEvent`. 9 tests.

**Stats – M2·11.** `BaseStats`, `StatsDecorator`, la formule de défense et les effets temporaires dans `GameCharacter`. 13 tests (`StatsTest` + `GameCharacterTest`).

**UML v1 – M0·02.** `docs/uml/` : 3 diagrammes (entités, joueur, systèmes) en PNG, PDF et PlantUML. Chaque pattern est nommé dans une note jaune ; ce qui n'est pas encore codé est en gris.

**Sandbox.** Une arène avec le joueur, 4 mannequins, les hitboxes, la zone d'attaque, les barres de vie et les infos en direct. Tab change de classe, R remet les mannequins, F3 active le debug, Échap quitte.

### Partie d'Arthur

**Setup – M0·03.** Projet LibGDX (`core` + `lwjgl3`), Gradle, et les fichiers vides de toutes les classes prévues (boss, écrans, compétences…), qui seront remplis au Sprint 2.

**Boucle de jeu – M1·05.** `GameScreen` met à jour le monde avec le delta time, et Échap met le jeu en pause (la mise à jour s'arrête).

**Map + collisions – M1·08.** `maps/map.tmx` fait 80 × 24 tuiles et a deux calques d'objets :
- `collisions`, plus de 70 rectangles ;
- `objets` : `spawn`, `camp1` à `camp3`, `boss_gate` et `boss_arena`.

`GameStage` implémente `GameWorld` : il lit la map, gère les entités, les collisions et les recherches de cibles (`findTargetsInArea`, `findTargetsInRadius`), et donne le point de spawn et le centre des zones.

**Caméra – M1·09.** `CameraController` suit le joueur et reste bloquée aux bords de la map.

**IA – M2·16.** `Enemy` contient un `EnemyState` (au départ `IdleState`), sa position de départ, un rayon de détection (80) et une portée d'attaque (20). Trois états :
- `IdleState` : retourne à sa position de départ, et passe en Chase s'il voit le joueur ;
- `ChaseState` : se rapproche ; passe en Attack à portée, ou en Idle s'il perd le joueur de vue ;
- `AttackState` : frappe, et repasse en Chase si le joueur s'éloigne.

8 tests (`EnemyStateTest`).

**Ennemis – M2·17.**
- `Skeleton` : 40 PV, 6 dégâts, 5 défense, vitesse 55, corps à corps.
- `Ghost` : 30 PV, 5 dégâts, vitesse 35, détection 110, portée 70. Il tire des `GhostBolt` (vitesse 90).
- `GameScreen` place le joueur au spawn, et 2 squelettes + 1 fantôme dans `camp1`.

---

## 3. Design patterns déjà implémentés dans le code

C'est le cœur de la note. Pour chacun : savoir le nommer, ouvrir le fichier et l'expliquer en une phrase.

### 3.1 State – IA des ennemis (Arthur) ✅ codé et testé
**Fichiers :** `ai/EnemyState.java`, `IdleState`, `ChaseState`, `AttackState`, et le champ `state` de `entities/enemies/Enemy.java`.

```java
public interface EnemyState {
    EnemyState update(Enemy enemy, float delta);   // renvoie l'état suivant
}

// Enemy.updateBehavior
state = state.update(this, delta);

// ChaseState
if (!enemy.canSeeTarget())        return new IdleState();
if (enemy.isTargetInAttackRange()) return new AttackState();
enemy.moveTowards(enemy.getTarget().getPosition(), delta);
return this;
```
**À dire :** chaque comportement est une classe. L'ennemi délègue à son état actuel, et c'est l'état qui décide du suivant. On ajoute un comportement (par exemple « fuir ») avec une nouvelle classe, sans `switch` géant dans `Enemy`.

### 3.2 State – Écrans (Tom) ✅ codé, pas encore branché
**Fichiers :** `engine/GameStateManager.java`, `engine/ScreenType.java`.
```java
screens.register(ScreenType.GAME, () -> new GameScreen(this));
screens.goTo(ScreenType.GAME);
```
**À dire :** un écran = un état du jeu. On demande `goTo(ScreenType.X)` sans connaître la classe de l'écran. Dans `HallowedBlades`, les lignes `register` sont commentées : pour l'instant on lance directement `GameScreen`, et elles seront activées quand les menus existeront.

### 3.3 Strategy – Contrôles (Tom) ✅
**Fichiers :** `input/InputController.java` (interface), `input/KeyboardMouseController.java` (implémentation). `GamepadController` est prévu.
```java
public interface InputController {
    void update();
    Vector2 getMovement();
    Vector2 getAimDirection(Vector2 from);
    boolean isPressed(GameAction action);
    boolean isJustPressed(GameAction action);
}
// Player : il ne connaît que l'interface
if (input.isPressed(GameAction.ATTACK)) attack();
```
**À dire :** le joueur demande « ATTACK est-elle pressée ? », jamais « le clic gauche ». On peut brancher la manette, ou un faux clavier dans les tests (`FakeInput`, `ScriptedInput`), sans toucher à `Player`.

### 3.4 Strategy – Compétences (Tom) 🟡 interface posée
**Fichier :** `skills/Skill.java`. Les 4 implémentations (`ChargeSkill`, `WhirlwindSkill`, `ShurikenSkill`, `ShurikenCircleSkill`) sont des fichiers vides, à coder au Sprint 2. `Player` appelle déjà `skill.update(delta)` sur ses compétences.
**À dire :** chaque compétence est une stratégie interchangeable derrière `activate()`.

### 3.5 Decorator – Stats (Tom) ✅
**Fichiers :** `entities/Stats.java` (interface), `BaseStats` (valeurs de base), `StatsDecorator` (abstrait).
```java
public abstract class StatsDecorator implements Stats {
    protected final Stats wrapped;
    public float getDamage() { return wrapped.getDamage(); }   // transmet tout par défaut
    ...
}
// Un bonus ne redéfinit que ce qu'il change :
stats = new StatsDecorator(stats) {
    @Override public float getDamage() { return wrapped.getDamage() * 1.2f; }
};
```
**À dire :** un bonus enveloppe les stats actuelles. Les bonus s'empilent (bonus de bonus de base) sans jamais modifier `BaseStats`. `StatsTest` vérifie l'empilement.

### 3.6 Observer – Bus d'événements (Tom) ✅
**Fichiers :** `events/EventBus.java`, `EventListener`, `GameEvent`, et les événements en `record`.
```java
// Player.attack()
world.getEventBus().publish(new PlayerAttackedEvent(this, centre));
// Player à la mort
world.getEventBus().publish(new PlayerDiedEvent(this));
// Sandbox : quelqu'un écoute
eventBus.subscribe(PlayerAttackedEvent.class, e -> lastEvent = ...);
```
**À dire :** celui qui publie ne connaît pas ceux qui écoutent. Le Loup écoutera `PlayerAttackedEvent` pour esquiver, et l'écran de bonus écoutera `CampClearedEvent`. `EventBusTest` vérifie qu'on peut s'abonner, se désabonner et qu'on ne reçoit que son type d'événement.

### 3.7 Factory (Tom) ✅
**Fichiers :** `entities/player/PlayerFactory.java` et `bonus/BonusFactory.java` (son tirage `rollChoices` est un TODO du Sprint 2). `EnemyFactory` est prévue (fichier vide).
```java
Player player = PlayerFactory.create(PlayerClass.WARRIOR, spawn.x, spawn.y);
```
**À dire :** `GameScreen` (et plus tard l'écran de choix de classe) ne connaît que l'enum `PlayerClass`, pas `Warrior` ou `Assassin`. Ajouter une classe ne demande qu'une ligne dans la factory.

### 3.8 Template Method (Tom, utilisé par Arthur) ✅
**Fichiers :** `entities/GameCharacter.java` et `entities/projectiles/Projectile.java`.
```java
// GameCharacter : l'ordre est fixé dans la classe mère
public final void update(float delta) {
    tickStatusEffects(delta);
    updateBehavior(delta);          // abstrait : rempli par Player et Enemy
}
public void dealDamage(Damageable target, float raw) {
    float dmg = modifyOutgoingDamage(target, raw);   // crochet (bonus Exécution)
    float dealt = target.takeDamage(dmg, this);
    onDamageDealt(target, dealt);                    // crochet (Vol de vie)
}
// Enemy remplit le trou :
@Override protected void updateBehavior(float delta) { state = state.update(this, delta); }
// Projectile.onHit est abstrait, et GhostBolt le remplit.
```
**À dire :** la classe mère fixe le squelette de l'algorithme, les sous-classes remplissent les étapes. Arthur a écrit `Enemy` et `GhostBolt` en remplissant ces trous, sans toucher au socle.

### 3.9 Patterns apportés par LibGDX et Java (à citer si on te le demande)
| Pattern | Où | Remarque |
|---|---|---|
| State | `Game` / `Screen` de LibGDX (`HallowedBlades extends Game`, `setScreen`) | La base de notre `GameStateManager`. |
| Game Loop | `render(delta)` de LibGDX → `stage.update(delta)` | Delta time borné dans la sandbox (`min(delta, 1/20)`) pour éviter les sauts. |
| Façade | `GameAssets` sur l'`AssetManager` | Le reste du code demande `getAnimation("warrior", "walk", UP)` sans connaître l'atlas. |
| Iterator | `for (Entity e : world.getEntities())` | Les collections Java. |
| Value Object | les `record` d'événements | Immuables, `equals` / `toString` générés. |
| Proxy | `FakeInput` (`java.lang.reflect.Proxy` sur `Input`) | Uniquement dans les tests. |

### 3.10 Prévus mais pas encore codés
- `EnemyFactory`.
- Les 4 `Skill`.
- Les bonus concrets (`StatBonus`, `LifeSteal`, `Execution`, `SecondChance`), qui sont des Decorator ou utiliseront les crochets du Template Method.
- `GamepadController`, une 2e Strategy d'input.

**Si le jury demande, la réponse honnête :** « l'architecture est en place et testée, les implémentations concrètes arrivent au Sprint 2 ».

---

## 4. Les choix de conception à savoir justifier

- **Logique séparée de l'affichage.** Les entités n'ont ni `render` ni texture, donc les 64 tests tournent sans fenêtre.
- **Interfaces partagées d'abord.** Tom et Arthur codent derrière `GameWorld`, `Damageable`, `Stats`… `GameStage` (Arthur) implémente `GameWorld` (Tom), et le joueur y a fonctionné sans modification.
- **Une seule porte d'entrée pour les dégâts : `dealDamage`.** Les bonus s'y brancheront sans `if` partout.
- **Formule de défense :** `dégâts × 100 / (100 + défense)`. La défense réduit les dégâts sans jamais les annuler.
- **Bonus permanents ≠ effets temporaires.** Un bonus de run est un Decorator ; un ralentissement ou un bouclier est un `StatusEffect` avec une durée.
- **L'état d'IA renvoie l'état suivant** (`EnemyState update(...)`) au lieu d'appeler `enemy.setState(...)` : la transition reste lisible dans un seul fichier.
- **Noms :** `GameCharacter` et pas `Character` (conflit avec `java.lang.Character`), `GameStage` et pas `Stage` (conflit avec LibGDX).
- **Pause et choix de bonus en overlay**, pas en écran : changer d'écran détruit le précédent, et on perdrait la partie.
- **Unités :** 1 unité = 1 pixel du sprite, la position d'une entité est son centre, les vitesses sont en unités par seconde.
- **La map est éditée dans Tiled :** collisions et zones sont des objets nommés, donc on change le niveau sans recompiler.

---

## 5. Questions probables du jury et réponses

**« Expliquez-moi cette classe. »** Méthode : rôle en une phrase → héritage et interfaces → méthodes principales → pattern → qui l'utilise.
*Exemple avec `ChaseState` :* « C'est un état du pattern State de l'IA. À chaque frame, si l'ennemi ne voit plus le joueur il renvoie `IdleState`, s'il est à portée il renvoie `AttackState`, sinon il avance vers le joueur et renvoie `this`. `Enemy` l'appelle dans `updateBehavior`. »

**« Interface ou classe abstraite ? »** Une interface pour un contrat sans état (`Skill`, `Damageable`, `InputController`, `EnemyState`). Une classe abstraite pour partager du code et des attributs (`Entity`, `GameCharacter`, `Player`, `Enemy`, `StatsDecorator`).

**« Comment ajouter un ennemi ? »** Une classe qui hérite de `Enemy` avec ses stats. On redéfinit `getDetectionRadius`, `getAttackRange` ou `performAttack` si besoin (le Fantôme redéfinit `performAttack` pour tirer). L'IA marche toute seule.

**« Comment ajouter une 3e classe jouable ? »** Une sous-classe de `Player` avec ses `BASE_STATS` et deux `Skill`, puis une ligne dans `PlayerClass` et une dans `PlayerFactory`.

**« Comment marchent les collisions ? »** `GameStage` lit les rectangles du calque `collisions`. Le joueur teste X puis Y séparément, ce qui lui permet de glisser le long des murs.

**« Comment testez-vous sans fenêtre ? »** `FakeInput` remplace le clavier, `DummyWorld` remplace le monde et `DummyEnemy` les ennemis. Arthur teste l'IA de la même façon.

**« Que se passe-t-il quand le joueur meurt ? »** Les PV passent à 0, les bonus peuvent empêcher la mort (Seconde chance, crochet `tryPreventDeath`), sinon `PlayerDiedEvent` est publié. **L'écran de fin est la carte M3·27 du Sprint 2 :** pour l'instant, personne n'écoute cet événement.

---

## 6. Démo : quoi montrer

1. **`./gradlew lwjgl3:run`, le vrai jeu :**
   - la map Tiled ;
   - la caméra qui suit puis bloque aux bords ;
   - les collisions (glisser le long d'un mur) ;
   - les squelettes qui détectent, poursuivent et frappent, le fantôme qui tire de loin, et le retour en Idle quand on s'éloigne ;
   - l'attaque qui les tue ;
   - Échap qui met en pause.
2. **`./gradlew sandbox` :**
   - les sprites animés dans 4 directions ;
   - Tab pour comparer Guerrier et Assassin ;
   - F3 pour voir hitboxes, zone d'attaque et barres de vie ;
   - le cooldown en direct.
3. **`./gradlew clean core:test`** → 64 tests, puis le rapport JaCoCo (`core/build/reports/jacoco/test/html/index.html`).
4. **Le code des patterns** (section 3) : `ChaseState`, `StatsDecorator`, `EventBus`, `PlayerFactory`, `GameCharacter.update`.
5. **`docs/uml/`** et **le Trello** (Sprint 1 entièrement Done, Sprint 2 planifié).

### Limites connues du jeu à assumer (ou à corriger avant demain, avec l'accord d'Arthur)
- Dans `GameScreen`, les entités sont des **rectangles de couleur**, pas encore les sprites (ils marchent dans la sandbox via `GameAssets`).
- **Pas de barre de vie** dans le jeu (le HUD est la carte M4·30).
- **La mort du joueur ne fait rien** (M3·27).
- **La pause n'affiche rien**, seul un log dans la console le signale (`PauseOverlay` est prévu).
- **Seul `camp1` a des ennemis** (les camps sont la carte M2·19).
- `GameScreen` crée son propre `EventBus` au lieu de celui de `HallowedBlades`. Ça ne gêne pas la démo, mais c'est à corriger quand les écrans seront branchés sur `GameStateManager`.

**Formulation pour le jury :** « Le Sprint 1 portait sur le moteur : déplacement, combat, map, caméra et IA. L'affichage final et le HUD sont planifiés au Sprint 2, voici les cartes. »

---

## 7. Commandes utiles

| Commande | Effet |
|---|---|
| `./gradlew lwjgl3:run` | Lance le vrai jeu |
| `./gradlew sandbox` | Lance la fenêtre de test |
| `./gradlew clean core:test` | Lance les 64 tests + le rapport JaCoCo |
| `./gradlew core:test --console=plain` | Pareil, avec plus d'affichage (le projet est en mode silencieux) |
| `python3 tools/pack_characters.py "<pack>"` | Régénère l'atlas des personnages |

---

## 8. Règles git de l'équipe (et leçons apprises)

- `main` (stable), `dev` (intégration) et une branche `feat/…` par carte, **créée depuis `dev` à jour** (`git checkout dev && git pull origin dev`).
- PR toujours avec **`base: dev`**. GitHub propose `main` par défaut : il faut vérifier à chaque fois.
- Supprimer une branche seulement **après le merge**, et vérifier que tout était poussé **avant** le merge.
- Ne jamais pousser directement sur `dev`, et prévenir avant de toucher un fichier partagé (`build.gradle`, socle). Ces deux points ont déjà causé des problèmes.
- Commits sur une ligne : `feat(...)`, `fix(...)`, `docs(...)`.

---

## 9. Suite (Sprint 2, cartes de Tom dans l'ordre)

1. M2 · 12 – Charge (Guerrier)
2. M2 · 13 – Tournoiement (Guerrier)
3. M2 · 14 – Shurikens boomerang (Assassin)
4. M2 · 15 – Cercle de shurikens (Assassin)
5. M4 · 30 – HUD
6. M3 · 20 – Système de bonus de run
7. M3 · 22 – Écran de choix de bonus

À ne pas oublier : remettre les volumes dans `Settings` avant la carte bonus « Sons et musique ».
