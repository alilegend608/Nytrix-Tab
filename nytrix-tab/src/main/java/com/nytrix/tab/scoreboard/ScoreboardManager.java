package com.nytrix.tab.scoreboard;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.board.PlayerBoard;
import com.nytrix.tab.config.ScoreboardConfig;
import com.nytrix.tab.text.PlaceholderEngine;
import com.nytrix.tab.text.PlayerContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the sidebar scoreboard: per-world and per-permission profiles, animated title and
 * dynamic lines. Every player gets a private scoreboard so lines can differ per player.
 */
public final class ScoreboardManager {

    private final NytrixTabPlugin plugin;
    private BukkitTask task;
    private boolean active;

    public ScoreboardManager(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isActive() {
        return active;
    }

    public void start() {
        if (active || !plugin.state().isScoreboardEnabled(plugin.settings())) {
            return;
        }
        active = true;
        int interval = plugin.scoreboardConfig().updateInterval();
        tickAll();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tickAll, interval, interval);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (active) {
            for (PlayerBoard board : plugin.boards().all()) {
                board.clearSidebar();
            }
        }
        active = false;
    }

    private void tickAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                update(player);
            } catch (RuntimeException ex) {
                plugin.getLogger().warning("Scoreboard update failed for " + player.getName() + ": " + ex);
                if (plugin.settings().debug()) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public void update(Player player) {
        if (!active) {
            return;
        }
        ScoreboardConfig cfg = plugin.scoreboardConfig();
        PlayerBoard board = plugin.boards().ensure(player);
        if (board == null) {
            return;
        }
        if (plugin.state().isScoreboardHidden(player.getUniqueId())
                || cfg.isWorldDisabled(player.getWorld().getName())) {
            board.clearSidebar();
            return;
        }
        ScoreboardConfig.Profile profile = cfg.select(player);
        PlaceholderEngine engine = plugin.placeholders();
        PlayerContext ctx = new PlayerContext(plugin, player);

        String title = engine.resolve(ctx, profile.title());
        List<String> lines = new ArrayList<>(profile.lines().size());
        for (String line : profile.lines()) {
            lines.add(engine.resolve(ctx, line));
        }
        board.updateSidebar(title, lines, cfg.hideNumbers());
    }

    public void onJoin(Player player) {
        update(player);
    }
}
