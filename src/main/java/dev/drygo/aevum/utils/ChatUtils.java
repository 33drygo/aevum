package dev.drygo.aevum.utils;

import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.config.ConfigManager;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatUtils {
    private static Aevum plugin;
    public static String prefix;

    public static void init(Aevum plugin) {
        ChatUtils.plugin = plugin;
    }

    public static String formatColor(String message) {
        message = replaceHexColors(message);
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    private static String replaceHexColors(String message) {
        Pattern hexPattern = Pattern.compile("#([A-Fa-f0-9]{6})");
        Matcher matcher = hexPattern.matcher(message);
        StringBuilder buffer = new StringBuilder();

        while (matcher.find()) {
            String hexColor = matcher.group(1);
            StringBuilder color = new StringBuilder("&x");
            for (char c : hexColor.toCharArray()) {
                color.append("&").append(c);
            }
            matcher.appendReplacement(buffer, color.toString());
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    public static String getMessage(String path, Player player) {

        String message = ConfigManager.getMessageConfig().isList(path)
                ? String.join("\n", ConfigManager.getMessageConfig().getStringList(path))
                : ConfigManager.getMessageConfig().getString(path);

        if (message == null || message.isEmpty()) {
            plugin.getLogger().warning("[WARNING] Message not found: " + path);
            return ChatUtils.formatColor("&r" + getPrefix() + " #FF0000&l[ERROR] #FF3535Message not found: " + path);
        }

        message = message.replace("%player%", player != null ? player.getName() : "Unknown");

        if (SoftDependency.PLACEHOLDERAPI.isPresent()) {
            message = PlaceholderAPI.setPlaceholders(player, message);
        }

        message = message.replace("%prefix%", getPrefix());

        return ChatUtils.formatColor(message);
    }

    // Convenience: resolve a message (no player) then apply %key% -> value replacement pairs.
    public static String message(String path, String... pairs) {
        String message = getMessage(path, null);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            message = message.replace(pairs[i], pairs[i + 1]);
        }
        return message;
    }

    public static String getPrefix() {
        return prefix;
    }
    public static void reloadPrefix() {
        String prefix = ConfigManager.getMessageConfig().getString("prefix");
        if (prefix != null) {
            ChatUtils.prefix = prefix;
        } else {
            ChatUtils.prefix = ChatUtils.formatColor("#A9C8FF&lAevum &cDefault Prefix &8»&r");
        }
    }
}