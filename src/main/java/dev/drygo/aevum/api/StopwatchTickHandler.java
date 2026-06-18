package dev.drygo.aevum.api;

import dev.drygo.aevum.scope.ScopedId;

// Code-driven action run once per whole second for each running stopwatch instance.
// id carries name(), scope() and owner().
@FunctionalInterface
public interface StopwatchTickHandler {
    void onTick(ScopedId id, long elapsedSeconds);
}
