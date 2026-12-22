package com.nytrix.tab.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

/** Parsed view of config.yml. */
public final class Settings {

    public record PingColor(int max, String color) {
    }

    private final String serverName;
    private final boolean tabDefault;
    private final boolean scoreboardDefault;
    private final boolean legacyColors;
    private final Map<String, String> worldAliases = new HashMap<>();
    private final List<PingColor> pingColors = new ArrayList<>();
    private final String pingFallback;
    private final DateTimeFormatter timeFormat;
    private final String balanceUnavailable;
    private final boolean papiEnabled;
    private final boolean luckPermsEnabled;
    private final boolean vaultEnabled;
    private final int placeholderCacheTicks;
    private final int balanceCacheTicks;
    private final boolean forceScoreboard;
    private final boolean debug;

    private Settings(FileConfiguration c, Logger log) {
        serverName = c.getString("server-name", "Nytrix");
        tabDefault = c.getBoolean("modules.tab", true);
        scoreboardDefault = c.getBoolean("modules.scoreboard", true);
        legacyColors = c.getBoolean("legacy-colors", true);

        ConfigurationSection aliases = c.getConfigurationSection("world-aliases");
        if (aliases != null) {
            for (String key : aliases.getKeys(false)) {
                worldAliases.put(key.toLowerCase(Locale.ROOT), aliases.getString(key, key));
            }
        }

        ConfigurationSection colors = c.getConfigurationSection("ping.colors");
        if (colors != null) {
            for (String key : colors.getKeys(false)) {
                ConfigurationSection entry = colors.getConfigurationSection(key);
                if (entry == null) {
                    log.warning("config.yml: ping.colors." + key + " must be a section with 'max' and 'color'.");
                    continue;
                }
                pingColors.add(new PingColor(entry.getInt("max", 100), entry.getString("color", "<white>")));
            }
            pingColors.sort(Comparator.comparingInt(PingColor::max));
        }
        pingFallback = c.getString("ping.fallback-color", "<dark_red>");

        DateTimeFormatter formatter;
        String pattern = c.getString("time-format", "HH:mm");
        try {
            formatter = DateTimeFormatter.ofPattern(pattern);
        } catch (IllegalArgumentException ex) {
            log.warning("config.yml: time-format '" + pattern + "' is not a valid pattern ("
                    + ex.getMessage() + "). Using HH:mm.");
            formatter = DateTimeFormatter.ofPattern("HH:mm");
        }
        timeFormat = formatter;

        balanceUnavailable = c.getString("placeholders.balance-unavailable", "N/A");
        papiEnabled = c.getBoolean("integrations.placeholderapi", true);
        luckPermsEnabled = c.getBoolean("integrations.luckperms", true);
        vaultEnabled = c.getBoolean("integrations.vault", true);
        placeholderCacheTicks = Math.max(0, c.getInt("performance.placeholder-cache-ticks", 10));
        balanceCacheTicks = Math.max(0, c.getInt("performance.balance-cache-ticks", 100));
        forceScoreboard = c.getBoolean("performance.force-scoreboard", true);
        debug = c.getBoolean("debug", false);
    }

    public static Settings from(FileConfiguration config, Logger log) {
        return new Settings(config, log);
    }

    public String pingColor(int ping) {
        for (PingColor pc : pingColors) {
            if (ping <= pc.max()) {
                return pc.color();
            }
        }
        return pingFallback;
    }

    public String worldAlias(String world) {
        return worldAliases.getOrDefault(world.toLowerCase(Locale.ROOT), world);
    }

    public String serverName() {
        return serverName;
    }

    public boolean tabDefault() {
        return tabDefault;
    }

    public boolean scoreboardDefault() {
        return scoreboardDefault;
    }

    public boolean legacyColors() {
        return legacyColors;
    }

    public DateTimeFormatter timeFormat() {
        return timeFormat;
    }

    public String balanceUnavailable() {
        return balanceUnavailable;
    }

    public boolean papiEnabled() {
        return papiEnabled;
    }

    public boolean luckPermsEnabled() {
        return luckPermsEnabled;
    }

    public boolean vaultEnabled() {
        return vaultEnabled;
    }

    public int placeholderCacheTicks() {
        return placeholderCacheTicks;
    }

    public int balanceCacheTicks() {
        return balanceCacheTicks;
    }

    public boolean forceScoreboard() {
        return forceScoreboard;
    }

    public boolean debug() {
        return debug;
    }
}
