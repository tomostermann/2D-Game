# Diagrammes UML

Version finale (carte M5 · 38), en 5 parties.

Les 4 design patterns présentés : **Strategy**, **Factory**, **Decorator**, **State** (notes jaunes sur les diagrammes).


| Fichier | Type | Contenu | Patterns |
|---|---|---|---|
| `1-entites` | Classes | Entités, ennemis, boss, projectiles, stats, effets | Decorator, Factory |
| `2-joueur` | Classes | Joueur, compétences, inputs (clavier / manette), bonus | Strategy (x2), Factory (x2) |
| `3-systemes` | Classes | Monde, événements, IA, écrans, menus | State |
| `4-etats` | États | IA des ennemis, phases du boss, attaques de la Citrouille | State |
| `5-sequence-bonus` | Séquence | Fin de camp -> choix de bonus | Factory, Decorator |

- **À regarder** : les `.png`, ou `uml-final.pdf` qui contient les 5 pages. `uml-v1.pdf` est la version du mid-term.
- **À modifier** : les `.puml` (texte, format PlantUML). `_style.iuml` contient le style commun des diagrammes de classes.
- **Régénérer** : extension VS Code « PlantUML » (`Alt + D` pour l'aperçu, clic droit → *Export Current Diagram*), ou `java -jar plantuml.jar docs/uml/*.puml` (Graphviz requis).
- Les classes grises `<<prévu>>` correspondent à des fichiers encore vides (`OptionsScreen`, partie d'Arthur).
