package com.nytrix.tab;

import com.nytrix.tab.config.Settings;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Runtime state kept in data.yml: the in-game module switches and the players who hid
 * their scoreboard. The file is written asynchronously, from a string snapshot.
 */
public final class StateStore {

    private final NytrixTabPlugin plugin;
    private final File file;
    private Boolean tab;
    private Boolean scoreboard;
    private final Set<UUID> hiddenScoreboards = new HashSet<>();

    public StateStore(NytrixTabPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        tab = yaml.contains("modules.tab") ? yaml.getBoolean("modules.tab") : null;
        scoreboard = yaml.contains("modules.scoreboard") ? yaml.getBoolean("modules.scoreboard") : null;
        hiddenScoreboards.clear();
        for (String id : yaml.getStringList("hidden-scoreboards")) {
            try {
                hiddenScoreboards.add(UUID.fromString(id));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("data.yml: '" + id + "' is not a valid UUID and was ignored.");
            }
        }
    }

    public boolean isTabEnabled(Settings settings) {
        return tab != null ? tab : settings.tabDefault();
    }

    public boolean isScoreboardEnabled(Settings settings) {
        return scoreboard != null ? scoreboard : settings.scoreboardDefault();
    }

    public void setTab(boolean enabled) {
        tab = enabled;
        saveAsync();
    }

    public void setScoreboard(boolean enabled) {
        scoreboard = enabled;
        saveAsync();
    }

    public boolean isScoreboardHidden(UUID uuid) {
        return hiddenScoreboards.contains(uuid);
    }

    public void setScoreboardHidden(UUID uuid, boolean hidden) {
        boolean changed = hidden ? hiddenScoreboards.add(uuid) : hiddenScoreboards.remove(uuid);
        if (changed) {
            saveAsync();
        }
    }

    private String snapshot() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().header("Runtime state managed by NYTRIX TAB. Do not edit while the server is running.");
        if (tab != null) {
            yaml.set("modules.tab", tab);
        }
        if (scoreboard != null) {
            yaml.set("modules.scoreboard", scoreboard);
        }
        List<String> hidden = hiddenScoreboards.stream().map(UUID::toString).sorted().toList();
        yaml.set("hidden-scoreboards", hidden);
        return yaml.saveToString();
    }

    public void saveAsync() {
        String data = snapshot();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> write(data));
    }

    public void saveNow() {
        write(snapshot());
    }

    private synchronized void write(String data) {
        try {
            Files.createDirectories(file.getParentFile().toPath());
            Files.writeString(file.toPath(), data, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.WARNING, "Could not write data.yml: " + ex.getMessage(), ex);
        }
    }
}
