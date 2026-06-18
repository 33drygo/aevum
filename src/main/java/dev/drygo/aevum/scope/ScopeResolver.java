package dev.drygo.aevum.scope;

import co.aikar.commands.InvalidCommandArgument;
import dev.drygo.aevum.hook.stella.Teams;
import dev.drygo.aevum.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Turns a (name, scope, target) command request into concrete instances/keys.
// Targets: a player name, a team id, or the wildcard @all (alias *). Errors abort the
// command via InvalidCommandArgument carrying a rendered message.
public final class ScopeResolver {

    private ScopeResolver() {}

    public static boolean isAll(String target) {
        return target != null && (target.equalsIgnoreCase("@all") || target.equals("*"));
    }

    // Instances to create for a new timer/stopwatch.
    public static List<ScopedId> resolveCreate(String name, Scope scope, String target, CommandSender sender) {
        List<ScopedId> out = new ArrayList<>();
        switch (scope) {
            case GLOBAL -> out.add(ScopedId.global(name));
            case PLAYER -> {
                if (target == null) throw error("error.target_required", name, null);
                if (isAll(target)) {
                    for (Player p : Bukkit.getOnlinePlayers()) out.add(ScopedId.player(name, p.getUniqueId()));
                } else {
                    Player p = requireOnline(name, target);
                    out.add(ScopedId.player(name, p.getUniqueId()));
                }
            }
            case TEAM -> {
                if (!Teams.available()) throw error("error.stella_missing", name, null);
                if (target == null) throw error("error.target_required", name, null);
                if (isAll(target)) {
                    for (String id : Teams.ids()) out.add(ScopedId.team(name, id));
                } else {
                    if (!Teams.exists(target)) throw error("error.team_not_found", name, target);
                    out.add(ScopedId.team(name, target));
                }
            }
        }
        return out;
    }

    // Keys of existing instances a management command should act on.
    public static List<String> resolveKeys(String name, Scope scope, String target,
                                           CommandSender sender, List<String> existingKeys) {
        List<String> out = new ArrayList<>();
        switch (scope) {
            case GLOBAL -> out.add(ScopedId.global(name).key());
            case PLAYER -> {
                if (isAll(target)) {
                    out.addAll(existingKeys);
                } else if (target != null) {
                    Player p = requireOnline(name, target);
                    out.add(ScopedId.player(name, p.getUniqueId()).key());
                } else if (sender instanceof Player p) {
                    out.add(ScopedId.player(name, p.getUniqueId()).key());
                } else {
                    throw error("error.console_target", name, null);
                }
            }
            case TEAM -> {
                if (isAll(target)) {
                    out.addAll(existingKeys);
                } else if (target != null) {
                    if (!Teams.exists(target)) throw error("error.team_not_found", name, target);
                    out.add(ScopedId.team(name, target).key());
                } else if (sender instanceof Player p) {
                    String team = Teams.mainTeam(p.getUniqueId());
                    if (team == null) throw error("error.no_team", name, null);
                    out.add(ScopedId.team(name, team).key());
                } else {
                    throw error("error.console_target", name, null);
                }
            }
        }
        return out;
    }

    private static Player requireOnline(String name, String target) {
        Player player = Bukkit.getPlayerExact(target);
        if (player == null) throw error("error.player_offline", name, target);
        return player;
    }

    // A short " (owner)" suffix for display: player name for PLAYER, team id for TEAM, "" for GLOBAL.
    public static String ownerLabel(String key) {
        ScopedId id = ScopedId.parse(key);
        return switch (id.scope()) {
            case GLOBAL -> "";
            case PLAYER -> " (" + playerName(id.owner()) + ")";
            case TEAM   -> " (" + id.owner() + ")";
        };
    }

    private static String playerName(String uuid) {
        String name = Bukkit.getOfflinePlayer(UUID.fromString(uuid)).getName();
        return name != null ? name : uuid;
    }

    private static InvalidCommandArgument error(String path, String name, String target) {
        String message = ChatUtils.message(path,
                "%name%", name != null ? name : "",
                "%target%", target != null ? target : "");
        return new InvalidCommandArgument(message, false);
    }
}
