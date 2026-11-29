# 🏘️ Village des PNJ — un jeu Java où les PNJ discutent grâce à l'IA

Petit jeu 2D en Java (Swing, **aucune dépendance externe**) : tu te déplaces dans un
village et tu parles à 4 PNJ — Gromar le forgeron, Mira la sorcière, Tom le garde et
Lina la marchande. Chaque PNJ a sa propre personnalité et te répond comme une IA.

## Prérequis

- Un JDK Java 11 ou plus (`javac` et `java` dans le PATH).

## Compiler et lancer

```sh
./build.sh        # compile dans out/
./run.sh          # compile + lance le jeu
```

Ou à la main :

```sh
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out com.village.Main
```

### Sous Windows

Double-clique sur `run.bat`, ou lance-le depuis `cmd` / PowerShell :

```bat
run.bat     REM compile + lance le jeu
demo.bat    REM démo en console, sans fenêtre
```

Même prérequis : JDK 11+ avec `javac` et `java` dans le `PATH` (tes variables d'environnement). Les scripts `.sh` restent pour Linux/macOS.

## Démo sans interface graphique (test rapide, utile sur un serveur)

```sh
./demo.sh         # ou : java -cp out com.village.Main --demo
```

## Contrôles

- **ZQSD / WASD / flèches** : se déplacer
- **E** : placer le curseur dans la zone de chat
- **Entrée** : envoyer le message au PNJ le plus proche (portée : 2 cases, le PNJ
  à portée est surligné en jaune)

## Comment les PNJ « parlent »

Tout passe par l'interface `NpcBrain`
(`src/main/java/com/village/npc/NpcBrain.java`) qui définit une seule méthode :

```java
String reply(Npc npc, List<Message> history, String playerMessage);
```

Deux implémentations sont fournies :

- **`LocalBrain`** (par défaut, 100 % hors ligne) : réponses par mots-clés + humeurs,
  chaque PNJ a son propre style. Aucune clé, aucun réseau.
- **`LlmBrain`** (optionnel) : envoie la personnalité du PNJ (prompt système) +
  l'historique complet de la conversation à une API compatible « OpenAI Chat
  Completions », et affiche la réponse du modèle.

## Activer un vrai modèle de langage (LLM)

Sur **ta** machine — jamais dans le code — exporte :

```sh
export NPC_AI_API_KEY="ta-cle-api"
export NPC_AI_ENDPOINT="https://api.openai.com/v1/chat/completions"   # valeur par défaut
export NPC_AI_MODEL="gpt-4o-mini"                                     # valeur par défaut
```

Puis relance le jeu. Fonctionne avec toute API compatible OpenAI, par exemple
**Ollama en local** :

```sh
export NPC_AI_ENDPOINT="http://localhost:11434/v1/chat/completions"
export NPC_AI_MODEL="llama3.1"
export NPC_AI_API_KEY="ollama"   # valeur quelconque, requise par le code
```

⚠️ Confidentialité : avec `LlmBrain`, l'historique de chaque conversation est envoyé
à l'API que tu configures. Si aucune clé n'est définie, si l'API ne répond pas ou
renvoie une erreur, le jeu retombe automatiquement sur `LocalBrain`.

## Structure du projet

```
src/main/java/com/village/
├── Main.java                  # point d'entrée + mode --demo
├── game/
│   ├── MapData.java           # la carte du village (ASCII)
│   ├── World.java             # tuiles, collisions
│   ├── Player.java            # le joueur
│   ├── Message.java           # un message de conversation
│   └── GameEngine.java        # déplacements, portée de dialogue, journal
├── npc/
│   ├── Npc.java               # nom, personnalité, humeur, historique
│   ├── NpcBrain.java          # interface du "cerveau" des PNJ
│   ├── LocalBrain.java        # cerveau local hors ligne
│   └── LlmBrain.java          # cerveau via API LLM (clé lue dans l'environnement)
└── ui/
    └── GameWindow.java        # fenêtre Swing : carte + chat
```
