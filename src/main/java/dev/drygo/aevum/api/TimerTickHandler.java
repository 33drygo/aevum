package dev.drygo.aevum.api;

import dev.drygo.aevum.scope.ScopedId;

// Code-driven action run once per second for each running timer instance.
// id carries name(), scope() and owner().
@FunctionalInterface
public interface TimerTickHandler {
    void onTick(ScopedId id, long remainingSeconds);
}
