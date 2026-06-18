package dev.drygo.aevum.timer.listeners;

import dev.drygo.aevum.action.ActionManager;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.timer.events.TimerEndEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.Map;

public class TimerListener implements Listener {

    @EventHandler
    public void onTimerEnd(TimerEndEvent event) {
        ScopedId id = new ScopedId(event.getName(), event.getScope(), event.getOwner());

        Map<String, String> context = new HashMap<>();
        context.put("%event%", "end");
        context.put("%id%", id.name());
        context.put("%timer%", id.name());
        context.put("%name%", id.name());
        context.put("%seconds%", "0");
        context.put("%time%", "00:00");

        // The manager already removed the instance; just run the configured actions.
        ActionManager.fire("timer", id, context);
    }
}
