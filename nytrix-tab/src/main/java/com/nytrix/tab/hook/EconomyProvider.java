package com.nytrix.tab.hook;

import org.bukkit.entity.Player;

import java.util.UUID;

/** Source of balances (backed by the Vault economy when available). */
public interface EconomyProvider {

    /** Cached balance, or null when no economy is available. */
    Double balance(Player player);

    /** Formats an amount with the currency of the economy plugin. */
    String format(double amount);

    /** Drops cached data of a player (called on quit). */
    void forget(UUID uuid);
}
