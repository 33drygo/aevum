package dev.drygo.aevum.stopwatch.events;

import dev.drygo.aevum.scope.Scope;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class StopwatchStartEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final String name;
    private final Scope scope;
    private final String owner;

    public StopwatchStartEvent(String name, Scope scope, String owner) {
        this.name  = name;
        this.scope = scope;
        this.owner = owner;
    }

    public String getName()  { return name; }
    public Scope getScope()  { return scope; }
    public String getOwner() { return owner; }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
