package dev.drygo.aevum.hook.stella;

import dev.drygo.aevum.utils.SoftDependency;
import dev.drygo.stella.api.StellaAPI;
import dev.drygo.stella.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// Thin guarded wrapper over StellaAPI. Every call checks Stella is present first, so the
// plugin runs fine without it (team-scoped timers just aren't usable).
public final class Teams {

    private Teams() {}

    public static boolean available() {
        return SoftDependency.STELLA.isPresent();
    }

    public static boolean exists(String teamId) {
        return available() && StellaAPI.teamExists(teamId);
    }

    public static List<String> ids() {
        return available() ? StellaAPI.getTeamIds() : List.of();
    }

    // Main team id of a player, or null if none / Stella absent.
    public static String mainTeam(UUID player) {
        if (!available()) return null;
        Team team = StellaAPI.getMainTeam(player);
        return team != null ? team.getId() : null;
    }

    public static Set<UUID> members(String teamId) {
        if (!available()) return Set.of();
        Team team = StellaAPI.getTeam(teamId);
        return team != null ? team.getMembers() : Set.of();
    }

    public static Set<Player> onlineMembers(String teamId) {
        Set<Player> online = new HashSet<>();
        for (UUID uuid : members(teamId)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) online.add(player);
        }
        return online;
    }
}
