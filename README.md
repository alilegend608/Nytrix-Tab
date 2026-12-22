# NYTRIX TAB

**Premium Minecraft TAB List & Scoreboard Plugin**

NYTRIX TAB is a custom Minecraft plugin designed to provide a professional, fully customizable TAB list and sidebar scoreboard for modern Minecraft servers.

Built for performance, flexibility, and easy configuration.

## Compatibility

- Minecraft: 1.21+
- Server: Paper
- Java: 21+
- Compatible with Paper forks such as Purpur and Pufferfish.

## Features

### TAB List
- Custom header and footer.
- Animated header and footer.
- Custom player name formatting.
- Rank-based player sorting.
- Prefix and suffix support.
- Ping display.
- Online player count.
- Permission-based formatting.
- World-based player layouts.
- MiniMessage and HEX color support.
- PlaceholderAPI integration.

### Scoreboard
- Fully customizable sidebar.
- Animated scoreboard titles.
- Custom scoreboard lines.
- Dynamic placeholders.
- Rank-based scoreboard profiles.
- World-specific scoreboards.
- Conditional lines.
- Player information display.
- Economy integration.
- Custom refresh intervals.
- Individual player scoreboard toggle.

### Configuration
All plugin settings are managed through YAML files.

Available configuration files:

- `config.yml`
- `tab.yml`
- `scoreboard.yml`
- `animations.yml`
- `messages.yml`

Changes can be applied using `/nytrix reload` without restarting the server.

## Optional Integrations

- PlaceholderAPI
- LuckPerms
- Vault

The plugin can operate without these dependencies.

## Commands

| Command | Description |
|---|---|
| `/nytrix reload` | Reload plugin configurations |
| `/nytrix tab <on/off/toggle>` | Toggle TAB |
| `/nytrix scoreboard <on/off/toggle>` | Toggle scoreboard |
| `/nytrix info` | Show plugin information |
| `/sbtoggle` | Toggle your personal scoreboard |

## Permissions

| Permission | Description |
|---|---|
| `nytrix.admin` | Full plugin administration |
| `nytrix.reload` | Reload configurations |
| `nytrix.toggle` | Toggle plugin modules |
| `nytrix.info` | View plugin information |
| `nytrix.scoreboard.toggle` | Toggle personal scoreboard |

## Installation

1. Download `NytrixTab-1.0.0.jar`.
2. Upload it to your server's `plugins/` directory.
3. Start your Paper server.
4. Open `plugins/NytrixTab/`.
5. Customize the YAML configuration files.
6. Run `/nytrix reload`.

## Performance

NYTRIX TAB is designed with performance in mind.

- Efficient update scheduling.
- Placeholder caching.
- Minimal unnecessary scoreboard updates.
- Player data cleanup on disconnect.
- Main-thread-safe Bukkit operations.
- Optimized configuration management.

## Developer Credit

The developer credit is stored exclusively as a comment inside configuration files:

`# Powered By Nytrix`

It is never displayed in the TAB list, scoreboard, chat, or other in-game interfaces.

---

**NYTRIX TAB — Customize Your Server.**
