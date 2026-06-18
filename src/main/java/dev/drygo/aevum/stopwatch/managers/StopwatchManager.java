package dev.drygo.aevum.stopwatch.managers;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.action.ActionManager;
import dev.drygo.aevum.api.StopwatchTickHandler;
import dev.drygo.aevum.hook.stella.Teams;
import dev.drygo.aevum.mark.Mark;
import dev.drygo.aevum.scope.Scope;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.stopwatch.events.StopwatchMarkEvent;
import dev.drygo.aevum.stopwatch.events.StopwatchStartEvent;
import dev.drygo.aevum.stopwatch.events.StopwatchTickEvent;
import dev.drygo.aevum.stopwatch.models.Stopwatch;
import dev.drygo.aevum.utils.TimeUtils;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// Instances are keyed by ScopedId.key(). scopeByName remembers the scope chosen per name.
public class StopwatchManager {
    // Sampled every 5 ticks (0.25s); actions/tick events are emitted once per whole second
    // via lastFiredSecond, so they fire at most once per second.
    private static final long TICK_PERIOD = 5L;

    private static final Map<String, Stopwatch> stopwatches = new HashMap<>();
    private static final Map<String, Scope> scopeByName = new HashMap<>();
    private static final Map<String, Long> lastFiredSecond = new HashMap<>();
    private static final List<StopwatchTickHandler> tickHandlers = new ArrayList<>();
    private static BukkitTask tickTask;

    public static void init() {
        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                updateStopwatches();
            }
        }.runTaskTimer(Aevum.getInstance(), TICK_PERIOD, TICK_PERIOD);
    }

    public static void shutdown() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        stopwatches.clear();
        scopeByName.clear();
        lastFiredSecond.clear();
    }

    // ---------------- creation / scope ----------------

    public static void createStopwatch(ScopedId id) {
        createStopwatch(id, 0);
    }

    public static void createStopwatch(ScopedId id, long offsetSeconds) {
        String key = id.key();
        if (stopwatches.containsKey(key)) return;

        Stopwatch stopwatch = offsetSeconds > 0 ? new Stopwatch(offsetSeconds) : new Stopwatch();
        stopwatch.start();
        stopwatches.put(key, stopwatch);
        scopeByName.put(id.name(), id.scope());
        Bukkit.getPluginManager().callEvent(new StopwatchStartEvent(id.name(), id.scope(), id.owner()));
    }

    public static Scope getScope(String name) {
        return scopeByName.get(name);
    }

    public static boolean nameExists(String name) {
        return scopeByName.containsKey(name);
    }

    public static List<String> keysForName(String name) {
        List<String> out = new ArrayList<>();
        for (String key : stopwatches.keySet()) {
            if (ScopedId.parse(key).name().equals(name)) out.add(key);
        }
        return out;
    }

    // A null player only resolves GLOBAL stopwatches (player/team need a viewer).
    public static String keyFor(String name, UUID player) {
        Scope scope = scopeByName.get(name);
        if (scope == null) return null;
        return switch (scope) {
            case GLOBAL -> ScopedId.global(name).key();
            case PLAYER -> player == null ? null : ScopedId.player(name, player).key();
            case TEAM   -> {
                if (player == null) yield null;
                String team = Teams.mainTeam(player);
                yield team == null ? null : ScopedId.team(name, team).key();
            }
        };
    }

    // ---------------- tick handlers ----------------

    public static void addTickHandler(StopwatchTickHandler handler) {
        if (handler != null) tickHandlers.add(handler);
    }

    public static void removeTickHandler(StopwatchTickHandler handler) {
        tickHandlers.remove(handler);
    }

    // ---------------- per-instance operations (by key) ----------------

    public static void removeStopwatch(String key) {
        if (stopwatches.remove(key) == null) return;
        lastFiredSecond.remove(key);
        String name = ScopedId.parse(key).name();
        if (keysForName(name).isEmpty()) scopeByName.remove(name);
    }

    public static void addTime(String key, long seconds) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.addTime(seconds);
    }

    public static void removeTime(String key, long seconds) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.removeTime(seconds);
    }

    public static void setElapsed(String key, long seconds) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.setElapsed(seconds);
    }

    // ---------------- marks (checkpoints) ----------------

    // Records a checkpoint, fires StopwatchMarkEvent and runs config actions with %event% == mark.
    public static Mark mark(String key, String label) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch == null) return null;

        Mark mark = stopwatch.mark(label);
        ScopedId id = ScopedId.parse(key);
        Bukkit.getPluginManager().callEvent(
                new StopwatchMarkEvent(id.name(), id.scope(), id.owner(), label, mark.seconds(), mark.epochMillis()));

        Map<String, String> context = new HashMap<>();
        context.put("%event%", "mark");
        context.put("%id%", id.name());
        context.put("%stopwatch%", id.name());
        context.put("%name%", id.name());
        context.put("%mark%", label);
        context.put("%seconds%", String.valueOf(mark.seconds()));
        context.put("%time%", TimeUtils.format(mark.seconds()));
        context.put("%mark_time%", TimeUtils.format(mark.seconds()));
        ActionManager.fire("stopwatch", id, context);
        return mark;
    }

    public static long getMarkSeconds(String key, String label) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch == null) return -1;
        Mark mark = stopwatch.getMark(label);
        return mark == null ? -1 : mark.seconds();
    }

    public static long getMarkEpoch(String key, String label) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch == null) return -1;
        Mark mark = stopwatch.getMark(label);
        return mark == null ? -1 : mark.epochMillis();
    }

    public static Map<String, Mark> getMarks(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        return stopwatch == null ? Map.of() : stopwatch.getMarks();
    }

    public static void putMark(String key, String label, Mark mark) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.putMark(label, mark);
    }

    public static boolean removeMark(String key, String label) {
        Stopwatch stopwatch = stopwatches.get(key);
        return stopwatch != null && stopwatch.removeMark(label);
    }

    public static void clearMarks(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.clearMarks();
    }

    public static void startStopwatch(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.start();
    }

    public static void pauseStopwatch(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.pause();
    }

    public static void stopStopwatch(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.stop();
    }

    public static void resetStopwatch(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch != null) stopwatch.reset();
    }

    public static long getElapsedTime(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch == null) return 0;
        return stopwatch.getElapsedTime();
    }

    public static String getFormattedTime(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        if (stopwatch == null) return "00:00";
        return Stopwatch.formatTime(stopwatch.getElapsedTime());
    }

    public static boolean isRunning(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        return stopwatch != null && stopwatch.isRunning();
    }

    public static boolean isPaused(String key) {
        Stopwatch stopwatch = stopwatches.get(key);
        return stopwatch != null && stopwatch.isPaused();
    }

    public static boolean exists(String key) {
        return stopwatches.containsKey(key);
    }

    public static Set<String> getKeys() {
        return new HashSet<>(stopwatches.keySet());
    }

    public static Set<String> getNames() {
        return new HashSet<>(scopeByName.keySet());
    }

    public static void clearAll() {
        stopwatches.clear();
        scopeByName.clear();
        lastFiredSecond.clear();
    }

    // ---------------- tick loop ----------------

    // Runs once per whole second per running stopwatch: config actions, tick event and tick handlers.
    // Iterates a snapshot so reacting code may safely add/remove stopwatches.
    private static void updateStopwatches() {
        for (Map.Entry<String, Stopwatch> entry : new ArrayList<>(stopwatches.entrySet())) {
            String key = entry.getKey();
            Stopwatch stopwatch = entry.getValue();
            if (!stopwatch.isRunning()) continue;

            long seconds = stopwatch.getElapsedTime();
            Long last = lastFiredSecond.get(key);
            if (last != null && last == seconds) continue; // already fired this second
            lastFiredSecond.put(key, seconds);

            ScopedId id = ScopedId.parse(key);
            Map<String, String> context = new HashMap<>();
            context.put("%event%", "tick");
            context.put("%id%", id.name());
            context.put("%stopwatch%", id.name());
            context.put("%name%", id.name());
            context.put("%seconds%", String.valueOf(seconds));
            context.put("%time%", TimeUtils.format(seconds));
            ActionManager.fire("stopwatch", id, context);

            fireTick(id, seconds);
        }
    }

    private static void fireTick(ScopedId id, long elapsedSeconds) {
        Bukkit.getPluginManager().callEvent(new StopwatchTickEvent(id.name(), id.scope(), id.owner(), elapsedSeconds));
        for (StopwatchTickHandler handler : new ArrayList<>(tickHandlers)) {
            try {
                handler.onTick(id, elapsedSeconds);
            } catch (Throwable t) {
                Aevum.getInstance().getLogger().warning("Stopwatch tick handler error: " + t.getMessage());
            }
        }
    }
}
