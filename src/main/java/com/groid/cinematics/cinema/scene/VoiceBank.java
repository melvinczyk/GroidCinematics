package com.groid.cinematics.cinema.scene;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Each boss's recorded lines, as {@code tools/gen_voice.py} measured them: {@code assets/groidcinematics/voice/<boss>.json}
 * holds every line's length in ticks and its loudness per tick (a digit 0-9). Read from the jar on both sides, so the server
 * and every client lay a scene's beats out from the same numbers (a retaken line moves the beats after it, everywhere).
 */
public final class VoiceBank {
    private record Line(int ticks, String env) {}

    private static final Map<String, Map<String, Line>> BANKS = new HashMap<>();

    private VoiceBank() {}

    private static synchronized Map<String, Line> bank(String boss) {
        return BANKS.computeIfAbsent(boss, b -> {
            Map<String, Line> lines = new HashMap<>();
            String path = "/assets/" + GroidCinematics.MOD_ID + "/voice/" + b + ".json";
            try (InputStream in = VoiceBank.class.getResourceAsStream(path)) {
                if (in == null) {
                    GroidCinematics.LOG.warn("[cine] no voice bank {}", path);
                    return lines;
                }
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (var e : root.getAsJsonObject("lines").entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    lines.put(e.getKey(), new Line(o.get("ticks").getAsInt(), o.has("env") ? o.get("env").getAsString() : ""));
                }
            } catch (Exception ex) {
                GroidCinematics.LOG.error("[cine] bad voice bank {}", path, ex);
            }
            return lines;
        });
    }

    /** The line's length in ticks, or {@code fallback} when it has not been recorded. */
    public static int ticks(String boss, String line, int fallback) {
        Line l = bank(boss).get(line);
        return l == null ? fallback : l.ticks;
    }

    /** How loud the line is {@code t} ticks in, 0..1 (0 before and after it). */
    public static float level(String boss, String line, float t) {
        Line l = bank(boss).get(line);
        if (l == null || t < 0 || t >= l.env.length()) return 0;
        int i = (int) t;
        float a = (l.env.charAt(i) - '0') / 9F;
        float b = i + 1 < l.env.length() ? (l.env.charAt(i + 1) - '0') / 9F : 0;
        return a + (b - a) * (t - i);
    }
}
