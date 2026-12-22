package com.nytrix.tab.rank;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.config.TabConfig;
import com.nytrix.tab.hook.RankProvider;
import org.bukkit.entity.Player;

import java.util.Locale;

/** Decides which tab.yml group a player belongs to. */
public final class RankService {

    private final NytrixTabPlugin plugin;
    private boolean lpErrorLogged;

    public RankService(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public RankInfo resolve(Player player) {
        TabConfig cfg = plugin.tabConfig();
        RankProvider lp = plugin.hooks().rankProvider();
        String source = cfg.rankSource();
        TabConfig.Group group = null;

        if (lp != null && !source.equals("PERMISSION")) {
            try {
                String primary = lp.primaryGroup(player);
                if (primary != null) {
                    group = cfg.groups().get(primary.toLowerCase(Locale.ROOT));
                }
            } catch (RuntimeException ex) {
                logLuckPermsError(ex);
            }
        }
        if (group == null && !source.equals("LUCKPERMS")) {
            for (TabConfig.Group candidate : cfg.sortedGroups()) {
                if (!candidate.permission().isEmpty() && player.hasPermission(candidate.permission())) {
                    group = candidate;
                    break;
                }
            }
        }
        if (group == null) {
            group = cfg.defaultGroup();
        }

        String prefix = group.prefix();
        String suffix = group.suffix();
        if (cfg.luckPermsMeta() && lp != null) {
            try {
                String lpPrefix = lp.prefix(player);
                String lpSuffix = lp.suffix(player);
                if (lpPrefix != null && !lpPrefix.isBlank()) {
                    prefix = lpPrefix;
                }
                if (lpSuffix != null && !lpSuffix.isBlank()) {
                    suffix = lpSuffix;
                }
            } catch (RuntimeException ex) {
                logLuckPermsError(ex);
            }
        }
        return new RankInfo(group, prefix, suffix);
    }

    private void logLuckPermsError(RuntimeException ex) {
        if (!lpErrorLogged) {
            lpErrorLogged = true;
            plugin.getLogger().warning("LuckPerms lookup failed, falling back to permission based ranks: " + ex);
        }
    }
}
