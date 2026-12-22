package com.nytrix.tab.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

/** Parsed view of tab.yml. */
public final class TabConfig {

    public record Group(String key, int priority, String permission, String display, String prefix,
                        String suffix, String nameColor, String nametagPrefix, String nametagSuffix,
                        int order) {
        Group withOrder(int newOrder) {
            return new Group(key, priority, permission, display, prefix, suffix, nameColor,
                    nametagPrefix, nametagSuffix, newOrder);
        }
    }

    public record Layout(String name, List<String> header, List<String> footer, String playerFormat) {
    }

    private static final String DEFAULT_FORMAT = "{prefix}{name_color}{player}{suffix}";

    private final int refreshInterval;
    private final boolean playerListEnabled;
    private final boolean sortingEnabled;
    private final List<String> sortOrder = new ArrayList<>();
    private final List<String> worldOrder = new ArrayList<>();
    private final boolean nametagsEnabled;
    private final String rankSource;
    private final boolean luckPermsMeta;
    private final Map<String, Group> groups = new LinkedHashMap<>();
    private final List<Group> sortedGroups = new ArrayList<>();
    private final Group defaultGroup;
    private final Layout defaultLayout;
    private final Map<String, Layout> worldLayouts = new HashMap<>();

    private TabConfig(FileConfiguration c, Logger log) {
        refreshInterval = Math.max(1, c.getInt("refresh-interval", 10));
        playerListEnabled = c.getBoolean("player-list.enabled", true);
        sortingEnabled = c.getBoolean("sorting.enabled", true);
        for (String s : c.getStringList("sorting.order")) {
            String key = s.toLowerCase(Locale.ROOT);
            if (key.equals("world") || key.equals("rank")) {
                sortOrder.add(key);
            } else {
                log.warning("tab.yml: sorting.order contains unknown criteria '" + s + "' (use world or rank).");
            }
        }
        for (String w : c.getStringList("sorting.world-order")) {
            worldOrder.add(w.toLowerCase(Locale.ROOT));
        }
        nametagsEnabled = c.getBoolean("nametags.enabled", false);
        String source = c.getString("rank-source", "AUTO").toUpperCase(Locale.ROOT);
        if (!source.equals("AUTO") && !source.equals("LUCKPERMS") && !source.equals("PERMISSION")) {
            log.warning("tab.yml: rank-source '" + source + "' is invalid (AUTO, LUCKPERMS or PERMISSION). Using AUTO.");
            source = "AUTO";
        }
        rankSource = source;
        luckPermsMeta = c.getBoolean("luckperms-meta", false);

        // --- groups ---
        List<Group> raw = new ArrayList<>();
        ConfigurationSection gs = c.getConfigurationSection("groups");
        if (gs != null) {
            for (String key : gs.getKeys(false)) {
                ConfigurationSection s = gs.getConfigurationSection(key);
                if (s == null) {
                    log.warning("tab.yml: groups." + key + " must be a section. Skipped.");
                    continue;
                }
                String prefix = s.getString("prefix", "");
                String suffix = s.getString("suffix", "");
                raw.add(new Group(key.toLowerCase(Locale.ROOT), s.getInt("priority", 100),
                        s.getString("permission", ""), s.getString("display", key), prefix, suffix,
                        s.getString("name-color", "<white>"),
                        s.getString("nametag-prefix", prefix), s.getString("nametag-suffix", suffix), 0));
            }
        }
        raw.sort(Comparator.comparingInt(Group::priority));
        for (int i = 0; i < raw.size(); i++) {
            Group g = raw.get(i).withOrder(i);
            groups.put(g.key(), g);
            sortedGroups.add(g);
        }
        String defKey = c.getString("default-group", "default").toLowerCase(Locale.ROOT);
        Group def = groups.get(defKey);
        if (def == null) {
            log.warning("tab.yml: default-group '" + defKey + "' does not exist in groups. A built-in fallback is used.");
            def = new Group(defKey, 1000, "", "Member", "", "", "<white>", "", "", raw.size());
            groups.put(def.key(), def);
        }
        defaultGroup = def;

        // --- layouts ---
        Map<String, Layout> layouts = new HashMap<>();
        ConfigurationSection ls = c.getConfigurationSection("layouts");
        if (ls != null) {
            for (String key : ls.getKeys(false)) {
                ConfigurationSection s = ls.getConfigurationSection(key);
                if (s == null) {
                    log.warning("tab.yml: layouts." + key + " must be a section. Skipped.");
                    continue;
                }
                layouts.put(key.toLowerCase(Locale.ROOT), new Layout(key, List.copyOf(s.getStringList("header")),
                        List.copyOf(s.getStringList("footer")), s.getString("player-format", DEFAULT_FORMAT)));
            }
        }
        Layout defLayout = layouts.get("default");
        if (defLayout == null) {
            log.warning("tab.yml: layouts.default is missing. An empty layout is used.");
            defLayout = new Layout("default", List.of(), List.of(), DEFAULT_FORMAT);
        }
        defaultLayout = defLayout;
        ConfigurationSection wl = c.getConfigurationSection("world-layouts");
        if (wl != null) {
            for (String world : wl.getKeys(false)) {
                String layoutName = wl.getString(world, "default");
                Layout layout = layouts.get(layoutName.toLowerCase(Locale.ROOT));
                if (layout == null) {
                    log.warning("tab.yml: world-layouts." + world + " points to unknown layout '" + layoutName
                            + "'. The default layout is used for that world.");
                    continue;
                }
                worldLayouts.put(world.toLowerCase(Locale.ROOT), layout);
            }
        }
    }

    public static TabConfig from(FileConfiguration config, Logger log) {
        return new TabConfig(config, log);
    }

    public Layout layoutFor(String world) {
        return worldLayouts.getOrDefault(world.toLowerCase(Locale.ROOT), defaultLayout);
    }

    /** Name of the scoreboard team that decides the position of a player in the TAB list. */
    public String teamName(String world, Group group) {
        StringBuilder sb = new StringBuilder("ntx");
        for (String criteria : sortOrder) {
            switch (criteria) {
                case "world" -> sb.append(String.format(Locale.ROOT, "%02d", worldIndex(world)));
                case "rank" -> sb.append(String.format(Locale.ROOT, "%03d", Math.min(group.order(), 999)));
                default -> {
                }
            }
        }
        if (nametagsEnabled && !sortOrder.contains("rank")) {
            sb.append(String.format(Locale.ROOT, "%03d", Math.min(group.order(), 999)));
        }
        return sb.toString();
    }

    private int worldIndex(String world) {
        int idx = worldOrder.indexOf(world.toLowerCase(Locale.ROOT));
        return idx >= 0 ? Math.min(idx, 98) : 99;
    }

    public int refreshInterval() {
        return refreshInterval;
    }

    public boolean playerListEnabled() {
        return playerListEnabled;
    }

    public boolean sortingEnabled() {
        return sortingEnabled;
    }

    public boolean nametagsEnabled() {
        return nametagsEnabled;
    }

    public String rankSource() {
        return rankSource;
    }

    public boolean luckPermsMeta() {
        return luckPermsMeta;
    }

    public Map<String, Group> groups() {
        return groups;
    }

    public List<Group> sortedGroups() {
        return sortedGroups;
    }

    public Group defaultGroup() {
        return defaultGroup;
    }
}
