package com.nytrix.tab.config;

import com.nytrix.tab.NytrixTabPlugin;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

/**
 * Loads and validates the five YAML files. A file that cannot be parsed keeps its
 * previous (or bundled default) values so a typo never breaks a running server.
 */
public final class ConfigManager {

    public enum FileId {
        CONFIG("config.yml"),
        TAB("tab.yml"),
        SCOREBOARD("scoreboard.yml"),
        ANIMATIONS("animations.yml"),
        MESSAGES("messages.yml");

        private final String fileName;

        FileId(String fileName) {
            this.fileName = fileName;
        }

        public String fileName() {
            return fileName;
        }
    }

    private final NytrixTabPlugin plugin;
    private final Map<FileId, YamlConfiguration> loaded = new EnumMap<>(FileId.class);

    public ConfigManager(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    /** Loads every file. Returns one human readable line per problem (empty = all good). */
    public List<String> loadAll() {
        List<String> problems = new ArrayList<>();
        for (FileId id : FileId.values()) {
            String problem = load(id);
            if (problem != null) {
                problems.add(problem);
            }
        }
        return problems;
    }

    private String load(FileId id) {
        File file = new File(plugin.getDataFolder(), id.fileName);
        if (!file.exists()) {
            plugin.saveResource(id.fileName, false);
        }
        YamlConfiguration defaults = readBundledDefaults(id);
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(file);
        } catch (IOException | InvalidConfigurationException ex) {
            String firstLine = String.valueOf(ex.getMessage()).lines().findFirst().orElse("unknown error");
            plugin.getLogger().log(Level.SEVERE,
                    "Could not read " + id.fileName + ": " + ex.getMessage()
                            + " | Fix the file and run /nytrix reload. The previous values stay active.");
            if (!loaded.containsKey(id)) {
                loaded.put(id, defaults);
            }
            return id.fileName + ": " + firstLine;
        }
        yaml.setDefaults(defaults);
        loaded.put(id, yaml);
        return null;
    }

    private YamlConfiguration readBundledDefaults(FileId id) {
        try (InputStream in = plugin.getResource(id.fileName)) {
            if (in == null) {
                return new YamlConfiguration();
            }
            return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            plugin.getLogger().log(Level.WARNING, "Could not read bundled default " + id.fileName, ex);
            return new YamlConfiguration();
        }
    }

    public YamlConfiguration get(FileId id) {
        YamlConfiguration yaml = loaded.get(id);
        return yaml != null ? yaml : new YamlConfiguration();
    }

    public YamlConfiguration config() {
        return get(FileId.CONFIG);
    }

    public YamlConfiguration tab() {
        return get(FileId.TAB);
    }

    public YamlConfiguration scoreboard() {
        return get(FileId.SCOREBOARD);
    }

    public YamlConfiguration animations() {
        return get(FileId.ANIMATIONS);
    }

    public YamlConfiguration messages() {
        return get(FileId.MESSAGES);
    }
}
