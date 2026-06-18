package dev.drygo.aevum.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeUtils {

    private static final Pattern UNITS = Pattern.compile("(\\d+)([dhms])");

    private TimeUtils() {}

    // Parses "90", "90s", "5m", "1h30m", "2d" -> seconds. Returns -1 if invalid.
    public static long parseSeconds(String input) {
        if (input == null || input.isBlank()) return -1;
        String s = input.trim().toLowerCase();

        // plain number = seconds
        if (s.matches("\\d+")) {
            try { return Long.parseLong(s); } catch (NumberFormatException e) { return -1; }
        }

        // otherwise it must be a clean sequence of <number><unit> tokens
        if (!s.matches("(\\d+[dhms])+")) return -1;

        long total = 0;
        Matcher m = UNITS.matcher(s);
        while (m.find()) {
            long value = Long.parseLong(m.group(1));
            switch (m.group(2)) {
                case "d" -> total += value * 86400;
                case "h" -> total += value * 3600;
                case "m" -> total += value * 60;
                case "s" -> total += value;
            }
        }
        return total;
    }

    public static String format(long seconds) {
        long hours   = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs    = seconds % 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, secs);
        }
        return String.format("%02d:%02d", minutes, secs);
    }
}
