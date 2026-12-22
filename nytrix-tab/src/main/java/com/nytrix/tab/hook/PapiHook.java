package com.nytrix.tab.hook;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/** PlaceholderAPI adapter. Only instantiated when PlaceholderAPI is installed. */
final class PapiHook implements PlaceholderProvider {

    @Override
    public String apply(Player player, String text) {
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
