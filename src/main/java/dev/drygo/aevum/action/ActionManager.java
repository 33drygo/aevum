package dev.drygo.aevum.action;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.hook.stella.Teams;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.utils.ChatUtils;
import dev.drygo.aevum.utils.SoftDependency;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Loads and runs the configurable action blocks under "timer" and "stopwatch" in config.yml.
//
// The audience depends on the instance scope: GLOBAL -> all online players (as before),
// PLAYER -> the owner, TEAM -> online team members. Groups are evaluated once per player in
// that audience, so %player% rewards/messages work. Conditions are "%placeholder% OP value"
// with OP in == != >= <= > <. Actions are "<type>: <payload>" with type in
// console / player / message / broadcast.
public final class ActionManager {

    // checked before single-char ops so ">=" is not mistaken for ">"
    private static final String[] OPERATORS = {"==", "!=", ">=", "<=", ">", "<"};

    // %divisible_by_<n>% -> true when the elapsed seconds is a non-zero multiple of <n>
    private static final Pattern DIVISIBLE = Pattern.compile("%divisible_by_(\\d+)%");

    private static Aevum plugin;
    private static final Map<String, List<ActionGroup>> registry = new HashMap<>();

    private ActionManager() {}

    public static void init() {
        plugin = Aevum.getInstance();
        load();
    }

    public static void reload() {
        load();
    }

    private static void load() {
        registry.clear();
        FileConfiguration config = plugin.getConfig();
        loadRoot(config, "timer");
        loadRoot(config, "stopwatch");
    }

    private static void loadRoot(FileConfiguration config, String root) {
        List<ActionGroup> groups = new ArrayList<>();
        for (Map<?, ?> raw : config.getMapList(root + ".actions")) {
            Object rawId = raw.get("id");
            String id = rawId != null ? String.valueOf(rawId) : "unknown";
            groups.add(new ActionGroup(id, toStringList(raw.get("conditions")), toStringList(raw.get("actions"))));
        }
        registry.put(root, groups);
        plugin.getLogger().info("Loaded " + groups.size() + " " + root + " action group(s).");
    }

    private static List<String> toStringList(Object value) {
        List<String> out = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object o : list) out.add(String.valueOf(o));
        }
        return out;
    }

    // Fires every matching group for the given root and instance. baseContext holds the event
    // placeholders (%event%, %name%, %time%, %seconds%); scope/owner and per-player placeholders
    // are added here, and the audience is derived from the instance scope.
    public static void fire(String root, ScopedId id, Map<String, String> baseContext) {
        List<ActionGroup> groups = registry.get(root);
        if (groups == null || groups.isEmpty()) return;

        Map<String, String> base = new HashMap<>(baseContext);
        base.put("%scope%", id.scope().name().toLowerCase());
        base.put("%owner%", id.owner() == null ? "" : id.owner());
        base.put("%team%", id.scope() == dev.drygo.aevum.scope.Scope.TEAM ? id.owner() : "");

        for (Player player : audience(id)) {
            Map<String, String> context = new HashMap<>(base);
            context.put("%player%", player.getName());

            for (ActionGroup group : groups) {
                if (matches(group, context, player)) execute(group, context, player);
            }
        }
    }

    private static Collection<? extends Player> audience(ScopedId id) {
        return switch (id.scope()) {
            case GLOBAL -> Bukkit.getOnlinePlayers();
            case PLAYER -> {
                Player player = Bukkit.getPlayer(UUID.fromString(id.owner()));
                yield player != null ? List.of(player) : List.of();
            }
            case TEAM -> Teams.onlineMembers(id.owner());
        };
    }

    private static boolean matches(ActionGroup group, Map<String, String> context, Player player) {
        for (String condition : group.conditions()) {
            if (!evaluate(condition, context, player)) return false;
        }
        return true;
    }

    private static boolean evaluate(String condition, Map<String, String> context, Player player) {
        String op = findOperator(condition);
        if (op == null) return false; // malformed condition never matches

        int idx = condition.indexOf(op);
        String left  = resolve(condition.substring(0, idx).trim(), context, player);
        String right = resolve(condition.substring(idx + op.length()).trim(), context, player);

        Double ln = parseDouble(left);
        Double rn = parseDouble(right);
        boolean numeric = ln != null && rn != null;

        return switch (op) {
            case "==" -> numeric ? ln.doubleValue() == rn.doubleValue() : left.equalsIgnoreCase(right);
            case "!=" -> numeric ? ln.doubleValue() != rn.doubleValue() : !left.equalsIgnoreCase(right);
            case ">"  -> numeric && ln > rn;
            case "<"  -> numeric && ln < rn;
            case ">=" -> numeric && ln >= rn;
            case "<=" -> numeric && ln <= rn;
            default   -> false;
        };
    }

    private static String findOperator(String condition) {
        for (String op : OPERATORS) {
            if (condition.contains(op)) return op;
        }
        return null;
    }

    private static void execute(ActionGroup group, Map<String, String> context, Player player) {
        for (String action : group.actions()) {
            int idx = action.indexOf(':');
            if (idx < 0) {
                plugin.getLogger().warning("Action '" + group.id() + "' has no type: " + action);
                continue;
            }
            String type    = action.substring(0, idx).trim().toLowerCase();
            String payload = resolve(action.substring(idx + 1).trim(), context, player);

            switch (type) {
                case "console"   -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), payload);
                case "player"    -> player.performCommand(payload);
                case "message"   -> player.sendMessage(ChatUtils.formatColor(payload));
                case "broadcast" -> Bukkit.broadcastMessage(ChatUtils.formatColor(payload));
                default          -> plugin.getLogger().warning("Unknown action type '" + type + "' in " + group.id());
            }
        }
    }

    // Substitutes %divisible_by_<n>%, our context placeholders, then PlaceholderAPI, then trims.
    private static String resolve(String value, Map<String, String> context, Player player) {
        String out = applyDivisible(value, context);
        for (Map.Entry<String, String> entry : context.entrySet()) {
            out = out.replace(entry.getKey(), entry.getValue());
        }
        if (SoftDependency.PLACEHOLDERAPI.isPresent()) {
            out = PlaceholderAPI.setPlaceholders(player, out);
        }
        return out.trim();
    }

    private static String applyDivisible(String value, Map<String, String> context) {
        if (!value.contains("%divisible_by_")) return value;

        long seconds = parseLong(context.get("%seconds%"));
        Matcher m = DIVISIBLE.matcher(value);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            long n = Long.parseLong(m.group(1));
            boolean result = n > 0 && seconds > 0 && seconds % n == 0;
            m.appendReplacement(out, result ? "true" : "false");
        }
        m.appendTail(out);
        return out.toString();
    }

    private static long parseLong(String s) {
        if (s == null) return 0;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private static Double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return null; }
    }
}
