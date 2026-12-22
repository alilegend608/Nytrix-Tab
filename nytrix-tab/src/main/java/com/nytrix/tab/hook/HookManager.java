package com.nytrix.tab.hook;

import com.nytrix.tab.NytrixTabPlugin;
import com.nytrix.tab.config.Settings;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

import java.util.UUID;

/** Detects the optional plugins and exposes them through small interfaces. */
public final class HookManager {

    private final NytrixTabPlugin plugin;
    private PlaceholderProvider papi;
    private RankProvider rankProvider;
    private EconomyProvider economy;

    public HookManager(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        Settings settings = plugin.settings();
        PluginManager pm = plugin.getServer().getPluginManager();
        papi = null;
        rankProvider = null;
        economy = null;

        if (settings.papiEnabled() && pm.isPluginEnabled("PlaceholderAPI")) {
            try {
                papi = new PapiHook();
                plugin.getLogger().info("Hooked into PlaceholderAPI.");
            } catch (Throwable t) {
                plugin.getLogger().warning("PlaceholderAPI is installed but could not be hooked: " + t);
            }
        }
        if (settings.luckPermsEnabled() && pm.isPluginEnabled("LuckPerms")) {
            try {
                rankProvider = new LuckPermsHook();
                plugin.getLogger().info("Hooked into LuckPerms.");
            } catch (Throwable t) {
                plugin.getLogger().warning("LuckPerms is installed but could not be hooked: " + t);
            }
        }
        Plugin vault = pm.getPlugin("Vault");
        if (settings.vaultEnabled() && vault != null && vault.isEnabled()) {
            try {
                economy = new VaultHook(vault, plugin.getLogger(), settings.balanceCacheTicks());
                plugin.getLogger().info("Hooked into Vault (economy is detected automatically).");
            } catch (Throwable t) {
                plugin.getLogger().warning("Vault is installed but could not be hooked: " + t);
            }
        }
    }

    public void forget(UUID uuid) {
        if (economy != null) {
            economy.forget(uuid);
        }
    }

    public PlaceholderProvider papi() {
        return papi;
    }

    public RankProvider rankProvider() {
        return rankProvider;
    }

    public EconomyProvider economy() {
        return economy;
    }
}
