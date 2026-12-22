# NYTRIX TAB

Premium TAB list and sidebar scoreboard for **Paper 1.21+** (Java 21).

Only two features, done properly: a customizable **TAB list** and a customizable **scoreboard**.

## Install (on your VPS)

1. Use Paper (or a fork such as Purpur or Pufferfish) **1.21 or newer** and **Java 21+**.
2. Upload `NytrixTab-1.0.0.jar` into the `plugins/` folder of the server.
3. Start (or restart) the server. The folder `plugins/NytrixTab/` is created with:
   `config.yml`, `tab.yml`, `scoreboard.yml`, `animations.yml`, `messages.yml`.
4. Edit the files on the VPS (SFTP, nano, panel file manager) and run **`/nytrix reload`** in-game or in the console. No restart is needed.

Optional plugins, detected automatically: PlaceholderAPI, LuckPerms, Vault.
Without them everything still works (ranks come from permissions, balance shows `N/A`).

## Commands

| Command | Permission | Description |
|---|---|---|
| `/nytrix reload` | `nytrix.reload` | Reloads all five YAML files. An invalid file keeps its old values. |
| `/nytrix tab <on\|off\|toggle>` | `nytrix.toggle` | Enables or disables the TAB list for everyone. |
| `/nytrix scoreboard <on\|off\|toggle>` | `nytrix.toggle` | Enables or disables the scoreboard for everyone. |
| `/nytrix info` | `nytrix.info` | Shows module states and detected integrations. |
| `/sbtoggle [on\|off]` | `nytrix.scoreboard.toggle` (default: everyone) | A player hides or shows their own scoreboard. |

Aliases: `/ntab`, `/nytrixtab`, `/togglesb`.
`nytrix.admin` (default: op) contains reload, toggle and info.

The on/off state is remembered in `plugins/NytrixTab/data.yml` (it overrides `modules:` in `config.yml`; delete the file to reset).

## Placeholders

`{player} {displayname} {rank} {group} {prefix} {suffix} {name_color} {online} {max} {online_world}
{ping} {ping_color} {world} {world_alias} {server} {gamemode} {x} {y} {z} {balance} {balance_formatted}
{balance_short} {tps} {mspt} {time} {anim:name}` and any PlaceholderAPI `%placeholder%`.

## Build from source

```bash
cd nytrix-tab
mvn package          # Java 21 + Maven 3.9
# -> target/NytrixTab-1.0.0.jar
```

## Project layout

```
com.nytrix.tab
 ├─ NytrixTabPlugin        wiring, reload, module switches
 ├─ config/                ConfigManager, Settings, TabConfig, ScoreboardConfig
 ├─ tab/TabManager         header/footer, names, sorting
 ├─ scoreboard/            ScoreboardManager (sidebar profiles)
 ├─ board/                 PlayerBoard + BoardRegistry (private scoreboard per player)
 ├─ text/                  MiniMessage parser, placeholders, per-player context
 ├─ animation/             frame animations
 ├─ rank/                  group resolution (LuckPerms or permissions)
 ├─ hook/                  PlaceholderAPI, LuckPerms, Vault adapters
 ├─ command/, listener/
 └─ Messages, StateStore
```

## Performance notes

* One repeating task per module. Every refresh only sends values that changed.
* PlaceholderAPI results and Vault balances are cached per player; the caches have hard size limits and are cleared on quit.
* The Bukkit scoreboard and player APIs are not thread-safe, so rendering runs on the main thread. The only asynchronous work is writing `data.yml`.
* All per-player data is removed on quit and on reload.
