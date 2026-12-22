package com.nytrix.tab.text;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.config.Settings;
import com.nytrix.tab.hook.EconomyProvider;
import com.nytrix.tab.hook.PlaceholderProvider;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves the built-in {placeholders}, {anim:name} animations and (optionally) the
 * %placeholders% of PlaceholderAPI. PlaceholderAPI results are cached per player.
 */
public final class PlaceholderEngine {

    private static final Pattern TOKEN = Pattern.compile("\\{([A-Za-z0-9_:.\\-]+)}");
    private static final int MAX_CACHE_PER_PLAYER = 128;
    private static final int MAX_LOGGED_ERRORS = 5;

    private record Cached(String value, int expiresAtTick) {
    }

    private final NytrixTabPlugin plugin;
    private final Map<UUID, Map<String, Cached>> papiCache = new HashMap<>();
    private int loggedErrors;

    public PlaceholderEngine(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public String resolve(PlayerContext ctx, String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String out = text;
        // Up to three passes so animation frames may contain other placeholders.
        for (int pass = 0; pass < 3 && out.indexOf('{') >= 0; pass++) {
            String next = replaceTokens(ctx, out);
            if (next.equals(out)) {
                break;
            }
            out = next;
        }
        if (out.indexOf('%') >= 0) {
            out = applyPapi(ctx.player(), out);
        }
        return out;
    }

    private String replaceTokens(PlayerContext ctx, String text) {
        Matcher m = TOKEN.matcher(text);
        if (!m.find()) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length() + 16);
        do {
            String value = lookup(ctx, m.group(1));
            m.appendReplacement(sb, Matcher.quoteReplacement(value != null ? value : m.group()));
        } while (m.find());
        m.appendTail(sb);
        return sb.toString();
    }

    private String lookup(PlayerContext ctx, String key) {
        Player p = ctx.player();
        Settings settings = plugin.settings();
        if (key.startsWith("anim:")) {
            return plugin.animations().frame(key.substring(5));
        }
        return switch (key) {
            case "player", "name" -> p.getName();
            case "displayname" -> Text.escape(PlainTextComponentSerializer.plainText().serialize(p.displayName()));
            case "rank" -> ctx.rank().display();
            case "group" -> ctx.rank().groupKey();
            case "prefix" -> ctx.rank().prefix();
            case "suffix" -> ctx.rank().suffix();
            case "name_color" -> ctx.rank().nameColor();
            case "online" -> String.valueOf(Bukkit.getOnlinePlayers().size());
            case "max" -> String.valueOf(Bukkit.getMaxPlayers());
            case "online_world" -> String.valueOf(p.getWorld().getPlayerCount());
            case "ping" -> String.valueOf(p.getPing());
            case "ping_color" -> settings.pingColor(p.getPing());
            case "world" -> p.getWorld().getName();
            case "world_alias" -> settings.worldAlias(p.getWorld().getName());
            case "server" -> settings.serverName();
            case "gamemode" -> capitalize(p.getGameMode().name());
            case "x" -> String.valueOf(location(p).getBlockX());
            case "y" -> String.valueOf(location(p).getBlockY());
            case "z" -> String.valueOf(location(p).getBlockZ());
            case "tps" -> String.format(Locale.ROOT, "%.1f", Math.min(20.0, Bukkit.getTPS()[0]));
            case "mspt" -> String.format(Locale.ROOT, "%.1f", Bukkit.getAverageTickTime());
            case "time" -> ZonedDateTime.now().format(settings.timeFormat());
            case "balance" -> balance(ctx, Kind.PLAIN);
            case "balance_formatted" -> balance(ctx, Kind.FORMATTED);
            case "balance_short" -> balance(ctx, Kind.SHORT);
            default -> null;
        };
    }

    private enum Kind { PLAIN, FORMATTED, SHORT }

    private String balance(PlayerContext ctx, Kind kind) {
        Double value = ctx.balance();
        if (value == null) {
            return plugin.settings().balanceUnavailable();
        }
        return switch (kind) {
            case PLAIN -> String.format(Locale.ROOT, "%,.2f", value);
            case SHORT -> shorten(value);
            case FORMATTED -> {
                EconomyProvider economy = plugin.hooks().economy();
                yield economy != null ? economy.format(value) : String.format(Locale.ROOT, "%,.2f", value);
            }
        };
    }

    private static String shorten(double v) {
        double abs = Math.abs(v);
        if (abs >= 1_000_000_000_000.0) {
            return String.format(Locale.ROOT, "%.1fT", v / 1_000_000_000_000.0);
        }
        if (abs >= 1_000_000_000.0) {
            return String.format(Locale.ROOT, "%.1fB", v / 1_000_000_000.0);
        }
        if (abs >= 1_000_000.0) {
            return String.format(Locale.ROOT, "%.1fM", v / 1_000_000.0);
        }
        if (abs >= 1_000.0) {
            return String.format(Locale.ROOT, "%.1fK", v / 1_000.0);
        }
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static Location location(Player p) {
        return p.getLocation();
    }

    private static String capitalize(String s) {
        String lower = s.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private String applyPapi(Player player, String text) {
        PlaceholderProvider papi = plugin.hooks().papi();
        if (papi == null) {
            return text;
        }
        int ttl = plugin.settings().placeholderCacheTicks();
        if (ttl <= 0) {
            return callPapi(papi, player, text);
        }
        Map<String, Cached> cache = papiCache.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());
        int now = Bukkit.getCurrentTick();
        Cached cached = cache.get(text);
        if (cached != null && cached.expiresAtTick() > now) {
            return cached.value();
        }
        String value = callPapi(papi, player, text);
        if (cache.size() >= MAX_CACHE_PER_PLAYER) {
            cache.clear();
        }
        cache.put(text, new Cached(value, now + ttl));
        return value;
    }

    private String callPapi(PlaceholderProvider papi, Player player, String text) {
        try {
            return papi.apply(player, text);
        } catch (RuntimeException ex) {
            if (loggedErrors < MAX_LOGGED_ERRORS) {
                loggedErrors++;
                plugin.getLogger().warning("PlaceholderAPI failed to resolve \"" + text + "\" for "
                        + player.getName() + ": " + ex);
            }
            return text;
        }
    }

    /** Drops every cached value of a player (called on quit). */
    public void forget(UUID uuid) {
        papiCache.remove(uuid);
    }

    public void clearCache() {
        papiCache.clear();
    }
}
