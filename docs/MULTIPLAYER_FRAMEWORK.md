# 1v1 multiplayer framework (web/Game/shared/mp.js)

Every 1v1 game gets these automatically: Create Room, Invite Friends (share sheet / copy / ?room=CODE link),
Player Joined notice, Start Match (host), live match HUD with scores, Result + Rematch (starter alternates),
in-game chat, quick reactions, opponent-offline warning.

A new game is two small files: `games/<id>/index.html` (copy an existing one) and `games/<id>/game.js`:

    MP.start({ id, title, emoji, rules: [...], init(){ return {turn:0, ...} },
               view(root, ctx){ /* draw ctx.state; call ctx.play((state, seat) => newState | undefined) */ },
               turnText?(ctx), summary?(ctx) })

Set `state.over = true` and `state.winner = 0 | 1 | -1 (draw)` to finish. Use strings/objects, not arrays with holes.
Add the game id to the `$game.matches(...)` list in database.rules.json, then add an entry to games.json.
