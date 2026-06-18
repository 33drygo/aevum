package dev.drygo.aevum.hook;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.hook.papi.PlaceholderHook;
import dev.drygo.aevum.utils.SoftDependency;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class HookManager {

    private static final List<Hook> active = new ArrayList<>();
    private static HookJoinListener joinListener;

    private HookManager() {}

    public static void init() {
        Aevum plugin = Aevum.getInstance();
        logSoftDependencies(plugin);

        List<Hook> all = List.of(
                new PlaceholderHook());

        for (Hook hook : all) {
            try {
                if (!hook.canRegister()) continue;
                hook.enable();
                active.add(hook);
                plugin.getLogger().info("Hook enabled: " + hook.id());
            } catch (Throwable t) {
                plugin.getLogger().warning("Failed to enable hook '" + hook.id() + "': " + t.getMessage());
            }
        }

        joinListener = new HookJoinListener();
        plugin.getServer().getPluginManager().registerEvents(joinListener, plugin);
    }

    private static void logSoftDependencies(Aevum plugin) {
        StringBuilder sb = new StringBuilder("Soft dependencies:");
        for (SoftDependency dependency : SoftDependency.values()) {
            sb.append(' ').append(dependency.pluginName())
                    .append(dependency.isPresent() ? " ✓" : " ✗");
        }
        plugin.getLogger().info(sb.toString());
    }

    public static void shutdown() {
        for (Hook hook : active) {
            try { hook.disable(); } catch (Throwable ignored) {}
        }
        active.clear();
        if (joinListener != null) {
            HandlerList.unregisterAll(joinListener);
            joinListener = null;
        }
    }

    public static void reload() {
        shutdown();
        init();
    }

    static void handleJoin(Player player) {
        for (Hook hook : active) safe(hook, () -> hook.onJoin(player));
    }

    private static void safe(Hook hook, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            Aevum.getInstance().getLogger().warning("Hook '" + hook.id() + "' error: " + t.getMessage());
        }
    }
}
