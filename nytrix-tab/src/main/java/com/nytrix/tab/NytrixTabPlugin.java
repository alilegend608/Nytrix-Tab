package com.nytrix.tab;

import com.nytrix.tab.animation.AnimationManager;
import com.nytrix.tab.board.BoardRegistry;
import com.nytrix.tab.command.NytrixCommand;
import com.nytrix.tab.command.ScoreboardToggleCommand;
import com.nytrix.tab.config.ConfigManager;
import com.nytrix.tab.config.ScoreboardConfig;
import com.nytrix.tab.config.Settings;
import com.nytrix.tab.config.TabConfig;
import com.nytrix.tab.hook.HookManager;
import com.nytrix.tab.listener.PlayerListener;
import com.nytrix.tab.rank.RankService;
import com.nytrix.tab.scoreboard.ScoreboardManager;
import com.nytrix.tab.tab.TabManager;
import com.nytrix.tab.text.PlaceholderEngine;
import com.nytrix.tab.text.Text;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/** NYTRIX TAB: composition root. Wires the managers together and handles reloads. */
public final class NytrixTabPlugin extends JavaPlugin {

    private ConfigManager configs;
    private StateStore state;
    private Settings settings;
    private TabConfig tabConfig;
    private ScoreboardConfig scoreboardConfig;
    private Messages messages;
    private HookManager hooks;
    private AnimationManager animations;
    private RankService ranks;
    private PlaceholderEngine placeholders;
    private BoardRegistry boards;
    private TabManager tab;
    private ScoreboardManager scoreboard;

    @Override
    public void onEnable() {
        configs = new ConfigManager(this);
        state = new StateStore(this);
        state.load();
        messages = new Messages(this);
        hooks = new HookManager(this);
        animations = new AnimationManager(this);
        ranks = new RankService(this);
        placeholders = new PlaceholderEngine(this);
        boards = new BoardRegistry(this);
        tab = new TabManager(this);
        scoreboard = new ScoreboardManager(this);
        boards.onCreate(tab::syncViewer);

        List<String> problems = reloadFiles();
        restartModules(true, true);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        register("nytrix", new NytrixCommand(this));
        register("sbtoggle", new ScoreboardToggleCommand(this));

        // Players already online (for example after /reload).
        for (Player player : getServer().getOnlinePlayers()) {
            handleJoin(player);
        }
        getLogger().info("NYTRIX TAB enabled. TAB: " + (tab.isActive() ? "on" : "off")
                + ", Scoreboard: " + (scoreboard.isActive() ? "on" : "off")
                + (problems.isEmpty() ? "" : " (" + problems.size() + " file problem(s), see above)"));
    }

    @Override
    public void onDisable() {
        if (tab != null) {
            tab.stop();
        }
        if (scoreboard != null) {
            scoreboard.stop();
        }
        if (boards != null) {
            boards.releaseAll();
        }
        if (state != null) {
            state.saveNow();
        }
        getServer().getScheduler().cancelTasks(this);
    }

    private void register(String name, org.bukkit.command.TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' is missing from plugin.yml, it cannot be registered.");
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    // ------------------------------------------------------------------ reload & modules

    /** Reloads every YAML file and restarts both modules. Returns the list of problems. */
    public List<String> reloadAll() {
        List<String> problems = reloadFiles();
        placeholders.clearCache();
        restartModules(true, true);
        return problems;
    }

    private List<String> reloadFiles() {
        List<String> problems = new ArrayList<>(configs.loadAll());
        settings = Settings.from(configs.config(), getLogger());
        Text.setLegacy(settings.legacyColors());

        try {
            tabConfig = TabConfig.from(configs.tab(), getLogger());
        } catch (RuntimeException ex) {
            problems.add("tab.yml: " + ex);
            getLogger().severe("tab.yml contains invalid values: " + ex);
            if (tabConfig == null) {
                tabConfig = TabConfig.from(new org.bukkit.configuration.file.YamlConfiguration(), getLogger());
            }
        }
        try {
            scoreboardConfig = ScoreboardConfig.from(configs.scoreboard(), getLogger());
        } catch (RuntimeException ex) {
            problems.add("scoreboard.yml: " + ex);
            getLogger().severe("scoreboard.yml contains invalid values: " + ex);
            if (scoreboardConfig == null) {
                scoreboardConfig = ScoreboardConfig.from(new org.bukkit.configuration.file.YamlConfiguration(), getLogger());
            }
        }
        messages.reload();
        animations.reload();
        hooks.reload();
        return problems;
    }

    private void restartModules(boolean restartTab, boolean restartScoreboard) {
        if (restartTab) {
            tab.stop();
        }
        if (restartScoreboard) {
            scoreboard.stop();
        }
        tab.start();
        scoreboard.start();
        if (!tab.needsBoard() && !scoreboard.isActive()) {
            boards.releaseAll();
        }
    }

    /** Switches a module on or off in-game and remembers the choice in data.yml. */
    public void setModuleEnabled(String module, boolean enabled) {
        if (module.equals("tab")) {
            state.setTab(enabled);
            restartModules(true, false);
        } else {
            state.setScoreboard(enabled);
            restartModules(false, true);
        }
    }

    // ------------------------------------------------------------------ player lifecycle

    public void handleJoin(Player player) {
        tab.onJoin(player);
        scoreboard.onJoin(player);
    }

    public void handleWorldChange(Player player) {
        tab.onWorldChange(player);
        scoreboard.update(player);
    }

    public void handleQuit(Player player) {
        tab.onQuit(player);
        boards.remove(player.getUniqueId());
        placeholders.forget(player.getUniqueId());
        hooks.forget(player.getUniqueId());
    }

    // ------------------------------------------------------------------ accessors

    public ConfigManager configs() {
        return configs;
    }

    public StateStore state() {
        return state;
    }

    public Settings settings() {
        return settings;
    }

    public TabConfig tabConfig() {
        return tabConfig;
    }

    public ScoreboardConfig scoreboardConfig() {
        return scoreboardConfig;
    }

    public Messages messages() {
        return messages;
    }

    public HookManager hooks() {
        return hooks;
    }

    public AnimationManager animations() {
        return animations;
    }

    public RankService ranks() {
        return ranks;
    }

    public PlaceholderEngine placeholders() {
        return placeholders;
    }

    public BoardRegistry boards() {
        return boards;
    }

    public TabManager tab() {
        return tab;
    }

    public ScoreboardManager scoreboard() {
        return scoreboard;
    }
}
