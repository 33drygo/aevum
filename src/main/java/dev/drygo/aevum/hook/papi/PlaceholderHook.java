package dev.drygo.aevum.hook.papi;


import dev.drygo.aevum.hook.Hook;
import dev.drygo.aevum.utils.SoftDependency;

public class PlaceholderHook extends Hook {

    @Override
    public String id() {
        return "placeholderapi";
    }

    @Override
    public boolean canRegister() {
        return SoftDependency.PLACEHOLDERAPI.isPresent();
    }

    @Override
    public void enable() {
        new AevumExpansion().register();
    }
}
