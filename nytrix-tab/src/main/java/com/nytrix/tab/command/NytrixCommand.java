package com.nytrix.tab.command;

import com.nytrix.tab.Messages;
import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.text.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /nytrix reload | tab | scoreboard | info | help */
public final class NytrixCommand implements TabExecutor {

    private static final List<String> SUBCOMMANDS = List.of("help", "reload", "tab", "scoreboard", "info");
    private static final List<String> SWITCHES = List.of("on", "off", "toggle");

    private final NytrixTabPlugin plugin;

    public NytrixCommand(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = plugin.messages();
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> {
                if (!has(sender, "nytrix.admin", "nytrix.reload", "nytrix.toggle", "nytrix.info")) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                messages.send(sender, "help", "label", label);
            }
            case "reload", "rl" -> reload(sender);
            case "tab" -> module(sender, label, "tab", args);
            case "scoreboard", "sb" -> module(sender, label, "scoreboard", args);
            case "info", "status" -> info(sender);
            default -> messages.send(sender, "unknown-subcommand", "input", Text.escape(args[0]), "label", label);
        }
        return true;
    }

    private void reload(CommandSender sender) {
        Messages messages = plugin.messages();
        if (!sender.hasPermission("nytrix.reload")) {
            messages.send(sender, "no-permission");
            return;
        }
        long start = System.nanoTime();
        List<String> problems = plugin.reloadAll();
        long ms = (System.nanoTime() - start) / 1_000_000L;
        if (problems.isEmpty()) {
            messages.send(sender, "reload-success", "ms", String.valueOf(ms));
        } else {
            messages.send(sender, "reload-problems", "count", String.valueOf(problems.size()));
            for (String problem : problems) {
                messages.send(sender, "reload-problem-line", "error", Text.escape(problem));
            }
        }
    }

    private void module(CommandSender sender, String label, String key, String[] args) {
        Messages messages = plugin.messages();
        if (!sender.hasPermission("nytrix.toggle")) {
            messages.send(sender, "no-permission");
            return;
        }
        boolean tab = key.equals("tab");
        boolean current = tab
                ? plugin.state().isTabEnabled(plugin.settings())
                : plugin.state().isScoreboardEnabled(plugin.settings());
        boolean target;
        if (args.length < 2) {
            messages.send(sender, "module-usage", "label", label, "module_key", key);
            return;
        }
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "on", "enable" -> target = true;
            case "off", "disable" -> target = false;
            case "toggle" -> target = !current;
            default -> {
                messages.send(sender, "module-usage", "label", label, "module_key", key);
                return;
            }
        }
        plugin.setModuleEnabled(key, target);
        String name = messages.text("module-names." + key);
        messages.send(sender, target ? "module-enabled" : "module-disabled", "module", name);
    }

    private void info(CommandSender sender) {
        Messages messages = plugin.messages();
        if (!sender.hasPermission("nytrix.info")) {
            messages.send(sender, "no-permission");
            return;
        }
        messages.send(sender, "info",
                "version", plugin.getPluginMeta().getVersion(),
                "tab", messages.text(plugin.tab().isActive() ? "state-on" : "state-off"),
                "scoreboard", messages.text(plugin.scoreboard().isActive() ? "state-on" : "state-off"),
                "players", String.valueOf(Bukkit.getOnlinePlayers().size()),
                "boards", String.valueOf(plugin.boards().size()),
                "papi", messages.text(plugin.hooks().papi() != null ? "integration-found" : "integration-missing"),
                "luckperms", messages.text(plugin.hooks().rankProvider() != null ? "integration-found" : "integration-missing"),
                "vault", messages.text(plugin.hooks().economy() != null ? "integration-found" : "integration-missing"));
    }

    private static boolean has(CommandSender sender, String... permissions) {
        for (String permission : permissions) {
            if (sender.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String s : SUBCOMMANDS) {
                if (s.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    out.add(s);
                }
            }
        } else if (args.length == 2) {
            String first = args[0].toLowerCase(Locale.ROOT);
            if (first.equals("tab") || first.equals("scoreboard") || first.equals("sb")) {
                for (String s : SWITCHES) {
                    if (s.startsWith(args[1].toLowerCase(Locale.ROOT))) {
                        out.add(s);
                    }
                }
            }
        }
        return out;
    }
}
