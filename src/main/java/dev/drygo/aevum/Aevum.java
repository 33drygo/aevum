package dev.drygo.aevum;

import co.aikar.commands.PaperCommandManager;
import dev.drygo.aevum.action.ActionManager;
import dev.drygo.aevum.command.AevumCommand;
import dev.drygo.aevum.command.CommandMessages;
import dev.drygo.aevum.config.ConfigManager;
import dev.drygo.aevum.data.StateStore;
import dev.drygo.aevum.hook.HookManager;
import dev.drygo.aevum.hook.stella.Teams;
import dev.drygo.aevum.stopwatch.commands.StopwatchCommand;
import dev.drygo.aevum.stopwatch.managers.StopwatchManager;
import dev.drygo.aevum.timer.commands.TimerCommand;
import dev.drygo.aevum.timer.listeners.TimerListener;
import dev.drygo.aevum.timer.managers.TimerManager;
import dev.drygo.aevum.update.UpdateManager;
import dev.drygo.aevum.utils.ChatUtils;
import dev.drygo.aevum.utils.LogsUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class Aevum extends JavaPlugin {
    private static Aevum instance;
    private static PaperCommandManager commandManager;

    @Override
    public void onEnable() {
        instance = this;
        ConfigManager.init(this);
        ChatUtils.init(this);
        ConfigManager.reloadAll();

        commandManager = new PaperCommandManager(this);
        CommandMessages.setup();

        registerCommands();
        registerListeners();
        initManagers();
        StateStore.load();

        LogsUtils.sendStartupMessage();
        UpdateManager.check();
    }

    @Override
    public void onDisable() {
        StateStore.save();   // persist before the managers clear their state
        TimerManager.shutdown();
        StopwatchManager.shutdown();
        HookManager.shutdown();
        LogsUtils.sendShutdownMessage();
    }

    private void registerCommands() {
        commandManager.getCommandCompletions().registerCompletion("timers",      c -> new ArrayList<>(TimerManager.getNames()));
        commandManager.getCommandCompletions().registerCompletion("stopwatches", c -> new ArrayList<>(StopwatchManager.getNames()));
        commandManager.getCommandCompletions().registerCompletion("scopes",      c -> List.of("global", "player", "team"));
        commandManager.getCommandCompletions().registerCompletion("targets",     c -> targetSuggestions());

        commandManager.registerCommand(new AevumCommand());
        commandManager.registerCommand(new TimerCommand());
        commandManager.registerCommand(new StopwatchCommand());
    }

    // @all + online player names + Stella team ids, for scope target completion.
    private static List<String> targetSuggestions() {
        List<String> out = new ArrayList<>();
        out.add("@all");
        for (Player player : Bukkit.getOnlinePlayers()) out.add(player.getName());
        out.addAll(Teams.ids());
        return out;
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new TimerListener(), this);
    }

    private void initManagers() {
        ActionManager.init();
        TimerManager.init();
        StopwatchManager.init();
        HookManager.init();
    }

    public static void reload() {
        ConfigManager.reloadAll();
        CommandMessages.setup();
        ActionManager.reload();
        HookManager.reload();
    }

    public static Aevum getInstance() {
        return instance;
    }
    public static PaperCommandManager getCommandManager() {
        return commandManager;
    }
}
