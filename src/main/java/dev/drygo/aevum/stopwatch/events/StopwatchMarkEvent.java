package dev.drygo.aevum.stopwatch.events;

import dev.drygo.aevum.scope.Scope;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

// Fired when a named checkpoint is recorded on a stopwatch. seconds is the elapsed time at the mark.
public class StopwatchMarkEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final String name;
    private final Scope scope;
    private final String owner;
    private final String label;
    private final long seconds;
    private final long epochMillis;

    public StopwatchMarkEvent(String name, Scope scope, String owner, String label, long seconds, long epochMillis) {
        this.name        = name;
        this.scope       = scope;
        this.owner       = owner;
        this.label       = label;
        this.seconds     = seconds;
        this.epochMillis = epochMillis;
    }

    public String getName()      { return name; }
    public Scope getScope()      { return scope; }
    public String getOwner()     { return owner; }
    public String getLabel()     { return label; }
    public long getSeconds()     { return seconds; }
    public long getEpochMillis() { return epochMillis; }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
