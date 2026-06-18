package dev.drygo.aevum.update;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.utils.ChatUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;

public class UpdateNotifyListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) return;

        Aevum plugin = Aevum.getInstance();
        if (!plugin.getConfig().getBoolean("update-checker.notify-ops", true)) return;

        List<String> message = List.of(
                "%prefix% #a0ff72&lA new update is available!",
                " #648268∙ #EDFFEECurrent: #D1FFD4%current% #648268→ #EDFFEELatest: #a0ff72%latest%",
                " #648268∙ #FFE9A6https://modrinth.com/plugin/aevum-was-taken"
        );

        UpdateManager.getAvailable().ifPresent(latest -> {
            for (String line : message) {
                player.sendMessage(
                        ChatUtils.formatColor(
                                line.replace("%current%", plugin.getDescription().getVersion())
                                        .replace("%latest%", latest)
                                        .replace("%prefix%", ChatUtils.getPrefix())
                        )
                );
            }
        });
    }
}