package com.nytrix.tab.hook;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Vault economy adapter. Uses reflection so the plugin needs no compile-time Vault
 * dependency, and looks the economy up lazily because economy plugins often enable
 * after this plugin.
 */
final class VaultHook implements EconomyProvider {

    private record Entry(double value, int expiresAtTick) {
    }

    private final Logger log;
    private final int cacheTicks;
    private final Class<?> economyClass;
    private final Method getBalance;
    private final Method formatMethod;
    private final Map<UUID, Entry> cache = new HashMap<>();
    private Object economy;
    private int nextLookupTick;
    private boolean failureLogged;

    VaultHook(Plugin vault, Logger log, int cacheTicks) throws ReflectiveOperationException {
        this.log = log;
        this.cacheTicks = cacheTicks;
        this.economyClass = Class.forName("net.milkbowl.vault.economy.Economy", true, vault.getClass().getClassLoader());
        this.getBalance = economyClass.getMethod("getBalance", OfflinePlayer.class);
        this.formatMethod = economyClass.getMethod("format", double.class);
    }

    private boolean ensureEconomy() {
        if (economy != null) {
            return true;
        }
        int now = Bukkit.getCurrentTick();
        if (now < nextLookupTick) {
            return false;
        }
        nextLookupTick = now + 100;
        RegisteredServiceProvider<?> registration = Bukkit.getServicesManager().getRegistration(economyClass);
        if (registration == null) {
            return false;
        }
        economy = registration.getProvider();
        log.info("Vault economy found: " + registration.getPlugin().getName());
        return true;
    }

    @Override
    public Double balance(Player player) {
        int now = Bukkit.getCurrentTick();
        Entry cached = cache.get(player.getUniqueId());
        if (cached != null && cached.expiresAtTick() > now) {
            return cached.value();
        }
        if (!ensureEconomy()) {
            return cached != null ? cached.value() : null;
        }
        try {
            double value = ((Number) getBalance.invoke(economy, player)).doubleValue();
            cache.put(player.getUniqueId(), new Entry(value, now + cacheTicks));
            return value;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            if (!failureLogged) {
                failureLogged = true;
                log.warning("Could not read the balance of " + player.getName() + " from the Vault economy: " + ex);
            }
            return cached != null ? cached.value() : null;
        }
    }

    @Override
    public String format(double amount) {
        if (!ensureEconomy()) {
            return String.valueOf(amount);
        }
        try {
            return String.valueOf(formatMethod.invoke(economy, amount));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return String.valueOf(amount);
        }
    }

    @Override
    public void forget(UUID uuid) {
        cache.remove(uuid);
    }
}
