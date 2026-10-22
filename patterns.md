# Design patterns

| Pattern | Ce qu'il fait dans mon code |
|---|---|
| **Template Method** | `GameCharacter.update()` fixe l'ordre pour tous les personnages : d'abord les effets temporaires, puis `updateBehavior()`. `Player` remplit seulement `updateBehavior()` : il vise la souris, se déplace de `vitesse × delta`, attaque si le bouton est enfoncé et le cooldown fini. `dealDamage()` fait pareil pour les coups, avec des crochets (`modifyOutgoingDamage`, `onDamageDealt`) que les bonus rempliront. |
| **Strategy** | Le joueur ne lit jamais le clavier. Il demande à son `InputController` « quelle direction ? », « ATTACK est-elle pressée ? ». `KeyboardMouseController` répond avec ZQSD et la souris, en lisant les touches dans `Settings`. On pourrait brancher une manette, et dans les tests on branche un faux clavier (`FakeInput`, `ScriptedInput`). |
| **Factory** | `PlayerFactory.create(PlayerClass, x, y)` est le seul endroit qui fait `new Warrior` / `new Assassin`. `GameScreen` lui donne juste `PlayerClass.WARRIOR` et le point de spawn. Le `switch` couvre tout l'enum : oublier une classe = erreur de compilation. |
| **Decorator** | Les stats sont une interface. `BaseStats` contient les valeurs de départ (Guerrier 150 PV, Assassin 90 PV…). `StatsDecorator` enveloppe des stats et transmet tout, sauf la stat qu'on redéfinit. `StatsTest` en empile deux : 10 + 5 + 5 = 20 dégâts, sans toucher à `BaseStats`. |
| **Observer** | Quand le joueur attaque, il publie `PlayerAttackedEvent` sur l'`EventBus` ; quand il meurt, `PlayerDiedEvent`. Il ne sait pas qui écoute. Aujourd'hui seule la sandbox s'abonne (elle affiche « dernière attaque »). |
| **Façade** | `GameAssets` cache l'`AssetManager` et l'atlas. On demande `getAnimation("warrior", "walk", UP)` et on reçoit l'animation prête, sans connaître les noms de régions de l'atlas. La sandbox l'utilise pour dessiner le joueur et les mannequins. |
