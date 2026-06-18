package dev.drygo.aevum.timer.events;

import dev.drygo.aevum.scope.Scope;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

// Fired once per second for each running timer, before it reaches zero.
public class TimerTickEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final String name;
    private final Scope scope;
    private final String owner;
    private final long remainingSeconds;

    public TimerTickEvent(String name, Scope scope, String owner, long remainingSeconds) {
        this.name             = name;
        this.scope            = scope;
        this.owner            = owner;
        this.remainingSeconds = remainingSeconds;
    }

    public String getName()           { return name; }
    public Scope getScope()           { return scope; }
    public String getOwner()          { return owner; }
    public long getRemainingSeconds() { return remainingSeconds; }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
