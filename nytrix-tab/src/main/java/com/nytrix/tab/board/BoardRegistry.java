package com.nytrix.tab.board;

import com.nytrix.tab.NytrixTabPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Owns the private scoreboard of every online player and frees it again on quit. */
public final class BoardRegistry {

    private final NytrixTabPlugin plugin;
    private final Map<UUID, PlayerBoard> boards = new HashMap<>();
    private Consumer<PlayerBoard> createListener = board -> {
    };

    public BoardRegistry(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    /** Called every time a new board is created (used to sync the sorting teams). */
    public void onCreate(Consumer<PlayerBoard> listener) {
        this.createListener = listener;
    }

    /**
     * Returns the board of a player, creating it when needed. Returns null when another
     * plugin owns the player's scoreboard and force-scoreboard is disabled.
     */
    public PlayerBoard ensure(Player player) {
        PlayerBoard board = boards.get(player.getUniqueId());
        if (board == null) {
            org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
            board = new PlayerBoard(manager.getNewScoreboard());
            boards.put(player.getUniqueId(), board);
            player.setScoreboard(board.scoreboard());
            createListener.accept(board);
            return board;
        }
        if (player.getScoreboard() != board.scoreboard()) {
            if (!plugin.settings().forceScoreboard()) {
                return null;
            }
            player.setScoreboard(board.scoreboard());
        }
        return board;
    }

    public PlayerBoard get(UUID uuid) {
        return boards.get(uuid);
    }

    public Collection<PlayerBoard> all() {
        return boards.values();
    }

    public int size() {
        return boards.size();
    }

    /** Forgets the board of a player who left. */
    public void remove(UUID uuid) {
        boards.remove(uuid);
    }

    /** Gives every player the main scoreboard back and forgets all boards. */
    public void releaseAll() {
        if (boards.isEmpty()) {
            return;
        }
        org.bukkit.scoreboard.Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerBoard board = boards.get(player.getUniqueId());
            if (board != null && player.getScoreboard() == board.scoreboard()) {
                player.setScoreboard(main);
            }
        }
        boards.clear();
    }
}
