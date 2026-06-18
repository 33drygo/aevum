package dev.drygo.aevum.api;

import dev.drygo.aevum.mark.Mark;
import dev.drygo.aevum.scope.Scope;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.stopwatch.managers.StopwatchManager;
import dev.drygo.aevum.timer.managers.TimerManager;

import java.util.Map;
import java.util.Set;

// Public entry point for other plugins. Instances are addressed by ScopedId
// (ScopedId.global(name) / player(name, uuid) / team(name, teamId)).
//
// React to Aevum via:
//   1. Bukkit events  -> dev.drygo.aevum.timer.events.* / .stopwatch.events.*  (carry name, scope, owner)
//   2. Tick handlers  -> AevumAPI.onTimerTick(...) / onStopwatchTick(...)
public final class AevumAPI {

    private AevumAPI() {}

    // ---------------- Timers ----------------

    public static void createTimer(ScopedId id, long seconds)   { TimerManager.createTimer(id, seconds); }
    public static void createGlobalTimer(String name, long secs){ TimerManager.createTimer(ScopedId.global(name), secs); }
    public static void removeTimer(ScopedId id)                 { TimerManager.removeTimer(id.key()); }
    public static void stopTimer(ScopedId id)                   { TimerManager.stopTimer(id.key()); }
    public static void pauseTimer(ScopedId id)                  { TimerManager.pauseTimer(id.key()); }
    public static void resumeTimer(ScopedId id)                 { TimerManager.resumeTimer(id.key()); }
    public static void addTimerTime(ScopedId id, long seconds)    { TimerManager.addTime(id.key(), seconds); }
    public static void removeTimerTime(ScopedId id, long seconds) { TimerManager.removeTime(id.key(), seconds); }
    public static void setTimerTime(ScopedId id, long seconds)    { TimerManager.setTime(id.key(), seconds); }

    public static long getTimerRemaining(ScopedId id)  { return TimerManager.getRemainingTime(id.key()); }
    public static String getTimerFormatted(ScopedId id){ return TimerManager.getFormattedTime(id.key()); }
    public static boolean isTimerRunning(ScopedId id)  { return TimerManager.isRunning(id.key()); }
    public static boolean isTimerPaused(ScopedId id)   { return TimerManager.isPaused(id.key()); }
    public static boolean timerExists(ScopedId id)     { return TimerManager.exists(id.key()); }
    public static Scope getTimerScope(String name)     { return TimerManager.getScope(name); }
    public static Set<String> getTimerNames()          { return TimerManager.getNames(); }

    public static Mark markTimer(ScopedId id, String label)            { return TimerManager.mark(id.key(), label); }
    public static long getTimerMark(ScopedId id, String label)         { return TimerManager.getMarkSeconds(id.key(), label); }
    public static long getTimerMarkEpoch(ScopedId id, String label)    { return TimerManager.getMarkEpoch(id.key(), label); }
    public static boolean removeTimerMark(ScopedId id, String label)   { return TimerManager.removeMark(id.key(), label); }
    public static void clearTimerMarks(ScopedId id)                    { TimerManager.clearMarks(id.key()); }
    public static Map<String, Mark> getTimerMarks(ScopedId id)         { return TimerManager.getMarks(id.key()); }

    // ---------------- Stopwatches ----------------

    public static void createStopwatch(ScopedId id)              { StopwatchManager.createStopwatch(id); }
    public static void createStopwatch(ScopedId id, long offset) { StopwatchManager.createStopwatch(id, offset); }
    public static void createGlobalStopwatch(String name)        { StopwatchManager.createStopwatch(ScopedId.global(name)); }
    public static void removeStopwatch(ScopedId id)              { StopwatchManager.removeStopwatch(id.key()); }
    public static void startStopwatch(ScopedId id)              { StopwatchManager.startStopwatch(id.key()); }
    public static void pauseStopwatch(ScopedId id)             { StopwatchManager.pauseStopwatch(id.key()); }
    public static void stopStopwatch(ScopedId id)              { StopwatchManager.stopStopwatch(id.key()); }
    public static void resetStopwatch(ScopedId id)            { StopwatchManager.resetStopwatch(id.key()); }
    public static void addStopwatchTime(ScopedId id, long seconds)    { StopwatchManager.addTime(id.key(), seconds); }
    public static void removeStopwatchTime(ScopedId id, long seconds) { StopwatchManager.removeTime(id.key(), seconds); }
    public static void setStopwatchElapsed(ScopedId id, long seconds) { StopwatchManager.setElapsed(id.key(), seconds); }

    public static long getStopwatchElapsed(ScopedId id)   { return StopwatchManager.getElapsedTime(id.key()); }
    public static String getStopwatchFormatted(ScopedId id){ return StopwatchManager.getFormattedTime(id.key()); }
    public static boolean isStopwatchRunning(ScopedId id) { return StopwatchManager.isRunning(id.key()); }
    public static boolean isStopwatchPaused(ScopedId id)  { return StopwatchManager.isPaused(id.key()); }
    public static boolean stopwatchExists(ScopedId id)    { return StopwatchManager.exists(id.key()); }
    public static Scope getStopwatchScope(String name)    { return StopwatchManager.getScope(name); }
    public static Set<String> getStopwatchNames()         { return StopwatchManager.getNames(); }

    public static Mark markStopwatch(ScopedId id, String label)            { return StopwatchManager.mark(id.key(), label); }
    public static long getStopwatchMark(ScopedId id, String label)         { return StopwatchManager.getMarkSeconds(id.key(), label); }
    public static long getStopwatchMarkEpoch(ScopedId id, String label)    { return StopwatchManager.getMarkEpoch(id.key(), label); }
    public static boolean removeStopwatchMark(ScopedId id, String label)   { return StopwatchManager.removeMark(id.key(), label); }
    public static void clearStopwatchMarks(ScopedId id)                    { StopwatchManager.clearMarks(id.key()); }
    public static Map<String, Mark> getStopwatchMarks(ScopedId id)         { return StopwatchManager.getMarks(id.key()); }

    // ---------------- Tick handlers ----------------

    public static void onTimerTick(TimerTickHandler handler)         { TimerManager.addTickHandler(handler); }
    public static void removeTimerTick(TimerTickHandler handler)     { TimerManager.removeTickHandler(handler); }
    public static void onStopwatchTick(StopwatchTickHandler handler) { StopwatchManager.addTickHandler(handler); }
    public static void removeStopwatchTick(StopwatchTickHandler h)   { StopwatchManager.removeTickHandler(h); }
}
