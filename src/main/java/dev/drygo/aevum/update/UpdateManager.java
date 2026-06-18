package dev.drygo.aevum.update;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.utils.ChatUtils;
import org.bukkit.Bukkit;

import java.util.Optional;

public final class UpdateManager {

    private static volatile Optional<String> available = Optional.empty();

    private UpdateManager() {}

    /** Checks Modrinth once (async) and caches the result. Announces to console if found. */
    public static void check() {
        Aevum plugin = Aevum.getInstance();
        if (!plugin.getConfig().getBoolean("update-checker.enabled", true)) return;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<String> latest = ModrinthUpdateChecker.latestVersion(plugin.getDescription().getVersion());
            available = latest;
            latest.ifPresent(version -> Bukkit.getScheduler().runTask(plugin, () -> announceConsole(plugin, version)));
        });
    }

    /** The newer version if one is available, otherwise empty. */
    public static Optional<String> getAvailable() {
        return available;
    }

    private static void announceConsole(Aevum plugin, String latest) {
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&a&lAevum &eNew Update Available!"));
        console.sendMessage(ChatUtils.formatColor("&cCurrent Version: &f" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("&aLatest Version: &f" + latest));
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&e&lYou can download it at: &fhttps://modrinth.com/plugin/aevum-was-taken"));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
}
