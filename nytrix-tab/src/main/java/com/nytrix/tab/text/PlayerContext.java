package com.nytrix.tab.text;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.hook.EconomyProvider;
import com.nytrix.tab.rank.RankInfo;
import org.bukkit.entity.Player;

/** Lazily computed data of one player for one refresh cycle. */
public final class PlayerContext {

    private final NytrixTabPlugin plugin;
    private final Player player;
    private RankInfo rank;
    private boolean balanceLoaded;
    private Double balance;

    public PlayerContext(NytrixTabPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public Player player() {
        return player;
    }

    public RankInfo rank() {
        if (rank == null) {
            rank = plugin.ranks().resolve(player);
        }
        return rank;
    }

    /** Balance of the player or null when no economy is available. */
    public Double balance() {
        if (!balanceLoaded) {
            balanceLoaded = true;
            EconomyProvider economy = plugin.hooks().economy();
            balance = economy != null ? economy.balance(player) : null;
        }
        return balance;
    }
}
