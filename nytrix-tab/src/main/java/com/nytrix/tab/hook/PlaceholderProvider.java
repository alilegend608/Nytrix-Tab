package com.nytrix.tab.hook;

import org.bukkit.entity.Player;

/** Resolves %placeholders% (backed by PlaceholderAPI when installed). */
public interface PlaceholderProvider {

    String apply(Player player, String text);
}
