package dev.drygo.aevum.utils;

import org.bukkit.command.CommandSender;

import java.util.List;

public final class HelpMenu {

    private static final int PER_PAGE = 8;

    private HelpMenu() {}

    // Paginated help. Each entry is rendered with the bullet prefix; the footer points to the next page.
    public static void send(CommandSender sender, String rootCommand, String title, int page, List<String> entries) {
        int totalPages = Math.max(1, (int) Math.ceil(entries.size() / (double) PER_PAGE));
        int current = Math.min(Math.max(page, 1), totalPages);
        int from = (current - 1) * PER_PAGE;
        int to = Math.min(from + PER_PAGE, entries.size());

        sender.sendMessage("");
        sender.sendMessage(ChatUtils.formatColor(" #8AE695&l" + title + " #648268∙ #7ea4ed&lᴄᴏᴍᴍᴀɴᴅs"
                + " #648268(#D1FFD4" + current + "#648268/#D1FFD4" + totalPages + "#648268)"));
        sender.sendMessage(ChatUtils.formatColor(" #4D6350&m                                          &r"));

        for (int i = from; i < to; i++) {
            sender.sendMessage(ChatUtils.formatColor(" #648268∙ #D1FFD4" + entries.get(i)));
        }

        if (current < totalPages) {
            sender.sendMessage("");
            sender.sendMessage(ChatUtils.formatColor(" #648268» #7ea4ed/" + rootCommand + " help " + (current + 1)
                    + " #648268for more."));
        }
        sender.sendMessage("");
    }
}
