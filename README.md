# AIM's Zone (Android)

Native Android shell (Kotlin + Jetpack Compose) for the AIM's Zone game portal.
Home / Games / Multiplayer / Profile are native screens; each game opens in its own fullscreen
`GameActivity` (WebView). Game list comes from `https://aimszone.web.app/Game/games.json`
(falls back to a built-in list). See `docs/`.
