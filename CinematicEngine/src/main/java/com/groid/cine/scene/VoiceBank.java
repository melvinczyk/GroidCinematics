package com.groid.cine.scene;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cine.CinematicEngine;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Each speaker's recorded lines: {@code assets/<namespace>/voice/<bank>.json} holds every line's length in ticks and its loudness per tick
 * (a digit 0-9), as the recording tool measured them (Groid World's is {@code tools/gen_voice.py}). Read from the jars on both sides, so the
 * server and every client lay a scene's beats out from the same numbers (a retaken line moves the beats after it, everywhere).
 * <p>
 * A bank is named {@code "ignis"} (looked for in every namespace a mod registered, {@link #register}, first found wins) or {@code "mymod:ignis"}.
 * Its line {@code l} is the sound {@code <namespace>:voice.<bank>.<l>}, subtitled by the lang key {@code cine.<namespace>.<bank>.<l>}.
 */
public final class VoiceBank {
    private record Line(int ticks, String env) {}

    private record Bank(String namespace, Map<String, Line> lines) {}

    private static final Map<String, Bank> BANKS = new HashMap<>();
    private static final List<String> NAMESPACES = new ArrayList<>();

    private VoiceBank() {}

    /** A mod ships voice banks under {@code assets/<namespace>/voice/}. */
    public static synchronized void register(String namespace) {
        if (!NAMESPACES.contains(namespace)) NAMESPACES.add(namespace);
        BANKS.values().removeIf(b -> b.lines.isEmpty());
    }

    /** The namespace the bank's sounds and subtitles are under (the first registered one if it is nowhere). */
    public static String namespace(String bank) {
        return bank(bank).namespace;
    }

    /** The bank's own name, without its namespace. */
    public static String name(String bank) {
        int i = bank.indexOf(':');
        return i < 0 ? bank : bank.substring(i + 1);
    }

    private static synchronized Bank bank(String id) {
        return BANKS.computeIfAbsent(id, b -> {
            int i = b.indexOf(':');
            List<String> where = i >= 0 ? List.of(b.substring(0, i)) : NAMESPACES;
            String name = name(b);
            for (String ns : where) {
                String path = "/assets/" + ns + "/voice/" + name + ".json";
                try (InputStream in = open(ns, name)) {
                    if (in == null) continue;
                    Map<String, Line> lines = new HashMap<>();
                    JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                    for (var e : root.getAsJsonObject("lines").entrySet()) {
                        JsonObject o = e.getValue().getAsJsonObject();
                        lines.put(e.getKey(), new Line(o.get("ticks").getAsInt(), o.has("env") ? o.get("env").getAsString() : ""));
                    }
                    return new Bank(ns, lines);
                } catch (Exception ex) {
                    CinematicEngine.LOG.error("[cine] bad voice bank {}", path, ex);
                }
            }
            CinematicEngine.LOG.warn("[cine] no voice bank '{}' in {}", b, where);
            return new Bank(where.isEmpty() ? CinematicEngine.MOD_ID : where.get(0), new HashMap<>());
        });
    }

    /**
     * The bank's file, read from the jar of the mod that owns the namespace: the engine's own class loader cannot see into another mod's jar
     * (each mod is its own module), and a bank not found here sets every line in every scene to its fallback length.
     */
    @Nullable
    private static InputStream open(String ns, String name) throws java.io.IOException {
        var info = ModList.get() == null ? null : ModList.get().getModFileById(ns);
        if (info != null) {
            Path p = info.getFile().findResource("assets", ns, "voice", name + ".json");
            if (Files.exists(p)) return Files.newInputStream(p);
        }
        return VoiceBank.class.getResourceAsStream("/assets/" + ns + "/voice/" + name + ".json");
    }

    /** The line's length in ticks, or {@code fallback} when it has not been recorded. */
    public static int ticks(String bank, String line, int fallback) {
        Line l = bank(bank).lines.get(line);
        return l == null ? fallback : l.ticks;
    }

    /** How loud the line is {@code t} ticks in, 0..1 (0 before and after it). */
    public static float level(String bank, String line, float t) {
        Line l = bank(bank).lines.get(line);
        if (l == null || t < 0 || t >= l.env.length()) return 0;
        int i = (int) t;
        float a = (l.env.charAt(i) - '0') / 9F;
        float b = i + 1 < l.env.length() ? (l.env.charAt(i + 1) - '0') / 9F : 0;
        return a + (b - a) * (t - i);
    }
}
