package dev.drygo.aevum.timer.managers;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.action.ActionManager;
import dev.drygo.aevum.api.TimerTickHandler;
import dev.drygo.aevum.hook.stella.Teams;
import dev.drygo.aevum.mark.Mark;
import dev.drygo.aevum.scope.Scope;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.timer.events.TimerEndEvent;
import dev.drygo.aevum.timer.events.TimerMarkEvent;
import dev.drygo.aevum.timer.events.TimerStartEvent;
import dev.drygo.aevum.timer.events.TimerTickEvent;
import dev.drygo.aevum.timer.models.Timer;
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

// Instances are keyed by ScopedId.key(): "g:name", "p:name:uuid" or "t:name:teamId".
// scopeByName remembers the scope chosen for each timer name (for resolution and PAPI).
public class TimerManager {
    // Sampled every 5 ticks (0.25s) for prompt end detection; the tick event/handlers are
    // only emitted when the whole second changes, so they fire at most once per second.
    private static final long TICK_PERIOD = 5L;

    private static final Map<String, Timer> timers = new HashMap<>();
    private static final Map<String, Scope> scopeByName = new HashMap<>();
    private static final Map<String, Long> lastTickSecond = new HashMap<>();
    private static final List<TimerTickHandler> tickHandlers = new ArrayList<>();
    private static BukkitTask tickTask;

    public static void init() {
        Aevum plugin = Aevum.getInstance();
        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                updateTimers();
            }
        }.runTaskTimer(plugin, TICK_PERIOD, TICK_PERIOD);
    }

    public static void shutdown() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        timers.clear();
        scopeByName.clear();
        lastTickSecond.clear();
    }

    // ---------------- creation / scope ----------------

    public static void createTimer(ScopedId id, long durationInSeconds) {
        String key = id.key();
        if (timers.containsKey(key)) return;

        Timer timer = new Timer(durationInSeconds);
        timer.start();
        timers.put(key, timer);
        scopeByName.put(id.name(), id.scope());
        Bukkit.getPluginManager().callEvent(new TimerStartEvent(id.name(), id.scope(), id.owner(), durationInSeconds));
    }

    // Scope a timer name was created with, or null if no such timer exists.
    public static Scope getScope(String name) {
        return scopeByName.get(name);
    }

    public static boolean nameExists(String name) {
        return scopeByName.containsKey(name);
    }

    // Keys of every live instance sharing this name (for @all operations).
    public static List<String> keysForName(String name) {
        List<String> out = new ArrayList<>();
        for (String key : timers.keySet()) {
            if (ScopedId.parse(key).name().equals(name)) out.add(key);
        }
        return out;
    }

    // Resolves the instance a viewing player should see for a timer name, or null.
    // A null player only resolves GLOBAL timers (player/team need a viewer).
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

    public static void addTickHandler(TimerTickHandler handler) {
        if (handler != null) tickHandlers.add(handler);
    }

    public static void removeTickHandler(TimerTickHandler handler) {
        tickHandlers.remove(handler);
    }

    // ---------------- per-instance operations (by key) ----------------

    public static void removeTimer(String key) {
        if (timers.remove(key) == null) return;
        lastTickSecond.remove(key);
        String name = ScopedId.parse(key).name();
        if (keysForName(name).isEmpty()) scopeByName.remove(name);
    }

    public static long getRemainingTime(String key) {
        Timer timer = timers.get(key);
        if (timer == null) return -1;
        return timer.getRemainingTime();
    }

    public static String getFormattedTime(String key) {
        Timer timer = timers.get(key);
        if (timer == null) return "--:--";
        return timer.formatTime(timer.getRemainingTime());
    }

    public static boolean isRunning(String key) {
        Timer timer = timers.get(key);
        return timer != null && timer.isRunning();
    }

    public static void stopTimer(String key) {
        Timer timer = timers.get(key);
        if (timer != null) timer.stop();
    }

    public static void pauseTimer(String key) {
        Timer timer = timers.get(key);
        if (timer != null) timer.pause();
    }

    public static void resumeTimer(String key) {
        Timer timer = timers.get(key);
        if (timer != null) timer.resume();
    }

    public static boolean isPaused(String key) {
        Timer timer = timers.get(key);
        return timer != null && timer.isPaused();
    }

    public static boolean exists(String key) {
        return timers.containsKey(key);
    }

    public static Set<String> getKeys() {
        return new HashSet<>(timers.keySet());
    }

    public static Set<String> getNames() {
        return new HashSet<>(scopeByName.keySet());
    }

    public static void addTime(String key, long seconds) {
        Timer timer = timers.get(key);
        if (timer != null) timer.addTime(seconds);
    }

    public static void removeTime(String key, long seconds) {
        Timer timer = timers.get(key);
        if (timer != null) timer.removeTime(seconds);
    }

    public static void setTime(String key, long seconds) {
        Timer timer = timers.get(key);
        if (timer != null) timer.setRemainingTime(seconds);
    }

    public static void resetAdjustments(String key) {
        Timer timer = timers.get(key);
        if (timer != null) timer.resetAdjustments();
    }

    // ---------------- marks (checkpoints) ----------------

    // Records a checkpoint, fires TimerMarkEvent and runs config actions with %event% == mark.
    public static Mark mark(String key, String label) {
        Timer timer = timers.get(key);
        if (timer == null) return null;

        Mark mark = timer.mark(label);
        ScopedId id = ScopedId.parse(key);
        Bukkit.getPluginManager().callEvent(
                new TimerMarkEvent(id.name(), id.scope(), id.owner(), label, mark.seconds(), mark.epochMillis()));

        Map<String, String> context = new HashMap<>();
        context.put("%event%", "mark");
        context.put("%id%", id.name());
        context.put("%timer%", id.name());
        context.put("%name%", id.name());
        context.put("%mark%", label);
        context.put("%seconds%", String.valueOf(mark.seconds()));
        context.put("%time%", TimeUtils.format(mark.seconds()));
        context.put("%mark_time%", TimeUtils.format(mark.seconds()));
        ActionManager.fire("timer", id, context);
        return mark;
    }

    public static long getMarkSeconds(String key, String label) {
        Timer timer = timers.get(key);
        if (timer == null) return -1;
        Mark mark = timer.getMark(label);
        return mark == null ? -1 : mark.seconds();
    }

    public static long getMarkEpoch(String key, String label) {
        Timer timer = timers.get(key);
        if (timer == null) return -1;
        Mark mark = timer.getMark(label);
        return mark == null ? -1 : mark.epochMillis();
    }

    public static Map<String, Mark> getMarks(String key) {
        Timer timer = timers.get(key);
        return timer == null ? Map.of() : timer.getMarks();
    }

    public static void putMark(String key, String label, Mark mark) {
        Timer timer = timers.get(key);
        if (timer != null) timer.putMark(label, mark);
    }

    public static boolean removeMark(String key, String label) {
        Timer timer = timers.get(key);
        return timer != null && timer.removeMark(label);
    }

    public static void clearMarks(String key) {
        Timer timer = timers.get(key);
        if (timer != null) timer.clearMarks();
    }

    public static void clearAll() {
        timers.clear();
        scopeByName.clear();
        lastTickSecond.clear();
    }

    // ---------------- tick loop ----------------

    // Runs on the main thread. Iterates a snapshot so handlers/listeners may safely
    // create or remove timers while reacting to a tick.
    public static void updateTimers() {
        for (Map.Entry<String, Timer> entry : new ArrayList<>(timers.entrySet())) {
            String key = entry.getKey();
            Timer timer = entry.getValue();
            if (!timer.isRunning()) continue;

            ScopedId id = ScopedId.parse(key);
            long remaining = timer.getRemainingTime();
            if (remaining <= 0) {
                timer.stop();
                removeTimer(key);
                Bukkit.getPluginManager().callEvent(new TimerEndEvent(id.name(), id.scope(), id.owner()));
                continue;
            }

            // Only emit when the whole second changes -> at most one tick per second.
            Long last = lastTickSecond.get(key);
            if (last != null && last == remaining) continue;
            lastTickSecond.put(key, remaining);

            fireTick(id, remaining);
        }
    }

    private static void fireTick(ScopedId id, long remainingSeconds) {
        Bukkit.getPluginManager().callEvent(new TimerTickEvent(id.name(), id.scope(), id.owner(), remainingSeconds));
        for (TimerTickHandler handler : new ArrayList<>(tickHandlers)) {
            try {
                handler.onTick(id, remainingSeconds);
            } catch (Throwable t) {
                Aevum.getInstance().getLogger().warning("Timer tick handler error: " + t.getMessage());
            }
        }
    }
}
