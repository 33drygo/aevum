package dev.drygo.aevum.stopwatch.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Single;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Syntax;
import dev.drygo.aevum.mark.Mark;
import dev.drygo.aevum.scope.Scope;
import dev.drygo.aevum.scope.ScopeResolver;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.stopwatch.managers.StopwatchManager;
import dev.drygo.aevum.utils.ChatUtils;
import dev.drygo.aevum.utils.TimeUtils;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@CommandAlias("aevum")
@Subcommand("stopwatch")
@CommandPermission("aevum.stopwatch")
public class StopwatchCommand extends BaseCommand {

    @Subcommand("create")
    @Syntax("<name> [global|player|team] [target|@all]")
    @CommandCompletion("@nothing @scopes @targets")
    public void onCreate(CommandSender sender, @Single String name, @Optional String scopeArg, @Optional String target) {
        if (!ScopedId.isValidName(name)) {
            sender.sendMessage(ChatUtils.message("error.invalid_name", "%name%", name));
            return;
        }
        Scope scope = Scope.parse(scopeArg);
        if (scope == null) {
            sender.sendMessage(ChatUtils.message("error.invalid_scope", "%scope%", scopeArg));
            return;
        }
        if (StopwatchManager.nameExists(name) && StopwatchManager.getScope(name) != scope) {
            sender.sendMessage(ChatUtils.message("error.scope_conflict", "%name%", name));
            return;
        }

        for (ScopedId id : ScopeResolver.resolveCreate(name, scope, target, sender)) {
            StopwatchManager.createStopwatch(id);
        }
        sender.sendMessage(ChatUtils.message("stopwatch.created", "%name%", name));
    }

    @Subcommand("add")
    @Syntax("<name> <time> [target|@all]")
    @CommandCompletion("@stopwatches @nothing @targets")
    public void onAdd(CommandSender sender, @Single String name, @Single String time, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        long seconds = parseOrFail(sender, time);
        if (seconds <= 0) return;
        for (String key : keys) StopwatchManager.addTime(key, seconds);
        sender.sendMessage(ChatUtils.message("stopwatch.added", "%name%", name, "%time%", TimeUtils.format(seconds)));
    }

    @Subcommand("remove")
    @Syntax("<name> <time> [target|@all]")
    @CommandCompletion("@stopwatches @nothing @targets")
    public void onRemoveTime(CommandSender sender, @Single String name, @Single String time, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        long seconds = parseOrFail(sender, time);
        if (seconds <= 0) return;
        for (String key : keys) StopwatchManager.removeTime(key, seconds);
        sender.sendMessage(ChatUtils.message("stopwatch.removed", "%name%", name, "%time%", TimeUtils.format(seconds)));
    }

    @Subcommand("set")
    @Syntax("<name> <time> [target|@all]")
    @CommandCompletion("@stopwatches @nothing @targets")
    public void onSet(CommandSender sender, @Single String name, @Single String time, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        long seconds = parseOrFail(sender, time);
        if (seconds < 0) return;
        for (String key : keys) StopwatchManager.setElapsed(key, seconds);
        sender.sendMessage(ChatUtils.message("stopwatch.set", "%name%", name, "%time%", TimeUtils.format(seconds)));
    }

    @Subcommand("status")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onStatus(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) {
            sender.sendMessage(ChatUtils.message("stopwatch.status",
                    "%name%", name,
                    "%target%", ScopeResolver.ownerLabel(key),
                    "%time%", StopwatchManager.getFormattedTime(key),
                    "%state%", state(key)));
        }
    }

    @Subcommand("resume")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onResume(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) StopwatchManager.startStopwatch(key);
        sender.sendMessage(ChatUtils.message("stopwatch.resumed", "%name%", name));
    }

    @Subcommand("pause")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onPause(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) StopwatchManager.pauseStopwatch(key);
        sender.sendMessage(ChatUtils.message("stopwatch.paused", "%name%", name));
    }

    @Subcommand("reset")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onReset(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) StopwatchManager.resetStopwatch(key);
        sender.sendMessage(ChatUtils.message("stopwatch.reset", "%name%", name));
    }

    @Subcommand("mark")
    @Syntax("<name> <label> [target|@all]")
    @CommandCompletion("@stopwatches @nothing @targets")
    public void onMark(CommandSender sender, @Single String name, @Single String label, @Optional String target) {
        if (!label.matches("[A-Za-z0-9-]+")) {
            sender.sendMessage(ChatUtils.message("error.invalid_label", "%name%", label));
            return;
        }
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) StopwatchManager.mark(key, label);
        sender.sendMessage(ChatUtils.message("stopwatch.marked", "%name%", name, "%mark%", label));
    }

    @Subcommand("unmark")
    @Syntax("<name> <label|*> [target|@all]")
    @CommandCompletion("@stopwatches @nothing @targets")
    public void onUnmark(CommandSender sender, @Single String name, @Single String label, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;

        if (label.equals("*")) {
            for (String key : keys) StopwatchManager.clearMarks(key);
            sender.sendMessage(ChatUtils.message("stopwatch.unmarked_all", "%name%", name));
            return;
        }

        boolean removed = false;
        for (String key : keys) {
            if (StopwatchManager.removeMark(key, label)) removed = true;
        }
        if (!removed) {
            sender.sendMessage(ChatUtils.message("stopwatch.mark_not_found", "%name%", name, "%mark%", label));
            return;
        }
        sender.sendMessage(ChatUtils.message("stopwatch.unmarked", "%name%", name, "%mark%", label));
    }

    @Subcommand("marks")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onMarks(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) {
            String owner = ScopeResolver.ownerLabel(key);
            Map<String, Mark> marks = StopwatchManager.getMarks(key);
            if (marks.isEmpty()) {
                sender.sendMessage(ChatUtils.message("stopwatch.marks_empty", "%name%", name, "%target%", owner));
                continue;
            }
            sender.sendMessage(ChatUtils.message("stopwatch.marks_header", "%name%", name, "%target%", owner));
            marks.entrySet().stream()
                    .sorted(Comparator.comparingLong(e -> e.getValue().seconds()))
                    .forEach(e -> sender.sendMessage(ChatUtils.message("stopwatch.marks_entry",
                            "%mark%", e.getKey(),
                            "%time%", TimeUtils.format(e.getValue().seconds()))));
        }
    }

    @Subcommand("delete")
    @Syntax("<name> [target|@all]")
    @CommandCompletion("@stopwatches @targets")
    public void onDelete(CommandSender sender, @Single String name, @Optional String target) {
        List<String> keys = targets(sender, name, target);
        if (keys == null) return;
        for (String key : keys) StopwatchManager.removeStopwatch(key);
        sender.sendMessage(ChatUtils.message("stopwatch.deleted", "%name%", name));
    }

    @Subcommand("list")
    public void onList(CommandSender sender) {
        List<String> names = new ArrayList<>(StopwatchManager.getNames());
        if (names.isEmpty()) {
            sender.sendMessage(ChatUtils.message("stopwatch.list_empty"));
            return;
        }
        names.sort(String::compareToIgnoreCase);
        sender.sendMessage(ChatUtils.message("stopwatch.list_header"));
        for (String name : names) {
            Scope scope = StopwatchManager.getScope(name);
            sender.sendMessage(ChatUtils.message("stopwatch.list_entry",
                    "%name%", name,
                    "%scope%", scope.name().toLowerCase(),
                    "%count%", String.valueOf(StopwatchManager.keysForName(name).size())));
        }
    }

    // Resolves the instance keys for a management command, or null (after messaging) if none apply.
    private List<String> targets(CommandSender sender, String name, String target) {
        Scope scope = StopwatchManager.getScope(name);
        if (scope == null) {
            sender.sendMessage(ChatUtils.message("stopwatch.not_found", "%name%", name));
            return null;
        }
        List<String> keys = ScopeResolver.resolveKeys(name, scope, target, sender, StopwatchManager.keysForName(name));
        keys.removeIf(key -> !StopwatchManager.exists(key));
        if (keys.isEmpty()) {
            sender.sendMessage(ChatUtils.message("stopwatch.not_found", "%name%", name));
            return null;
        }
        return keys;
    }

    private String state(String key) {
        if (StopwatchManager.isPaused(key))  return "paused";
        if (StopwatchManager.isRunning(key)) return "running";
        return "stopped";
    }

    private long parseOrFail(CommandSender sender, String time) {
        long seconds = TimeUtils.parseSeconds(time);
        if (seconds < 0) sender.sendMessage(ChatUtils.message("error.invalid_time", "%time%", time));
        return seconds;
    }
}
