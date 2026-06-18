package dev.drygo.aevum.utils;

import dev.drygo.aevum.Aevum;
import org.bukkit.Bukkit;

import java.util.List;

public class LogsUtils {
    public static void sendStartupMessage() {
        Aevum plugin = Aevum.getInstance();
        List<String> authors = plugin.getDescription().getAuthors();
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&a&lAevum #a0ff72plugin enabled!"));
        console.sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", authors)));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
    public static void sendShutdownMessage() {
        Aevum plugin = Aevum.getInstance();
        List<String> authors = plugin.getDescription().getAuthors();
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&a&lAevum #ff7272plugin disabled!"));
        console.sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", authors)));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
}
