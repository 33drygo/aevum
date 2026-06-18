package dev.drygo.aevum.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.drygo.aevum.Aevum;
import dev.drygo.aevum.mark.Mark;
import dev.drygo.aevum.scope.Scope;
import dev.drygo.aevum.scope.ScopedId;
import dev.drygo.aevum.stopwatch.managers.StopwatchManager;
import dev.drygo.aevum.timer.managers.TimerManager;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

// Persists every timer/stopwatch instance to data.json on shutdown and restores it on startup.
// We store the remaining/elapsed seconds (frozen value, not an absolute time), so server
// downtime is never counted: instances come back exactly where they left off. Each instance's
// running/paused state is preserved.
public final class StateStore {
    private static final String FILE = "data.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private StateStore() {}

    public static void save() {
        JsonObject root = new JsonObject();
        root.add("timers", timerArray());
        root.add("stopwatches", stopwatchArray());

        File file = new File(Aevum.getInstance().getDataFolder(), FILE);
        file.getParentFile().mkdirs();
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            Aevum.getInstance().getLogger().severe("Failed to save " + FILE + ": " + e.getMessage());
        }
    }

    public static void load() {
        File file = new File(Aevum.getInstance().getDataFolder(), FILE);
        if (!file.exists()) return;

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            restoreTimers(root.getAsJsonArray("timers"));
            restoreStopwatches(root.getAsJsonArray("stopwatches"));
        } catch (Exception e) {
            Aevum.getInstance().getLogger().severe("Failed to load " + FILE + ": " + e.getMessage());
            return;
        }
        file.delete(); // consumed; the next clean shutdown writes a fresh snapshot
    }

    private static JsonArray timerArray() {
        JsonArray array = new JsonArray();
        for (String key : TimerManager.getKeys()) {
            ScopedId id = ScopedId.parse(key);
            array.add(entry(id, "remaining", TimerManager.getRemainingTime(key),
                    TimerManager.isPaused(key), TimerManager.getMarks(key)));
        }
        return array;
    }

    private static JsonArray stopwatchArray() {
        JsonArray array = new JsonArray();
        for (String key : StopwatchManager.getKeys()) {
            ScopedId id = ScopedId.parse(key);
            array.add(entry(id, "elapsed", StopwatchManager.getElapsedTime(key),
                    StopwatchManager.isPaused(key), StopwatchManager.getMarks(key)));
        }
        return array;
    }

    private static JsonObject entry(ScopedId id, String secondsField, long seconds,
                                    boolean paused, Map<String, Mark> marks) {
        JsonObject object = new JsonObject();
        object.addProperty("name", id.name());
        object.addProperty("scope", id.scope().name());
        if (id.owner() != null) object.addProperty("owner", id.owner());
        object.addProperty(secondsField, seconds);
        object.addProperty("paused", paused);

        if (!marks.isEmpty()) {
            JsonArray markArray = new JsonArray();
            for (Map.Entry<String, Mark> e : marks.entrySet()) {
                JsonObject m = new JsonObject();
                m.addProperty("label", e.getKey());
                m.addProperty("seconds", e.getValue().seconds());
                m.addProperty("epoch", e.getValue().epochMillis());
                markArray.add(m);
            }
            object.add("marks", markArray);
        }
        return object;
    }

    private static void restoreTimers(JsonArray array) {
        if (array == null) return;
        int count = 0;
        for (JsonElement element : array) {
            JsonObject object = element.getAsJsonObject();
            long remaining = object.get("remaining").getAsLong();
            if (remaining <= 0) continue;
            ScopedId id = scopedId(object);
            TimerManager.createTimer(id, remaining);
            if (object.get("paused").getAsBoolean()) TimerManager.pauseTimer(id.key());
            restoreMarks(object, id, true);
            count++;
        }
        if (count > 0) Aevum.getInstance().getLogger().info("Restored " + count + " timer(s).");
    }

    private static void restoreStopwatches(JsonArray array) {
        if (array == null) return;
        int count = 0;
        for (JsonElement element : array) {
            JsonObject object = element.getAsJsonObject();
            long elapsed = object.get("elapsed").getAsLong();
            ScopedId id = scopedId(object);
            StopwatchManager.createStopwatch(id, elapsed);
            if (object.get("paused").getAsBoolean()) StopwatchManager.pauseStopwatch(id.key());
            restoreMarks(object, id, false);
            count++;
        }
        if (count > 0) Aevum.getInstance().getLogger().info("Restored " + count + " stopwatch(es).");
    }

    private static void restoreMarks(JsonObject object, ScopedId id, boolean isTimer) {
        if (!object.has("marks")) return;
        for (JsonElement element : object.getAsJsonArray("marks")) {
            JsonObject m = element.getAsJsonObject();
            String label = m.get("label").getAsString();
            Mark mark = new Mark(m.get("seconds").getAsLong(), m.get("epoch").getAsLong());
            if (isTimer) TimerManager.putMark(id.key(), label, mark);
            else StopwatchManager.putMark(id.key(), label, mark);
        }
    }

    private static ScopedId scopedId(JsonObject object) {
        String name = object.get("name").getAsString();
        Scope scope = Scope.valueOf(object.get("scope").getAsString());
        String owner = object.has("owner") ? object.get("owner").getAsString() : null;
        return new ScopedId(name, scope, owner);
    }
}
