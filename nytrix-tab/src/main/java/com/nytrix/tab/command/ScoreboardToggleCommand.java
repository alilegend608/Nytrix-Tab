package com.nytrix.tab.command;

import com.nytrix.tab.Messages;
import com.nytrix.tab.NytrixTabPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** /sbtoggle [on|off] - every player can hide or show their own scoreboard. */
public final class ScoreboardToggleCommand implements TabExecutor {

    private final NytrixTabPlugin plugin;

    public ScoreboardToggleCommand(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = plugin.messages();
        if (!(sender instanceof Player player)) {
            messages.send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("nytrix.scoreboard.toggle")) {
            messages.send(sender, "no-permission");
            return true;
        }
        if (!plugin.scoreboard().isActive()) {
            messages.send(sender, "personal-module-off");
            return true;
        }
        UUID id = player.getUniqueId();
        boolean hidden = plugin.state().isScoreboardHidden(id);
        boolean newHidden = !hidden;
        if (args.length > 0) {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "on", "show" -> newHidden = false;
                case "off", "hide" -> newHidden = true;
                default -> {
                    // anything else just toggles
                }
            }
        }
        plugin.state().setScoreboardHidden(id, newHidden);
        plugin.scoreboard().update(player);
        messages.send(player, newHidden ? "personal-scoreboard-hidden" : "personal-scoreboard-shown");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return args.length == 1 ? List.of("on", "off") : List.of();
    }
}
