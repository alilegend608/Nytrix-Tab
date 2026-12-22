package com.nytrix.tab.tab;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.board.BoardRegistry;
import com.nytrix.tab.board.PlayerBoard;
import com.nytrix.tab.config.TabConfig;
import com.nytrix.tab.text.PlaceholderEngine;
import com.nytrix.tab.text.PlayerContext;
import com.nytrix.tab.text.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages the TAB list: animated header/footer, custom player names and sorting.
 * Only values that actually changed are sent to the client.
 */
public final class TabManager {

    private static final class TabState {
        String header;
        String footer;
        String name;
    }

    private record SortEntry(String playerName, String team, TabConfig.Group group) {
    }

    private final NytrixTabPlugin plugin;
    private final Map<UUID, TabState> states = new HashMap<>();
    private final Map<UUID, SortEntry> sorts = new HashMap<>();
    private BukkitTask task;
    private boolean active;

    public TabManager(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isActive() {
        return active;
    }

    /** True when this module needs a private scoreboard per player (sorting teams). */
    public boolean needsBoard() {
        return active && plugin.tabConfig().sortingEnabled();
    }

    public void start() {
        if (active || !plugin.state().isTabEnabled(plugin.settings())) {
            return;
        }
        active = true;
        TabConfig cfg = plugin.tabConfig();
        if (cfg.sortingEnabled()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                plugin.boards().ensure(player);
            }
        }
        tickAll();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tickAll, cfg.refreshInterval(), cfg.refreshInterval());
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (active) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
                player.playerListName(null);
            }
            for (PlayerBoard board : plugin.boards().all()) {
                board.clearSortTeams();
            }
        }
        active = false;
        states.clear();
        sorts.clear();
    }

    private void tickAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                update(player);
            } catch (RuntimeException ex) {
                plugin.getLogger().warning("TAB update failed for " + player.getName() + ": " + ex);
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
        TabConfig cfg = plugin.tabConfig();
        PlaceholderEngine engine = plugin.placeholders();
        PlayerContext ctx = new PlayerContext(plugin, player);
        TabConfig.Layout layout = cfg.layoutFor(player.getWorld().getName());
        TabState state = states.computeIfAbsent(player.getUniqueId(), id -> new TabState());

        String header = resolveLines(engine, ctx, layout.header());
        String footer = resolveLines(engine, ctx, layout.footer());
        if (!header.equals(state.header) || !footer.equals(state.footer)) {
            state.header = header;
            state.footer = footer;
            player.sendPlayerListHeaderAndFooter(Text.parseLines(header), Text.parseLines(footer));
        }

        if (cfg.playerListEnabled()) {
            String name = engine.resolve(ctx, layout.playerFormat());
            if (!name.equals(state.name)) {
                state.name = name;
                player.playerListName(Text.parse(name));
            }
        }

        if (cfg.sortingEnabled()) {
            updateSort(player, ctx, cfg);
        }
    }

    private static String resolveLines(PlaceholderEngine engine, PlayerContext ctx, List<String> lines) {
        if (lines.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(engine.resolve(ctx, lines.get(i)));
        }
        return sb.toString();
    }

    private void updateSort(Player player, PlayerContext ctx, TabConfig cfg) {
        BoardRegistry boards = plugin.boards();
        if (boards.get(player.getUniqueId()) == null && boards.ensure(player) == null) {
            return;
        }
        TabConfig.Group group = ctx.rank().group();
        String team = cfg.teamName(player.getWorld().getName(), group);
        SortEntry current = sorts.get(player.getUniqueId());
        if (current != null && current.team().equals(team) && current.group() == group
                && current.playerName().equals(player.getName())) {
            return;
        }
        SortEntry entry = new SortEntry(player.getName(), team, group);
        sorts.put(player.getUniqueId(), entry);
        for (PlayerBoard board : boards.all()) {
            applySort(board, entry, cfg);
        }
    }

    private void applySort(PlayerBoard board, SortEntry entry, TabConfig cfg) {
        String prefix = cfg.nametagsEnabled() ? entry.group().nametagPrefix() : "";
        String suffix = cfg.nametagsEnabled() ? entry.group().nametagSuffix() : "";
        board.assignSort(entry.playerName(), entry.team(), prefix, suffix);
    }

    /** Gives a freshly created board the sorting teams of every known player. */
    public void syncViewer(PlayerBoard board) {
        if (!active || !plugin.tabConfig().sortingEnabled()) {
            return;
        }
        TabConfig cfg = plugin.tabConfig();
        for (SortEntry entry : sorts.values()) {
            applySort(board, entry, cfg);
        }
    }

    public void onJoin(Player player) {
        if (!active) {
            return;
        }
        if (plugin.tabConfig().sortingEnabled()) {
            plugin.boards().ensure(player);
        }
        update(player);
    }

    public void onWorldChange(Player player) {
        if (!active) {
            return;
        }
        // The client may drop header and footer when the dimension changes, so resend them.
        states.remove(player.getUniqueId());
        update(player);
    }

    public void onQuit(Player player) {
        UUID id = player.getUniqueId();
        states.remove(id);
        SortEntry removed = sorts.remove(id);
        if (removed != null) {
            for (PlayerBoard board : plugin.boards().all()) {
                board.removeSortEntry(removed.playerName());
            }
        }
    }
}
