package dev.drygo.aevum.scope;

import java.util.UUID;

// Identity of a single timer/stopwatch instance: (name, scope, owner).
// owner is null for GLOBAL, the player UUID for PLAYER, the team id for TEAM.
//
// Serialized to a map key as "<g|p|t>:<name>:<owner>". Names are validated to exclude ':'
// (see ScopedId.isValidName), so parsing stays unambiguous even if a team id contains ':'.
public record ScopedId(String name, Scope scope, String owner) {

    public static ScopedId global(String name)              { return new ScopedId(name, Scope.GLOBAL, null); }
    public static ScopedId player(String name, UUID player) { return new ScopedId(name, Scope.PLAYER, player.toString()); }
    public static ScopedId team(String name, String teamId) { return new ScopedId(name, Scope.TEAM, teamId); }

    public String key() {
        return switch (scope) {
            case GLOBAL -> "g:" + name;
            case PLAYER -> "p:" + name + ":" + owner;
            case TEAM   -> "t:" + name + ":" + owner;
        };
    }

    public static ScopedId parse(String key) {
        String[] parts = key.split(":", 3);
        return switch (parts[0]) {
            case "p" -> new ScopedId(parts[1], Scope.PLAYER, parts[2]);
            case "t" -> new ScopedId(parts[1], Scope.TEAM, parts[2]);
            default  -> new ScopedId(parts[1], Scope.GLOBAL, null);
        };
    }

    public static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]+");
    }
}
