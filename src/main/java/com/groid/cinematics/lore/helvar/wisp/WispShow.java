package com.groid.cinematics.lore.helvar.wisp;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The Wisp showing off: which trick was asked for, and its impressions of the bosses. An impression is only ever one of the lines the boss itself speaks in the pack (the barks in
 * {@code tools/gen_voice.py}, copied to {@code qa/wisp_impressions.json} by {@code tools/gen_wisp_impressions.py}), so it makes up nothing.
 */
final class WispShow {
    private static Map<String, List<String>> lines;
    private static final Map<String, String> NAMES = new HashMap<>();

    static {
        NAMES.put("ignis", "Ignis");
        NAMES.put("helvar", "Helvar");
        NAMES.put("scylla", "Scylla");
        NAMES.put("maledictus", "Maledictus");
        NAMES.put("azazel", "Azazel");
        NAMES.put("obliterator", "the Obliterator");
    }

    private static final String[] OPEN = {"Ahem. Here's my %s:", "Clears throat. %s, as best I can:", "Okay, okay. My %s:"};
    private static final String[] CLOSE = {"How was that?", "I practiced in the dark.", "Don't tell them I did that.", "Too much? It was too much.", "My voice doesn't go that low. I did my best."};

    private WispShow() {}

    private static void load() {
        lines = new HashMap<>();
        try (var in = WispShow.class.getResourceAsStream("/assets/groidcinematics/qa/wisp_impressions.json")) {
            if (in == null) return;
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String k : o.keySet()) {
                List<String> l = new ArrayList<>();
                o.getAsJsonArray(k).forEach(e -> l.add(e.getAsString()));
                lines.put(k, l);
            }
        } catch (Exception e) {
            lines.clear();
        }
    }

    /** One of a boss's own lines, in the Wisp's small voice. The boss is the one named in the text, or a random one. */
    static List<String> impression(ServerPlayer p, String text, RandomSource r) {
        if (lines == null) load();
        if (lines.isEmpty()) return List.of("I'd love to, but I've forgotten how they sound.");
        String t = text.toLowerCase(Locale.ROOT), boss = null;
        List<String> known = new ArrayList<>();                                                    // only the ones they have beaten: it has not heard the others speak
        for (String k : lines.keySet()) if (WispProgress.felled(p, k)) known.add(k);
        if (known.isEmpty()) return List.of("I haven't heard anyone worth imitating yet. Beat one of them first, and then I'll know how they sound.");
        for (String k : lines.keySet()) if (t.contains(k)) boss = k;
        if (boss != null && !known.contains(boss)) return List.of("I haven't heard " + NAMES.getOrDefault(boss, boss) + " speak yet. Beat " + (boss.equals("obliterator") ? "it" : "them") + ", and I'll give it a go.");
        if (boss == null) boss = known.get(r.nextInt(known.size()));
        List<String> l = lines.get(boss);
        String name = NAMES.getOrDefault(boss, boss);
        return new ArrayList<>(List.of(String.format(OPEN[r.nextInt(OPEN.length)], name.startsWith("the ") ? name : name + " voice"), WispText.k("“" + l.get(r.nextInt(l.size())) + "”"), CLOSE[r.nextInt(CLOSE.length)]));
    }

    /** Which trick the text names ("do a flip", "dance", "sing me a song", "take a bow"...), or null for "do a trick": it picks one. */
    static String trickOf(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        if (t.contains("flip") || t.contains("loop") || t.contains("barrel")) return "flip";
        if (t.contains("spin") || t.contains("twirl") || t.contains("circle")) return "spin";
        if (t.contains("danc")) return "dance";
        if (t.contains("sing") || t.contains("song") || t.contains("hum")) return "sing";
        if (t.contains("wave")) return "wave";
        if (t.contains("bow")) return "bow";
        if (t.contains("firework")) return "fireworks";
        return null;
    }
}
