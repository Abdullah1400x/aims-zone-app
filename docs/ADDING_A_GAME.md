# Adding a new game (no app update needed)

1. Put the game in its own folder on Firebase Hosting, e.g. `Game/games/snake/index.html`.
2. Add an entry to `Game/games.json` (see `docs/games.json`):
   `id`, `title`, `tagline`, `category`, `multiplayer`, `minPlayers`, `maxPlayers`, `emoji`,
   `colors` (two hex colors), `url` (e.g. `/Game/games/snake/`), `orientation`
   (`portrait` | `landscape` | `auto`), `featured`, `added` (yyyy-MM-dd).
3. `firebase deploy --only hosting`. The app picks it up next time it is online.

Game pages can call (inside the app only): `AimsApp.exitGame()`, `AimsApp.vibrate(40)`,
`AimsApp.playerName()`. Guard with `if (window.AimsApp) { ... }`.
Keep `/Game/` (the old single page) deployed: it is what the current app version loads.
