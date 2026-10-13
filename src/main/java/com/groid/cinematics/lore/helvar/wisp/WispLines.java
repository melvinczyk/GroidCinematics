package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Wisp's written lines for its feelings, its memories, its moods and its errands, by section ({@code wisp_lines.txt}, {@code wisp_lines_world.txt}:
 * {@code =id}, then {@code n:} / {@code s:} / {@code k:} lines, neutral / cold / warm). Text, not code: a section can grow without touching Java. A line
 * picked never repeats the one picked last from that section; {@code {placeholders}} are filled from {@code vars} ("key", "value", ...) and {@code {me}} is
 * what the player is called ({@link WispRecall#call}).
 */
public final class WispLines {
    private WispLines() {}

    private record Section(String[] n, String[] s, String[] k) {}

    private static final String[] FILES = {"/assets/groidcinematics/wisp_lines.txt", "/assets/groidcinematics/wisp_lines_world.txt", "/assets/groidcinematics/wisp_lines_heart.txt",
            "/assets/groidcinematics/wisp_lines_care.txt", "/assets/groidcinematics/wisp_lines_news.txt", "/assets/groidcinematics/wisp_lines_whisper.txt", "/assets/groidcinematics/wisp_lines_pack.txt",
            "/assets/groidcinematics/wisp_lines_battle.txt"};
    private static final Map<String, Section> SECTIONS = new HashMap<>();
    private static final Map<String, Integer> LAST = new HashMap<>();
    private static final String[][] DEFAULTS = {{"{you}", "someone"}, {"{item}", "it"}, {"{to}", "them"}, {"{from}", "someone"}, {"{value}", "that"}, {"{key}", "thing"}, {"{count}", "a few"},
            {"{days}", "a few"}, {"{biome}", "here"}, {"{zone}", "somewhere"}, {"{fact}", "something"}, {"{fact2}", "something"}, {"{old}", "the old one"}};

    static {
        for (String f : FILES)
            try (InputStream in = WispLines.class.getResourceAsStream(f)) {
                if (in == null) continue;
                String id = null;
                List<String> n = new ArrayList<>(), s = new ArrayList<>(), k = new ArrayList<>();
                for (String raw : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    String l = raw.strip();
                    if (l.startsWith("=")) {
                        put(id, n, s, k);
                        id = l.substring(1).trim();
                        n = new ArrayList<>();
                        s = new ArrayList<>();
                        k = new ArrayList<>();
                    } else if (l.length() > 2 && l.charAt(1) == ':' && id != null) {
                        String text = l.substring(2).trim();
                        switch (l.charAt(0)) {
                            case 'n' -> n.add(text);
                            case 's' -> s.add(text);
                            case 'k' -> k.add(text);
                            default -> {
                            }
                        }
                    }
                }
                put(id, n, s, k);
            } catch (java.io.IOException ignored) {
            }
    }

    private static void put(String id, List<String> n, List<String> s, List<String> k) {
        if (id == null || n.isEmpty() && s.isEmpty() && k.isEmpty()) return;
        if (n.isEmpty()) n.addAll(!k.isEmpty() ? k : s);
        SECTIONS.merge(id, new Section(n.toArray(new String[0]), s.toArray(new String[0]), k.toArray(new String[0])), (a, b) -> new Section(cat(a.n, b.n), cat(a.s, b.s), cat(a.k, b.k)));
    }

    private static String[] cat(String[] a, String[] b) {
        String[] c = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }

    public static boolean has(String id) {
        return SECTIONS.containsKey(id);
    }

    /** How it feels about them, as the three registers: -1 cold, 0 neutral, 1 warm. */
    static int temper(ServerPlayer p) {
        return switch (WispFeelings.tier(p, p.level().getGameTime())) {
            case ADORES, FRIENDLY -> 1;
            case COOL, HURT, FED_UP -> -1;
            default -> 0;
        };
    }

    /** A line of {@code id} in the register {@code temper} (cold lines most of the time when cold, warm ones often when warm), filled; null if there is none. */
    static String pick(String id, int temper, RandomSource r, String... vars) {
        Section sec = SECTIONS.get(id);
        if (sec == null) return null;
        String[] pool = temper < 0 && sec.s.length > 0 && r.nextFloat() < 0.8F ? sec.s : temper > 0 && sec.k.length > 0 && r.nextFloat() < 0.6F ? sec.k : sec.n;
        int i = r.nextInt(pool.length), last = LAST.getOrDefault(id + temper, -1);
        if (pool.length > 1 && i == last) i = (i + 1 + r.nextInt(pool.length - 1)) % pool.length;
        LAST.put(id + temper, i);
        String line = pool[i];
        for (int v = 0; v + 1 < vars.length; v += 2) line = line.replace("{" + vars[v] + "}", vars[v + 1]);
        for (String[] d : DEFAULTS) line = line.replace(d[0], d[1]);                  // a value the caller did not have: something that still reads
        return line;
    }

    /** The {@code tier}-th line of {@code id} in order (a section whose lines go further each time), or null once they are all said. */
    static String pickTier(String id, int tier) {
        Section sec = SECTIONS.get(id);
        return sec == null || tier >= sec.n.length ? null : sec.n[tier];
    }

    /** A line of {@code id} as it would say it to {@code p} now, {@code {me}} and {@code {dim}} filled. */
    static String say(ServerPlayer p, String id, String... vars) {
        String line = pick(id, temper(p), p.getRandom(), vars);
        if (line == null) return null;
        line = line.replace("{me}", WispRecall.call(p)).replace("{dim}", WispKnow.dimName((net.minecraft.server.level.ServerLevel) p.level()));
        return line.isEmpty() || !Character.isLowerCase(line.charAt(0)) ? line : Character.toUpperCase(line.charAt(0)) + line.substring(1);     // "{what} is cosy" -> "Your base is cosy"
    }

    /** The sections and how many lines each has: for the test harness. */
    static Map<String, Integer> counts() {
        Map<String, Integer> out = new java.util.TreeMap<>();
        for (var e : SECTIONS.entrySet()) out.put(e.getKey(), e.getValue().n.length + e.getValue().s.length + e.getValue().k.length);
        return out;
    }
}
