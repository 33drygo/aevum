package dev.drygo.aevum.timer.models;

import dev.drygo.aevum.mark.Mark;

import java.util.HashMap;
import java.util.Map;

public class Timer {
    private long countdownTime;   // base remaining seconds while not actively counting
    private long timeAdjustment;  // manual add/remove applied on top of the base
    private long startTime;       // millis when the current running segment began
    private boolean running;
    private boolean paused;
    private final Map<String, Mark> marks = new HashMap<>();

    public Timer(long countdownTimeInSeconds) {
        this.countdownTime   = countdownTimeInSeconds;
        this.timeAdjustment  = 0;
        this.startTime       = 0;
        this.running         = false;
        this.paused          = false;
    }

    public void start() {
        if (running) return;
        this.startTime = System.currentTimeMillis();
        this.running   = true;
        this.paused    = false;
    }

    public void stop() {
        this.running = false;
        this.paused  = false;
    }

    public void pause() {
        if (!running || paused) return;
        this.countdownTime  = getRemainingTime(); // freeze the current remaining
        this.timeAdjustment = 0;
        this.paused         = true;
    }

    public void resume() {
        if (!running || !paused) return;
        this.startTime = System.currentTimeMillis();
        this.paused    = false;
    }

    public boolean isRunning() { return running && !paused; }
    public boolean isPaused()  { return running && paused; }

    public void addTime(long seconds)    { this.timeAdjustment += seconds; }
    public void removeTime(long seconds) { this.timeAdjustment -= seconds; }

    public void setRemainingTime(long seconds) {
        this.countdownTime  = seconds;
        this.timeAdjustment = 0;
        if (running && !paused) this.startTime = System.currentTimeMillis();
    }

    public void resetAdjustments() {
        this.timeAdjustment = 0;
    }

    // Records (overwriting) the remaining time at this moment under the given label.
    public Mark mark(String label) {
        Mark mark = new Mark(getRemainingTime(), System.currentTimeMillis());
        marks.put(label, mark);
        return mark;
    }

    public Mark getMark(String label) {
        return marks.get(label);
    }

    public Map<String, Mark> getMarks() {
        return new HashMap<>(marks);
    }

    public void putMark(String label, Mark mark) {
        marks.put(label, mark);
    }

    public boolean removeMark(String label) {
        return marks.remove(label) != null;
    }

    public void clearMarks() {
        marks.clear();
    }

    public long getRemainingTime() {
        if (running && !paused) {
            long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
            return Math.max((countdownTime + timeAdjustment) - elapsedSeconds, 0);
        }
        return Math.max(countdownTime + timeAdjustment, 0);
    }

    public String formatTime(long seconds) {
        long hours   = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs    = seconds % 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, secs);
        }
        return String.format("%02d:%02d", minutes, secs);
    }
}
