# Diagrammes UML

Diagrammes de classes de l'architecture, en 3 parties :

| Fichier | Contenu | Patterns |
|---|---|---|
| `1-entites` | Hiérarchie des entités, stats, effets, dégâts | Template Method, Decorator |
| `2-joueur` | Joueur, compétences, inputs, bonus | Strategy (x2), Factory (x2) |
| `3-systemes` | Monde, événements, IA, écrans | Observer, State (x2), Factory |

- **À regarder** : les `.png`, ou `uml-v1.pdf` qui contient les 3 pages.
- **À modifier** : les `.puml` (texte, format PlantUML). `_style.iuml` contient le style commun.
- **Régénérer** : extension VS Code « PlantUML » (`Alt + D` pour l'aperçu, clic droit → *Export Current Diagram*), ou `java -jar plantuml.jar docs/uml/*.puml` (Graphviz requis).
- Les classes grises `<<prévu>>` ne sont pas encore codées. On met le diagramme à jour pour la version finale (carte M5 · 38).
