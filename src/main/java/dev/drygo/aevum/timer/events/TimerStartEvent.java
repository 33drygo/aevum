package dev.drygo.aevum.timer.events;

import dev.drygo.aevum.scope.Scope;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TimerStartEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final String name;
    private final Scope scope;
    private final String owner;          // null (global), player UUID, or team id
    private final long durationSeconds;

    public TimerStartEvent(String name, Scope scope, String owner, long durationSeconds) {
        this.name            = name;
        this.scope           = scope;
        this.owner           = owner;
        this.durationSeconds = durationSeconds;
    }

    public String getName()          { return name; }
    public Scope getScope()          { return scope; }
    public String getOwner()         { return owner; }
    public long getDurationSeconds() { return durationSeconds; }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
