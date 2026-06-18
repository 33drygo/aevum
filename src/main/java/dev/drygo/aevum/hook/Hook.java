package dev.drygo.aevum.hook;

import org.bukkit.entity.Player;

public abstract class Hook {

    public abstract String id();

    public abstract boolean canRegister();

    public void enable() {}

    public void disable() {}

    public void onJoin(Player player) {}
}
