package com.groid.cinematics.boss;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/**
 * How hard each boss's written-number moves land, on top of {@link BossScale}'s factor: {@code config/groidcinematics-bossdamage.json},
 * one number per entity id (1 = as the rule gives). In game: {@code /groid config > Boss fights > Boss move strength}.
 */
public final class BossStrength {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Map<String, Double> values;

    private BossStrength() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-bossdamage.json");
    }

    /** This boss's strength (1 when it has none). */
    public static synchronized double get(String id) {
        load();
        return values.getOrDefault(id, 1.0);
    }

    /** Sets it and saves the file. */
    public static synchronized void set(String id, double v) {
        load();
        values.put(id, v);
        save();
    }

    private static void load() {
        if (values != null) return;
        values = new TreeMap<>();
        Path f = file();
        if (!Files.exists(f)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(f), JsonObject.class);
            JsonObject b = root == null || !root.has("bosses") ? new JsonObject() : root.getAsJsonObject("bosses");
            for (var e : b.entrySet()) values.put(e.getKey(), Math.max(0, e.getValue().getAsDouble()));
        } catch (IOException | RuntimeException e) {
            GroidCinematics.LOG.warn("[bossdmg] {} could not be read ({}): every boss at 1", f.getFileName(), e.toString());
        }
    }

    private static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("_help", "How hard each boss's written-number moves land, times the factor from its live attack damage. "
                + "1 = as that rule gives, 0.5 = half. In game: /groid config > Boss fights > Boss move strength.");
        JsonObject b = new JsonObject();
        values.forEach(b::addProperty);
        root.add("bosses", b);
        try {
            Files.writeString(file(), GSON.toJson(root));
        } catch (IOException e) {
            GroidCinematics.LOG.warn("[bossdmg] {} could not be written: {}", file().getFileName(), e.toString());
        }
    }
}
