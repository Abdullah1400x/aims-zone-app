# Adding a new game (no app update needed)

1. Copy `Game/games/_template/` to `Game/games/<your-game>/` and build the game in its index.html.
   Inside the app you can call: `AimsApp.exitGame()`, `AimsApp.vibrate(40)`, `AimsApp.playerName()`.
   Always guard with `if (window.AimsApp) { ... }` so it also works in a browser.
2. Add an entry to `Game/games.json` (id, title, tagline, category, multiplayer, minPlayers,
   maxPlayers, emoji, colors [two hex], url "/Game/games/<your-game>/", orientation
   "portrait" | "landscape" | "auto", featured, added "yyyy-MM-dd").
3. `firebase deploy --only hosting`. The app shows it next time it is online.
For online games, reuse the Firebase project and add matching Realtime Database rules.
