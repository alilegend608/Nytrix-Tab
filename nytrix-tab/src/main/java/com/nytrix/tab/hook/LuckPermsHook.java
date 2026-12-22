package com.nytrix.tab.hook;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.platform.PlayerAdapter;
import org.bukkit.entity.Player;

/** LuckPerms adapter. Only instantiated when LuckPerms is installed. */
final class LuckPermsHook implements RankProvider {

    private final PlayerAdapter<Player> adapter;

    LuckPermsHook() {
        LuckPerms api = LuckPermsProvider.get();
        this.adapter = api.getPlayerAdapter(Player.class);
    }

    @Override
    public String primaryGroup(Player player) {
        User user = adapter.getUser(player);
        return user.getPrimaryGroup();
    }

    @Override
    public String prefix(Player player) {
        return adapter.getMetaData(player).getPrefix();
    }

    @Override
    public String suffix(Player player) {
        return adapter.getMetaData(player).getSuffix();
    }
}
