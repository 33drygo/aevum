package dev.drygo.aevum.stopwatch.models;

import dev.drygo.aevum.mark.Mark;

import java.util.HashMap;
import java.util.Map;

public class Stopwatch {
    private long startTime;
    private long pausedTime;
    private long totalPausedDuration;
    private boolean running;
    private boolean paused;
    private boolean initialized;
    private final Map<String, Mark> marks = new HashMap<>();

    public Stopwatch() {
        this.startTime = 0;
        this.pausedTime = 0;
        this.totalPausedDuration = 0;
        this.running = false;
        this.paused = false;
        this.initialized = false;
    }

    public Stopwatch(long offsetSeconds) {
        this.startTime = System.currentTimeMillis() - (offsetSeconds * 1000);
        this.totalPausedDuration = 0;
        this.pausedTime = 0;
        this.running = false;
        this.paused = false;
        this.initialized = true;
    }

    public void start() {
        if (running && !paused) return;

        if (paused) {
            totalPausedDuration += (System.currentTimeMillis() - pausedTime);
            paused = false;
        } else if (!initialized) {
            this.startTime = System.currentTimeMillis();
            this.totalPausedDuration = 0;
        }

        this.initialized = true;
        this.running = true;
    }

    public void pause() {
        if (!running || paused) {
            return;
        }
        this.pausedTime = System.currentTimeMillis();
        this.paused = true;
    }

    public void stop() {
        this.running = false;
        this.paused = false;
        this.initialized = false;
        this.startTime = 0;
        this.totalPausedDuration = 0;
    }

    public void reset() {
        boolean wasActive = running;  // running or paused (i.e. previously started)
        boolean wasPaused = paused;
        stop();
        if (wasActive) {
            start();
            if (wasPaused) pause();
        }
    }

    public void addTime(long seconds) {
        this.startTime -= seconds * 1000;
        this.initialized = true;
    }

    public void removeTime(long seconds) {
        this.startTime += seconds * 1000;
        long reference = paused ? pausedTime : System.currentTimeMillis();
        long floor = reference - totalPausedDuration; // keeps elapsed >= 0
        if (startTime > floor) startTime = floor;
        this.initialized = true;
    }

    public void setElapsed(long seconds) {
        long reference = paused ? pausedTime : System.currentTimeMillis();
        this.startTime   = reference - totalPausedDuration - (seconds * 1000);
        this.initialized = true;
    }

    public boolean isRunning() {
        return running && !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public long getElapsedTime() {
        if (!running && startTime == 0) {
            return 0;
        }

        if (paused) {
            return (pausedTime - startTime - totalPausedDuration) / 1000;
        }

        if (running) {
            return (System.currentTimeMillis() - startTime - totalPausedDuration) / 1000;
        }

        return 0;
    }

    // Records (overwriting) the elapsed time at this moment under the given label.
    public Mark mark(String label) {
        Mark mark = new Mark(getElapsedTime(), System.currentTimeMillis());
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

    public static String formatTime(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, secs);
        } else {
            return String.format("%02d:%02d", minutes, secs);
        }
    }
}