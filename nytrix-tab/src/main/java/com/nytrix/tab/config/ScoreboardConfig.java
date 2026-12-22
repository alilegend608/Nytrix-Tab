package com.nytrix.tab.config;

import com.nytrix.tab.board.PlayerBoard;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/** Parsed view of scoreboard.yml. */
public final class ScoreboardConfig {

    public record Profile(String key, int priority, String permission, Set<String> worlds,
                          String title, List<String> lines) {

        public boolean matches(Player player) {
            if (!permission.isEmpty() && !player.hasPermission(permission)) {
                return false;
            }
            return worlds.isEmpty() || worlds.contains(player.getWorld().getName().toLowerCase(Locale.ROOT));
        }
    }

    private final int updateInterval;
    private final boolean hideNumbers;
    private final Set<String> disabledWorlds = new HashSet<>();
    private final Map<String, Profile> profiles = new LinkedHashMap<>();
    private final List<Profile> ordered = new ArrayList<>();
    private final Profile defaultProfile;

    private ScoreboardConfig(FileConfiguration c, Logger log) {
        updateInterval = Math.max(1, c.getInt("update-interval", 5));
        hideNumbers = c.getBoolean("hide-numbers", true);
        for (String w : c.getStringList("disabled-worlds")) {
            disabledWorlds.add(w.toLowerCase(Locale.ROOT));
        }

        ConfigurationSection ps = c.getConfigurationSection("profiles");
        if (ps != null) {
            for (String key : ps.getKeys(false)) {
                ConfigurationSection s = ps.getConfigurationSection(key);
                if (s == null) {
                    log.warning("scoreboard.yml: profiles." + key + " must be a section. Skipped.");
                    continue;
                }
                List<String> lines = new ArrayList<>(s.getStringList("lines"));
                if (lines.size() > PlayerBoard.MAX_LINES) {
                    log.warning("scoreboard.yml: profiles." + key + " has " + lines.size()
                            + " lines, Minecraft only shows " + PlayerBoard.MAX_LINES + ". Extra lines are ignored.");
                    lines = new ArrayList<>(lines.subList(0, PlayerBoard.MAX_LINES));
                }
                Set<String> worlds = new HashSet<>();
                for (String w : s.getStringList("worlds")) {
                    worlds.add(w.toLowerCase(Locale.ROOT));
                }
                Profile profile = new Profile(key, s.getInt("priority", 0), s.getString("permission", ""),
                        Set.copyOf(worlds), s.getString("title", "NYTRIX"), List.copyOf(lines));
                profiles.put(key.toLowerCase(Locale.ROOT), profile);
                ordered.add(profile);
            }
        }
        ordered.sort(Comparator.comparingInt(Profile::priority).reversed());

        String defKey = c.getString("default-profile", "default").toLowerCase(Locale.ROOT);
        Profile def = profiles.get(defKey);
        if (def == null) {
            if (!ordered.isEmpty()) {
                def = ordered.get(ordered.size() - 1);
                log.warning("scoreboard.yml: default-profile '" + defKey + "' does not exist. Using '"
                        + def.key() + "' instead.");
            } else {
                log.warning("scoreboard.yml: no profile is defined. An empty scoreboard is used.");
                def = new Profile("default", 0, "", Set.of(), "NYTRIX", List.of());
            }
        }
        defaultProfile = def;
    }

    public static ScoreboardConfig from(FileConfiguration config, Logger log) {
        return new ScoreboardConfig(config, log);
    }

    public Profile select(Player player) {
        for (Profile profile : ordered) {
            if (profile.matches(player)) {
                return profile;
            }
        }
        return defaultProfile;
    }

    public boolean isWorldDisabled(String world) {
        return disabledWorlds.contains(world.toLowerCase(Locale.ROOT));
    }

    public int updateInterval() {
        return updateInterval;
    }

    public boolean hideNumbers() {
        return hideNumbers;
    }
}
