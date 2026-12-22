package com.nytrix.tab.hook;

import org.bukkit.entity.Player;

/** Source of rank data (backed by LuckPerms when installed). Every method may return null. */
public interface RankProvider {

    String primaryGroup(Player player);

    String prefix(Player player);

    String suffix(Player player);
}
