package dev.drygo.aevum.utils;

import org.bukkit.Bukkit;

public enum SoftDependency {
    PLACEHOLDERAPI("PlaceholderAPI"),
    STELLA("Stella");

    private final String plugin;

    SoftDependency(String plugin) {
        this.plugin = plugin;
    }

    public String pluginName() {
        return plugin;
    }

    public boolean isPresent() {
        return Bukkit.getPluginManager().isPluginEnabled(plugin);
    }
}
