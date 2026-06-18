package dev.drygo.aevum.hook.papi;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.stopwatch.managers.StopwatchManager;
import dev.drygo.aevum.timer.managers.TimerManager;
import dev.drygo.aevum.utils.TimeUtils;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.util.UUID;

public class AevumExpansion extends PlaceholderExpansion {

    @Override
    public String getIdentifier() {
        return "aevum";
    }

    @Override
    public String getAuthor() {
        return String.join(", ", Aevum.getInstance().getDescription().getAuthors());
    }

    @Override
    public String getVersion() {
        return Aevum.getInstance().getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    // Supported (resolves to the viewing player's own instance, or their team's, by scope):
    //   %aevum_timer_<name>_time%      formatted remaining time
    //   %aevum_timer_<name>_seconds%   remaining seconds
    //   %aevum_timer_<name>_status%    running / paused / stopped
    //   %aevum_timer_<name>_mark_<label>%          formatted time at the mark
    //   %aevum_timer_<name>_mark_<label>_seconds%  seconds at the mark
    //   %aevum_timer_<name>_mark_<label>_at%       epoch millis of the mark
    //   (same set for stopwatch)
    @Override
    public String onRequest(OfflinePlayer player, String params) {
        int markIdx = params.indexOf("_mark_");
        if (markIdx >= 0) return mark(params, markIdx, player);

        String[] parts = params.split("_");
        if (parts.length < 3) return null;

        String type   = parts[0];
        String suffix = parts[parts.length - 1];
        String name   = String.join("_", java.util.Arrays.copyOfRange(parts, 1, parts.length - 1));

        return switch (type) {
            case "timer"     -> timer(name, suffix, player);
            case "stopwatch" -> stopwatch(name, suffix, player);
            default          -> null;
        };
    }

    private String mark(String params, int markIdx, OfflinePlayer player) {
        int firstUnderscore = params.indexOf('_');
        if (firstUnderscore < 0 || firstUnderscore >= markIdx) return null;

        String type = params.substring(0, firstUnderscore);
        String name = params.substring(firstUnderscore + 1, markIdx);
        String rest = params.substring(markIdx + "_mark_".length()); // label[_seconds|_at]

        String suffix = "time";
        String label = rest;
        if (rest.endsWith("_seconds")) { suffix = "seconds"; label = rest.substring(0, rest.length() - 8); }
        else if (rest.endsWith("_at")) { suffix = "at"; label = rest.substring(0, rest.length() - 3); }
        if (label.isEmpty()) return null;

        boolean isTimer = type.equals("timer");
        if (!isTimer && !type.equals("stopwatch")) return null;

        String key = isTimer
                ? TimerManager.keyFor(name, uuidOf(player))
                : StopwatchManager.keyFor(name, uuidOf(player));
        if (key == null) return "";

        long seconds = isTimer ? TimerManager.getMarkSeconds(key, label) : StopwatchManager.getMarkSeconds(key, label);
        if (seconds < 0) return ""; // no such mark
        long epoch = isTimer ? TimerManager.getMarkEpoch(key, label) : StopwatchManager.getMarkEpoch(key, label);

        return switch (suffix) {
            case "seconds" -> String.valueOf(seconds);
            case "at"      -> String.valueOf(epoch);
            default        -> TimeUtils.format(seconds);
        };
    }

    private String timer(String name, String suffix, OfflinePlayer player) {
        String key = TimerManager.keyFor(name, uuidOf(player));
        if (key == null || !TimerManager.exists(key)) return "";
        return switch (suffix) {
            case "time"    -> TimerManager.getFormattedTime(key);
            case "seconds" -> String.valueOf(TimerManager.getRemainingTime(key));
            case "status"  -> TimerManager.isPaused(key) ? "paused" : TimerManager.isRunning(key) ? "running" : "stopped";
            default        -> null;
        };
    }

    private String stopwatch(String name, String suffix, OfflinePlayer player) {
        String key = StopwatchManager.keyFor(name, uuidOf(player));
        if (key == null || !StopwatchManager.exists(key)) return "";
        return switch (suffix) {
            case "time"    -> StopwatchManager.getFormattedTime(key);
            case "seconds" -> String.valueOf(StopwatchManager.getElapsedTime(key));
            case "status"  -> StopwatchManager.isPaused(key) ? "paused" : StopwatchManager.isRunning(key) ? "running" : "stopped";
            default        -> null;
        };
    }

    private static UUID uuidOf(OfflinePlayer player) {
        return player != null ? player.getUniqueId() : null;
    }
}
