package dev.drygo.aevum.scope;

// Ownership scope of a timer/stopwatch:
//   GLOBAL  -> a single shared instance
//   PLAYER  -> one instance per player (owner = player UUID)
//   TEAM    -> one instance per Stella team (owner = team id)
public enum Scope {
    GLOBAL,
    PLAYER,
    TEAM;

    // Null value defaults to GLOBAL; an unrecognized value returns null so callers can reject it.
    public static Scope parse(String value) {
        if (value == null) return GLOBAL;
        return switch (value.toLowerCase()) {
            case "global" -> GLOBAL;
            case "player" -> PLAYER;
            case "team"   -> TEAM;
            default       -> null;
        };
    }
}
