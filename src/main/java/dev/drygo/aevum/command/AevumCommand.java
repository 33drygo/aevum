package dev.drygo.aevum.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.utils.ChatUtils;
import dev.drygo.aevum.utils.HelpMenu;
import org.bukkit.command.CommandSender;

import java.util.List;

@CommandAlias("aevum")
@CommandPermission("aevum.admin")
public class AevumCommand extends BaseCommand {

    private static final List<String> HELP = List.of(
            "/aevum timer create <name> <time> [scope] [target] #648268- #EDFFEECreate a timer (scope: global/player/team)",
            "/aevum timer add <name> <time> #648268- #EDFFEEAdd time to a timer",
            "/aevum timer remove <name> <time> #648268- #EDFFEERemove time from a timer",
            "/aevum timer set <name> <time> #648268- #EDFFEESet a timer's remaining time",
            "/aevum timer status <name> #648268- #EDFFEEShow a timer's status",
            "/aevum timer resume <name> #648268- #EDFFEEResume a paused timer",
            "/aevum timer pause <name> #648268- #EDFFEEPause a timer",
            "/aevum timer mark <name> <label> #648268- #EDFFEERecord a checkpoint",
            "/aevum timer marks <name> #648268- #EDFFEEList checkpoints",
            "/aevum timer unmark <name> <label|*> #648268- #EDFFEERemove a checkpoint (* = all)",
            "/aevum timer list #648268- #EDFFEEList timers",
            "/aevum timer delete <name> #648268- #EDFFEEDelete a timer",
            "/aevum stopwatch create <name> [scope] [target] #648268- #EDFFEECreate a stopwatch (scope: global/player/team)",
            "/aevum stopwatch add <name> <time> #648268- #EDFFEEAdd time to a stopwatch",
            "/aevum stopwatch remove <name> <time> #648268- #EDFFEERemove time from a stopwatch",
            "/aevum stopwatch set <name> <time> #648268- #EDFFEESet a stopwatch's elapsed time",
            "/aevum stopwatch status <name> #648268- #EDFFEEShow a stopwatch's status",
            "/aevum stopwatch resume <name> #648268- #EDFFEEResume a stopwatch",
            "/aevum stopwatch pause <name> #648268- #EDFFEEPause a stopwatch",
            "/aevum stopwatch reset <name> #648268- #EDFFEEReset a stopwatch to zero",
            "/aevum stopwatch mark <name> <label> #648268- #EDFFEERecord a checkpoint",
            "/aevum stopwatch marks <name> #648268- #EDFFEEList checkpoints",
            "/aevum stopwatch unmark <name> <label|*> #648268- #EDFFEERemove a checkpoint (* = all)",
            "/aevum stopwatch list #648268- #EDFFEEList stopwatches",
            "/aevum stopwatch delete <name> #648268- #EDFFEEDelete a stopwatch",
            "/aevum reload #648268- #EDFFEEReload the configuration",
            "/aevum help #648268- #EDFFEEShow this menu",
            "#648268For player/team timers add a target (a name or #D1FFD4@all#648268). Omit it to use your own.");

    @Default
    public void onDefault(CommandSender sender) {
        sender.sendMessage(ChatUtils.getMessage("error.unknown_command", null));
    }

    @Subcommand("help")
    public void onHelp(CommandSender sender, @Default("1") int page) {
        HelpMenu.send(sender, "aevum", "Aevum", page, HELP);
    }

    @Subcommand("reload")
    @CommandPermission("aevum.reload")
    public void onReload(CommandSender sender) {
        Aevum.reload();
        sender.sendMessage(ChatUtils.getMessage("reload.success", null));
    }
}
