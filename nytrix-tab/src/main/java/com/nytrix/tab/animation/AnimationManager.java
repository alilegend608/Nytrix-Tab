package com.nytrix.tab.animation;

import com.nytrix.tab.NytrixTabPlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Frame based animations from animations.yml. The current frame is derived from the
 * server tick, so there is no per-player state and no task of its own.
 */
public final class AnimationManager {

    private record Animation(int interval, List<String> frames) {
    }

    private final NytrixTabPlugin plugin;
    private volatile Map<String, Animation> animations = Map.of();

    public AnimationManager(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        YamlConfiguration yaml = plugin.configs().animations();
        Map<String, Animation> next = new HashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("animations");
        if (root != null) {
            for (String name : root.getKeys(false)) {
                ConfigurationSection s = root.getConfigurationSection(name);
                if (s == null) {
                    plugin.getLogger().warning("animations.yml: '" + name + "' must be a section with 'interval' and 'frames'.");
                    continue;
                }
                List<String> frames = s.getStringList("frames");
                if (frames.isEmpty()) {
                    plugin.getLogger().warning("animations.yml: animation '" + name + "' has no frames and is ignored.");
                    continue;
                }
                int interval = s.getInt("interval", 5);
                if (interval < 1) {
                    plugin.getLogger().warning("animations.yml: animation '" + name + "' has interval " + interval
                            + ", it must be at least 1. Using 1.");
                    interval = 1;
                }
                next.put(name.toLowerCase(Locale.ROOT), new Animation(interval, List.copyOf(frames)));
            }
        }
        animations = Map.copyOf(next);
    }

    /** Current frame of an animation, or null when the animation does not exist. */
    public String frame(String name) {
        Animation animation = animations.get(name.toLowerCase(Locale.ROOT));
        if (animation == null) {
            return null;
        }
        int index = (Bukkit.getCurrentTick() / animation.interval()) % animation.frames().size();
        return animation.frames().get(index);
    }

    public int count() {
        return animations.size();
    }
}
