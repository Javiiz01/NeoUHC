# NeoUHC

NeoUHC runs a complete UHC match on your server: players form teams, spread across the map and fight
until one team is left, while the plugin handles the timers, the border and the scoreboard.

Spanish version: [README.es.md](README.es.md)

| | |
|---|---|
| Plugin version | 1.1.1 |
| Server software | Spigot, Paper, Purpur |
| Minecraft | 1.21.x (built against 1.21.11) |
| Java | 21 or newer |
| Languages | English, Spanish |

## Installation

1. Download `NeoUHC-1.1.1.jar`.
2. Copy it into your server's `plugins/` folder.
3. Start the server. The plugin creates its settings in `plugins/NeoUHC/config.yml`.
4. To use Spanish, set `language: es` in that file and run `/uhc reload`.

To play your first match, have the players create teams with `/team create <name>`, then run `/uhc check`
and `/uhc party start` as an admin.

## Commands

### Players

| Command | Description |
|---|---|
| `/uhc help` | Commands you can use |
| `/uhc version` | Plugin and server version |
| `/team create <name>` | Create a team (3 to 16 characters) |
| `/team invite <player>`, `/team accept` | Invite and join |
| `/team leave` | Leave your team (leaders use `disband`) |
| `/team disband` | Disband the team (leader) |
| `/team leader <player>` | Pass the leadership (leader) |
| `/team kick`, `rename`, `color` | Manage your team (leader) |
| `/team list`, `/team info` | See the teams |
| `/tc`, `/tl` | Team chat and coordinates |
| `/leaderboard kills` (`/lb`) | Kill ranking |
| `/spectate` (`/spec`) | Teleport to alive players (spectators) |

Teams are locked while a game is running.

### Admins (`uhc.admin`, OP by default)

| Command | Description |
|---|---|
| `/uhc party start` | Spread the teams and start the game |
| `/uhc party stop` | Stop the game |
| `/uhc party reset` | Reset game, timers, kills, border and scoreboard (teams are kept) |
| `/uhc check` | What is missing before starting |
| `/uhc resume` | Continue a saved game |
| `/uhc teams random [size]` | Put players without a team into random teams |
| `/uhc pvp <on\|off>` | Turn PvP on or off |
| `/uhc pvp time <time>` | When PvP turns on |
| `/uhc regen <on\|off>` | Turn natural regeneration on or off |
| `/uhc regen time <time>` | When natural regeneration turns off |
| `/uhc border <start\|speed\|size\|center\|reset>` | Border control |
| `/uhc scenario <name> [on\|off]` | Scenarios |
| `/uhc tprandom` | Random teleport by teams |
| `/uhc reset <kills\|teams>` | Clear kills or teams |
| `/uhc reload` | Reload the configuration |

Times are written as `30s`, `10m` or `1h`. A number alone means minutes. During a game they count from
the moment you run the command.

## Scenarios

Scenarios are extra rules for the game. `/uhc scenario` shows which ones are on.

| Scenario | Effect |
|---|---|
| `cutclean` | Ores drop already smelted and animals drop cooked food |
| `timebomb` | The death chest explodes after 30 seconds |

`/uhc scenario cutclean` toggles it; add `on` or `off` to set it. The change lasts until a reload or restart.
To keep it, edit `scenarios` in `config.yml`.

## Features

- **Natural regeneration timer:** turns off 10 minutes after the start. The scoreboard counts down and a
  title warns everyone. Set it with `game.regen-disable-minutes` / `seconds` or `/uhc regen time`.
- **UHC fishing rod:** hitting a player with the hook knocks them back, as in 1.8 combat. It works with
  PvP on, does not affect teammates (unless friendly fire is on) and counts for the combat log. Adjust it in
  `fishing-rod` in `config.yml`. Reeling in does not pull the player, and the rod lasts 1.5 times longer.
- **Initial protection:** 30 seconds without damage.
- **Tracker:** craft a player head with a compass. Right click shows the closest enemy.
- **Anti-camping:** a team that stays within 30 blocks for 5 minutes (with PvP on) is revealed.
- **Victory:** the surviving members of the winning team get fireworks.
- **Automatic teams:** set `teams.auto-on-start: true`.
- **Saving:** the game is saved every 5 seconds. After a restart use `/uhc resume`. TimeBomb countdowns and
  combat log are not restored.

## Scoreboard

Edit the `scoreboard` section of `config.yml`: title, refresh rate, colors, lines and texts. The available
placeholders are listed in the file. `%regen_timer%` shows the regeneration countdown.

## Building

`mvn package` with Java 21.

## Version history

### 1.1.1
- Reeling in a hooked player no longer pulls them.
- The fishing rod lasts 1.5 times longer.
- Hook hits on players register better.
- The hook now flies faster when cast (`cast-speed`).

### 1.1.0
- Added the UHC fishing rod: hooking a player now hits them and knocks them back.

### 1.0.0
- First release.
