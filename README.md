# Hallowed Blades

Roguelike d'action en 2D vue de dessus, sur le thème d'Halloween. Le joueur choisit une classe
(Guerrier ou Assassin), vide les camps de monstres du stage, choisit un bonus après chaque camp,
puis affronte le boss. Deux stages : la Citrouille géante, puis l'Araignée.

Projet EPITECH « 2D Game » réalisé par Tom Ostermann et Arthur Fabbri, en Java 17 avec
[LibGDX](https://libgdx.com/) 1.14.

## Prérequis

- **Java 17** (JDK) ou plus récent : `java -version` pour vérifier.
- Rien d'autre : le wrapper Gradle (`./gradlew`) télécharge Gradle et les dépendances au premier
  lancement (connexion internet nécessaire la première fois).
- Une manette est optionnelle (Xbox, PlayStation, Switch Pro et manettes génériques).

## Installation et lancement

```bash
git clone <url-du-depot>
cd 2D-Game
./gradlew lwjgl3:run
```

Sous Windows, remplacer `./gradlew` par `gradlew.bat`.

## Construire le jeu (.jar)

```bash
./gradlew lwjgl3:jar
java -jar lwjgl3/build/libs/HallowedBlades-1.0.0.jar
```

Le `.jar` contient le jeu et toutes ses ressources : il se lance sur n'importe quel ordinateur
avec Java 17.

## Comment jouer

1. **Menu principal** : Jouer, Options, Quitter.
2. **Choix de la classe** :
   - **Guerrier** : résistant, combat au corps à corps. Compétences : *Charge* (vitesse +50 % et
     prochaine attaque x1,5) et *Tourbillon* (tourne sur lui-même, frappe autour de lui et gagne
     un bouclier).
   - **Assassin** : rapide et fragile. Compétences : *Shurikens* (3 shurikens qui reviennent,
     ralentissent et baissent la défense) et *Cercle de shurikens* (cercle qui rend invisible tant
     qu'on reste dedans).
3. **Les camps** : chaque camp vidé propose 3 bonus au choix (stats, soin ou bonus spéciaux comme
   Vol de vie, Exécution, Seconde chance). Les bonus sont gardés jusqu'à la fin de la partie.
4. **Le boss** : la porte de l'arène s'ouvre quand tous les camps sont vidés. Sous 50 % de PV, le
   boss passe en phase 2 et attaque plus vite.
5. **Fin de partie** : victoire après le dernier boss, défaite si le joueur meurt. L'écran de fin
   affiche le temps, les ennemis tués et les bonus pris.

## Contrôles

| Action | Clavier / souris | Manette |
|---|---|---|
| Se déplacer | Z Q S D (AZERTY) / W A S D (QWERTY), ou les flèches (Options) | Stick gauche |
| Viser | Souris | Stick droit (sinon la direction de marche) |
| Attaquer | Clic gauche | Gâchette droite (RT / R2) ou X / □ |
| Compétence 1 | A (AZERTY) / Q (QWERTY) | LB / L1 |
| Compétence 2 | E | RB / R1 |
| Pause | Échap | Start / Options |
| Menus | Z / S (ou Q / D) pour choisir, Entrée pour valider, Échap pour revenir, ou la souris | Croix ou stick, A / ✕ pour valider, B / ○ pour revenir |

Le jeu passe tout seul du clavier à la manette selon le dernier appareil utilisé.

**Touches de debug** (pour la démo, désactivables avec `GameScreen.DEBUG`) : F1 tue le boss,
F2 tue le joueur, J ouvre la porte du boss, H va au boss du dernier stage.

## Organisation du projet

- `core` : tout le jeu (logique, écrans, tests).
- `lwjgl3` : lanceur pour ordinateur (Windows, macOS, Linux).
- `assets` : sprites, carte Tiled, interface.
- `docs` : Game Design Document, [architecture](docs/ARCHITECTURE.md), [diagrammes UML](docs/uml/README.md),
  conventions de l'équipe.
- `tools` : script qui génère l'atlas des sprites.

Pour tester une classe seule dans un petit monde vide (bac à sable) : `./gradlew lwjgl3:sandbox`.

L'architecture et les design patterns sont décrits dans [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Documentation du code

```bash
./gradlew javadoc
```

La Javadoc est générée dans `core/build/docs/javadoc/index.html`.

## Tests automatiques

Les tests (JUnit + couverture JaCoCo) se lancent automatiquement **avant chaque `git push`**,
grâce au hook `.githooks/pre-push` : si un test échoue, le push est bloqué.

Pour l'activer (une seule fois par ordinateur) :

    git config core.hooksPath .githooks

Lancer les tests à la main :

    ./gradlew core:check

`core:check` échoue aussi si la couverture descend sous 80 %.

Rapports générés après les tests :

- JUnit : `core/build/reports/tests/test/index.html`
- Couverture JaCoCo : `core/build/reports/jacoco/test/html/index.html`

## Assets

| Contenu | Source | Licence |
|---|---|---|
| Personnages, monstres, effets (`assets/sprites/characters.*`) et tilesets (`assets/maps/tilesets/`) | [Ninja Adventure – Asset Pack](https://pixel-boy.itch.io/ninja-adventure-asset-pack), par Pixel-boy et AAA | CC0 1.0 (domaine public, attribution non obligatoire) |
| Skin UI par défaut (`assets/ui/`) | Généré par gdx-liftoff | Apache 2.0 (LibGDX) |

L'atlas des sprites est généré par `tools/pack_characters.py` à partir du pack (voir l'en-tête du
script).
