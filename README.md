<div align="center">

# 🛡️ NYTRIX TAB `v1.0.0`
## ⚡ Premium TAB List • 📊 Dynamic Sidebar Scoreboard
### Professional Minecraft TAB & Scoreboard Management
### سیستم حرفه‌ای مدیریت تب‌لیست و اسکوربورد ماینکرفت

[![Version](https://img.shields.io/badge/Version-1.0.0-8A2BE2?style=for-the-badge)](#)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21%2B-brightgreen?style=for-the-badge&logo=minecraft)](https://papermc.io/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Platform](https://img.shields.io/badge/Platform-Paper%20%7C%20Purpur%20%7C%20Pufferfish-00ADD8?style=for-the-badge)](https://papermc.io/)

<br>

## 🌐 Language / زبان
### [🇬🇧 English Documentation](#-english-documentation)
### [🇮🇷 راهنمای کامل فارسی](#-راهنمای-کامل-فارسی)

</div>

---

> [!NOTE]
> **English:** NYTRIX TAB focuses on two features only: a customizable player TAB list and a customizable sidebar scoreboard.
>
> **فارسی:** تمرکز NYTRIX TAB فقط روی دو قابلیت است: تب‌لیست اختصاصی بازیکنان و اسکوربورد کناری قابل تنظیم.

---

# 🇬🇧 English Documentation

**NYTRIX TAB** is a customizable TAB list and sidebar scoreboard plugin for **Paper 1.21+**, built for **Java 21+**.

It provides configurable player formatting, rank-aware sorting, animated header/footer content, dynamic scoreboard lines, placeholders, and optional integrations with popular server plugins.

The plugin is designed to stay lightweight and straightforward: no unrelated gameplay systems, no web panel, and no unnecessary features.

---

## ✨ Core Features

| 🌟 Feature | 📖 Description |
|---|---|
| 👥 **Custom TAB List** | Customize player names, prefixes, suffixes, header and footer |
| 🎨 **Rich Text Formatting** | MiniMessage, HEX colors and gradients where supported |
| 🏷️ **Rank Formatting** | Display rank, group, prefix and suffix using permissions or LuckPerms |
| ↕️ **Player Sorting** | Sort players by rank/group and configured priority |
| 🌍 **World-Aware Display** | Show world-specific aliases and online counts |
| 📊 **Custom Scoreboard** | Create a fully configurable sidebar with dynamic lines |
| 🎞️ **Animations** | Animated TAB header/footer and scoreboard titles |
| 🔄 **Live Reload** | Reload configuration files without restarting the server |
| 🧩 **Placeholders** | Built-in placeholders and optional PlaceholderAPI support |
| 💰 **Economy Display** | Optional Vault balance placeholders |
| 🧊 **Per-Player Scoreboard Toggle** | Players can hide or show their own scoreboard |

---

## 👥 TAB List

The TAB module controls how players appear in the server player list.

### Available options

- Custom header and footer.
- Animated header and footer using configured animation frames.
- Player name formatting.
- Prefix and suffix support.
- Rank/group display.
- Rank-based and priority-based sorting.
- Ping and ping-color display.
- Online and maximum player counts.
- World name and custom world aliases.
- Server name display.
- MiniMessage formatting and supported HEX/gradient colors.
- Configurable update interval.

### Example layout

```text
              ✦ NYTRIX NETWORK ✦
             Welcome, {player}

  [OWNER] PlayerOne                 32ms
  [ADMIN] PlayerTwo                 48ms
  [MEMBER] PlayerThree              61ms

           Online: {online}/{max}
              play.example.net
```

This is an illustrative layout. The actual content is controlled by `tab.yml`.

---

## 📊 Scoreboard

The scoreboard module displays a configurable sidebar for each player.

### Available options

- Custom scoreboard title.
- Animated title using `animations.yml`.
- Multiple configurable lines.
- Dynamic placeholders.
- Player name and display name.
- Rank and group information.
- Online player count.
- Ping and ping color.
- World name and world alias.
- Server name and game mode.
- Coordinates.
- TPS and MSPT, where supported by the server API.
- Economy balance through Vault.
- Configurable refresh interval.
- Individual player toggle with `/sbtoggle`.

### Example layout

```text
        ✦ NYTRIX ✦

  Player: {player}
  Rank: {rank}
  Online: {online}/{max}

  World: {world}
  Ping: {ping_color}{ping}ms
  Balance: {balance_formatted}

      play.example.net
```

This is an illustrative layout. The actual content is controlled by `scoreboard.yml`.

---

## 🎞️ Animation System

Animations are configured in `animations.yml`.

Supported animation use cases include:

- Animated TAB header.
- Animated TAB footer.
- Animated scoreboard title.
- Frame-based text animation.
- Configurable animation speed and frame order.

Example concept:

```yaml
animations:
  nytrix-title:
    interval: 5
    frames:
      - "<gradient:#8A2BE2:#00D5FF>NYTRIX</gradient>"
      - "<gradient:#00D5FF:#8A2BE2>NYTRIX</gradient>"
```

Use `{anim:nytrix-title}` in a supported text field to display the animation.

---

## 🔤 Built-in Placeholders

The following built-in placeholders are available:

| Placeholder | Description |
|---|---|
| `{player}` | Player name |
| `{displayname}` | Player display name |
| `{rank}` | Resolved player rank |
| `{group}` | Resolved permission group |
| `{prefix}` | Player prefix |
| `{suffix}` | Player suffix |
| `{name_color}` | Configured player name color |
| `{online}` | Total online players |
| `{max}` | Maximum player count |
| `{online_world}` | Online players in the current world |
| `{ping}` | Player ping |
| `{ping_color}` | Color selected for the player's ping |
| `{world}` | Current world name |
| `{world_alias}` | Configured world display name |
| `{server}` | Configured server name |
| `{gamemode}` | Player game mode |
| `{x}` `{y}` `{z}` | Player coordinates |
| `{balance}` | Raw balance value |
| `{balance_formatted}` | Formatted balance |
| `{balance_short}` | Short-form balance |
| `{tps}` | Server TPS |
| `{mspt}` | Server MSPT |
| `{time}` | Current time |
| `{anim:name}` | Configured animation named `name` |

### PlaceholderAPI

When PlaceholderAPI is installed, supported `%placeholder%` values can also be used.

---

## 🔌 Optional Integrations

Integrations are detected automatically.

| Plugin | Usage |
|---|---|
| **PlaceholderAPI** | External placeholder support |
| **LuckPerms** | Rank, group, prefix and suffix resolution |
| **Vault** | Economy balance placeholders |

NYTRIX TAB remains functional without these plugins.

- Without LuckPerms, rank/group information falls back to the plugin's permission-based resolution.
- Without Vault, balance placeholders display `N/A`.
- Without PlaceholderAPI, built-in placeholders remain available.

---

## 💬 Commands

Main command: `/nytrix`

Aliases: `/ntab`, `/nytrixtab`

| Command | Permission | Description |
|---|---|---|
| `/nytrix reload` | `nytrix.reload` | Reloads all five YAML configuration files |
| `/nytrix tab <on\|off\|toggle>` | `nytrix.toggle` | Enables or disables the TAB module |
| `/nytrix scoreboard <on\|off\|toggle>` | `nytrix.toggle` | Enables or disables the scoreboard module |
| `/nytrix info` | `nytrix.info` | Shows module states and detected integrations |
| `/sbtoggle` | `nytrix.scoreboard.toggle` | Toggles your personal scoreboard |
| `/sbtoggle <on\|off>` | `nytrix.scoreboard.toggle` | Sets your personal scoreboard state |

Additional aliases: `/togglesb`.

`nytrix.admin` is the administrator permission and is configured as OP by default. It includes reload, module toggle and info access.

---

## 🔐 Permissions

| Permission | Default | Description |
|---|---|---|
| `nytrix.admin` | OP | Administrative access |
| `nytrix.reload` | OP | Reload configuration |
| `nytrix.toggle` | OP | Toggle TAB and scoreboard modules |
| `nytrix.info` | OP | View plugin and integration status |
| `nytrix.scoreboard.toggle` | Everyone | Toggle personal scoreboard visibility |

---

## ⚙️ Configuration Files

After the first server start, the plugin creates:

```text
plugins/
└── NytrixTab/
    ├── config.yml
    ├── tab.yml
    ├── scoreboard.yml
    ├── animations.yml
    ├── messages.yml
    └── data.yml
```

| File | Purpose |
|---|---|
| `config.yml` | General settings and module defaults |
| `tab.yml` | TAB header, footer, player formatting and sorting |
| `scoreboard.yml` | Scoreboard title, lines and update settings |
| `animations.yml` | Animation definitions and frames |
| `messages.yml` | Plugin messages |
| `data.yml` | Saved global TAB and scoreboard enabled states |

### Reloading configuration

Edit the YAML files and run:

```text
/nytrix reload
```

No server restart is required for normal configuration changes.

If a configuration file is invalid, the plugin keeps its previous valid values for that file.

### Module state

The global module state is saved in `data.yml`. Saved state overrides the `modules:` defaults in `config.yml`.

Delete `data.yml` to reset the saved module states and return to the configured defaults.

---

## 📦 Installation

1. Make sure your server runs **Paper 1.21+** and **Java 21+**.
2. Upload `NytrixTab-1.0.0.jar` to the server's `plugins/` directory.
3. Start or restart the server.
4. Open `plugins/NytrixTab/`.
5. Edit the YAML files to customize the TAB list and scoreboard.
6. Apply changes with `/nytrix reload`.

Paper forks such as Purpur and Pufferfish may also work, but should be tested on the exact server version being used.

---

## 🛠️ Build From Source

### Requirements

- Java 21+
- Maven 3.9+

### Build

```bash
git clone <repository-url>
cd nytrix-tab
mvn clean package
```

The compiled JAR should be generated at:

```text
target/NytrixTab-1.0.0.jar
```

---

## ⚡ Performance & Stability

NYTRIX TAB is designed to avoid unnecessary work during regular updates.

- One repeating task per module.
- Only changed display values should be sent during refreshes.
- PlaceholderAPI results and Vault balances are cached per player.
- Caches have configured size limits and are cleared when players quit.
- Bukkit player and scoreboard operations run on the main thread.
- Asynchronous work is restricted to safe operations such as data-file writing.
- Per-player state is cleaned up on quit and reload.

---

## ⚠️ Compatibility Notes

- Requires Java 21 or newer.
- Designed for Paper 1.21+.
- Optional integrations require their respective plugins.
- Some server-provided values, such as TPS and MSPT, can vary by server implementation.
- Test the plugin on your exact Paper version and with your other plugins before deploying it to a production network.

---

# 🇮🇷 راهنمای کامل فارسی

**NYTRIX TAB** یک پلاگین اختصاصی و قابل تنظیم برای مدیریت تب‌لیست و اسکوربورد سرورهای ماینکرفت است.

این پلاگین برای **Paper نسخه 1.21 به بالا** و **Java 21 به بالا** طراحی شده و تمرکز آن فقط روی دو بخش اصلی است:

- 👥 تب‌لیست بازیکنان (TAB List)
- 📊 اسکوربورد کناری (Sidebar Scoreboard)

هدف پلاگین، ارائه امکانات حرفه‌ای، کانفیگ کامل و عملکرد سبک بدون اضافه کردن قابلیت‌های غیرمرتبط است.

---

## ✨ امکانات اصلی

| 🌟 قابلیت | 📖 توضیحات |
|---|---|
| 👥 **تب‌لیست اختصاصی** | تنظیم هدر، فوتر و ظاهر بازیکنان |
| 🎨 **رنگ‌بندی پیشرفته** | پشتیبانی از MiniMessage و رنگ‌های HEX در بخش‌های پشتیبانی‌شده |
| 🏷️ **نمایش رنک** | نمایش Rank، Group، Prefix و Suffix |
| ↕️ **مرتب‌سازی بازیکنان** | مرتب‌سازی بر اساس رنک و اولویت |
| 🌍 **اطلاعات جهان** | نمایش نام World و نام اختصاصی آن |
| 📊 **اسکوربورد اختصاصی** | خطوط کاملاً قابل تنظیم |
| 🎞️ **انیمیشن** | انیمیشن هدر، فوتر و عنوان اسکوربورد |
| 🔄 **ریلود زنده** | اعمال تغییرات بدون ری‌استارت سرور |
| 🧩 **Placeholder** | Placeholderهای داخلی و پشتیبانی اختیاری از PlaceholderAPI |
| 💰 **نمایش پول** | اتصال اختیاری به Vault |
| 👤 **اسکوربورد شخصی** | قابلیت خاموش و روشن کردن اسکوربورد برای هر بازیکن |

---

## 👥 سیستم TAB

سیستم TAB نحوه نمایش بازیکنان در لیست بازیکنان ماینکرفت را مدیریت می‌کند.

### امکانات

- هدر و فوتر اختصاصی.
- انیمیشن برای Header و Footer.
- تنظیم فرمت نام بازیکنان.
- نمایش Prefix و Suffix.
- نمایش Rank و Group.
- مرتب‌سازی بازیکنان بر اساس رنک و اولویت.
- نمایش Ping با رنگ‌بندی.
- نمایش تعداد بازیکنان آنلاین و ظرفیت سرور.
- نمایش World و نام مستعار آن.
- نمایش نام سرور.
- پشتیبانی از MiniMessage و رنگ‌های HEX در بخش‌های پشتیبانی‌شده.
- تنظیم زمان آپدیت.

---

## 📊 سیستم Scoreboard

اسکوربورد اطلاعات بازیکن را در سمت راست صفحه نمایش می‌دهد.

### امکانات

- عنوان اختصاصی.
- عنوان متحرک.
- خطوط قابل تنظیم.
- Placeholderهای پویا.
- نمایش نام بازیکن.
- نمایش رنک و گروه.
- تعداد بازیکنان آنلاین.
- نمایش Ping و رنگ آن.
- نام World.
- نام سرور و GameMode.
- مختصات X، Y و Z.
- نمایش TPS و MSPT در صورت پشتیبانی سرور.
- نمایش موجودی با Vault.
- تنظیم سرعت آپدیت.
- خاموش و روشن کردن شخصی با `/sbtoggle`.

---

## 🎞️ سیستم انیمیشن

فایل `animations.yml` برای مدیریت انیمیشن‌ها استفاده می‌شود.

قابلیت‌ها:

- انیمیشن Header.
- انیمیشن Footer.
- انیمیشن عنوان Scoreboard.
- انیمیشن فریم‌به‌فریم.
- تنظیم سرعت و ترتیب فریم‌ها.

برای استفاده از انیمیشن تعریف‌شده می‌توان از فرمت `{anim:name}` در بخش‌های پشتیبانی‌شده استفاده کرد.

---

## 🔤 Placeholderهای داخلی

| Placeholder | کاربرد |
|---|---|
| `{player}` | نام بازیکن |
| `{displayname}` | نام نمایشی |
| `{rank}` | رنک بازیکن |
| `{group}` | گروه بازیکن |
| `{prefix}` | پیشوند بازیکن |
| `{suffix}` | پسوند بازیکن |
| `{name_color}` | رنگ نام بازیکن |
| `{online}` | تعداد آنلاین کل |
| `{max}` | ظرفیت سرور |
| `{online_world}` | آنلاین‌های جهان فعلی |
| `{ping}` | پینگ بازیکن |
| `{ping_color}` | رنگ پینگ |
| `{world}` | نام جهان |
| `{world_alias}` | نام اختصاصی جهان |
| `{server}` | نام سرور |
| `{gamemode}` | حالت بازی |
| `{x}` `{y}` `{z}` | مختصات بازیکن |
| `{balance}` | موجودی خام |
| `{balance_formatted}` | موجودی فرمت‌شده |
| `{balance_short}` | موجودی خلاصه‌شده |
| `{tps}` | TPS سرور |
| `{mspt}` | MSPT سرور |
| `{time}` | زمان فعلی |
| `{anim:name}` | اجرای انیمیشن تعریف‌شده |

---

## 🔌 پلاگین‌های جانبی

| پلاگین | کاربرد |
|---|---|
| **PlaceholderAPI** | استفاده از Placeholderهای خارجی |
| **LuckPerms** | دریافت Rank، Group، Prefix و Suffix |
| **Vault** | نمایش موجودی بازیکن |

این پلاگین‌ها اختیاری هستند و NYTRIX TAB بدون آن‌ها نیز کار می‌کند.

---

## 💬 دستورات

دستور اصلی: `/nytrix`

| دستور | پرمیشن | توضیحات |
|---|---|---|
| `/nytrix reload` | `nytrix.reload` | ریلود پنج فایل YAML |
| `/nytrix tab <on/off/toggle>` | `nytrix.toggle` | مدیریت وضعیت TAB |
| `/nytrix scoreboard <on/off/toggle>` | `nytrix.toggle` | مدیریت وضعیت Scoreboard |
| `/nytrix info` | `nytrix.info` | نمایش وضعیت ماژول‌ها و پلاگین‌های جانبی |
| `/sbtoggle` | `nytrix.scoreboard.toggle` | خاموش یا روشن کردن اسکوربورد شخصی |
| `/sbtoggle <on/off>` | `nytrix.scoreboard.toggle` | تعیین وضعیت اسکوربورد شخصی |

Aliasها: `/ntab`، `/nytrixtab` و `/togglesb`.

---

## 🔐 پرمیشن‌ها

| Permission | پیش‌فرض | کاربرد |
|---|---|---|
| `nytrix.admin` | OP | دسترسی مدیریتی |
| `nytrix.reload` | OP | ریلود کانفیگ |
| `nytrix.toggle` | OP | مدیریت وضعیت TAB و Scoreboard |
| `nytrix.info` | OP | مشاهده اطلاعات پلاگین |
| `nytrix.scoreboard.toggle` | همه | مدیریت اسکوربورد شخصی |

---

## ⚙️ فایل‌های کانفیگ

بعد از اولین اجرای پلاگین، پوشه زیر ساخته می‌شود:

```text
plugins/NytrixTab/
├── config.yml
├── tab.yml
├── scoreboard.yml
├── animations.yml
├── messages.yml
└── data.yml
```

| فایل | کاربرد |
|---|---|
| `config.yml` | تنظیمات اصلی و وضعیت پیش‌فرض ماژول‌ها |
| `tab.yml` | هدر، فوتر، فرمت نام و مرتب‌سازی TAB |
| `scoreboard.yml` | عنوان، خطوط و تنظیمات اسکوربورد |
| `animations.yml` | فریم‌ها و انیمیشن‌ها |
| `messages.yml` | پیام‌های پلاگین |
| `data.yml` | ذخیره وضعیت روشن/خاموش ماژول‌ها |

برای اعمال تغییرات:

```text
/nytrix reload
```

نیازی به ری‌استارت سرور نیست.

اگر یک فایل کانفیگ نامعتبر باشد، مقادیر معتبر قبلی آن حفظ می‌شوند.

---

## 📦 نصب

۱. مطمئن شوید سرور شما Paper 1.21+ و Java 21+ دارد.

۲. فایل `NytrixTab-1.0.0.jar` را در پوشه `plugins/` قرار دهید.

۳. سرور را اجرا یا ری‌استارت کنید.

۴. وارد پوشه `plugins/NytrixTab/` شوید.

۵. فایل‌های YAML را مطابق سلیقه خود تنظیم کنید.

۶. دستور زیر را اجرا کنید:

```text
/nytrix reload
```

---

## 🛠️ ساخت از سورس

پیش‌نیازها:

- Java 21+
- Maven 3.9+

دستورات ساخت:

```bash
git clone <repository-url>
cd nytrix-tab
mvn clean package
```

فایل خروجی:

```text
target/NytrixTab-1.0.0.jar
```

---

## ⚡ عملکرد و بهینه‌سازی

- یک Task تکرارشونده برای هر ماژول.
- ارسال فقط مقادیری که تغییر کرده‌اند.
- کش PlaceholderAPI و موجودی Vault برای هر بازیکن.
- محدودیت اندازه کش‌ها.
- پاک‌سازی اطلاعات بازیکن هنگام خروج.
- اجرای عملیات Bukkit و Scoreboard در Main Thread.
- استفاده از Async فقط برای کارهای امن مانند ذخیره فایل داده.
- پاک‌سازی اطلاعات بازیکنان هنگام Reload.

---

## ⚠️ نکات سازگاری

- نیازمند Java 21 یا جدیدتر.
- طراحی‌شده برای Paper 1.21+.
- اتصال‌های PlaceholderAPI، LuckPerms و Vault اختیاری هستند.
- مقدارهایی مانند TPS و MSPT ممکن است با توجه به پیاده‌سازی سرور متفاوت باشند.
- پیش از استفاده در سرور اصلی، پلاگین را روی نسخه دقیق سرور خود تست کنید.

---

<div align="center">

## 🚀 Quick Start / شروع سریع

### 📥 Install → ⚙️ Configure → 🔄 Reload → 🎮 Enjoy

**NYTRIX TAB — Customize Your Server.**

</div>
