package dev.drygo.aevum.stopwatch.events;

import dev.drygo.aevum.scope.Scope;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

// Fired once per whole second for each running stopwatch.
public class StopwatchTickEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final String name;
    private final Scope scope;
    private final String owner;
    private final long elapsedSeconds;

    public StopwatchTickEvent(String name, Scope scope, String owner, long elapsedSeconds) {
        this.name           = name;
        this.scope          = scope;
        this.owner          = owner;
        this.elapsedSeconds = elapsedSeconds;
    }

    public String getName()         { return name; }
    public Scope getScope()         { return scope; }
    public String getOwner()        { return owner; }
    public long getElapsedSeconds() { return elapsedSeconds; }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
