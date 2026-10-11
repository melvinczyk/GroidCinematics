package com.groid.cinematics.lore.helvar.wisp;

import java.util.List;

/**
 * Speech-to-text gives several readings of what was said, and a small model often hears "wisp" as "with" and "azazel" as "as as l". The Wisp picks the reading that makes
 * most sense to <em>it</em>: one that is spoken to it, parses as something it can do, or matches a question it knows, with a small nod to the recognizer's own order.
 * Pure text, no Minecraft.
 */
public final class WispHearing {
    private WispHearing() {}

    private static final java.util.Map<String, String> HEARD = new java.util.LinkedHashMap<>();
    private static final String[] NAMES = {"azazel", "helvar", "ignis", "obliterator", "leviathan", "scylla", "maledictus", "papon", "nehemoth", "cataclysm", "apotheosis", "harbinger", "enderite", "netherite", "underzealot", "quetzalcoatl", "kukulkan", "tremorzilla", "luxtructosaurus", "cornelia", "hadean", "ashlord", "sanctum", "wisp"};
    private static java.util.Map<String, String> sounds;                       // skeleton -> subject word

    static {
        try (var in = WispHearing.class.getResourceAsStream("/assets/groidcinematics/wisp_hearing.txt")) {
            if (in != null) {
                var r = new java.io.BufferedReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
                for (String l; (l = r.readLine()) != null; ) {
                    int i = l.indexOf("=>");
                    if (!l.startsWith("#") && i > 0) HEARD.put(l.substring(0, i).trim(), l.substring(i + 2).trim());
                }
            }
        } catch (java.io.IOException ignored) {
        }
    }

    /** A rough way a word sounds: s and z alike, c and k alike, "ph" as f, vowels and h/w/y after the first letter dropped, doubled letters one. */
    static String skeleton(String w) {
        String t = w.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]", "").replace("ph", "f").replace("ck", "k").replace("wh", "w").replace("x", "ks").replace("q", "k").replace("z", "s").replace("c", "k");
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (i > 0 && "aeiouhwy".indexOf(c) >= 0) continue;
            if (b.length() > 0 && b.charAt(b.length() - 1) == c) continue;
            b.append(c);
        }
        return b.toString();
    }

    private static int edit(String a, String b) {
        int[] prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) cur[j] = Math.min(Math.min(cur[j - 1], prev[j]) + 1, prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[b.length()];
    }

    /**
     * Puts right what it hears wrongly: the known mishearings ({@code wisp_hearing.txt}), then any run of one to three words that sounds like a name the Wisp knows ("as as l" is
     * "azazel") and is nearly spelt like it. Both are about the pack's own words, which a general speech model has never met.
     */
    public static String correct(String text) {
        String t = " " + text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").trim() + " ";
        for (var e : HEARD.entrySet()) t = t.replace(" " + e.getKey() + " ", " " + e.getValue() + " ");
        if (sounds == null) {
            sounds = new java.util.HashMap<>();
            for (String w : NAMES) sounds.put(skeleton(w), w);
            for (String f : new String[]{"wisp_mobs.txt", "wisp_items.txt", "wisp_mobs_pack.txt", "wisp_items_pack.txt", "wisp_items_relics.txt"})                    // the pack's own long names: a general model has never met "nehemoth"
                try (var in = WispHearing.class.getResourceAsStream("/assets/groidcinematics/qa/" + f)) {
                    if (in == null) continue;
                    for (String l : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n"))
                        if (l.startsWith("~")) for (String part : l.substring(1).trim().replaceAll("^[a-z0-9_.-]*:", "").split("[_/.]")) if (part.length() >= 7 && part.matches("[a-z]+")) sounds.putIfAbsent(skeleton(part), part);
                } catch (java.io.IOException ignored) {
                }
        }
        String[] w = t.trim().split(" ");
        java.util.List<String> out = new java.util.ArrayList<>();
        for (int i = 0; i < w.length; ) {
            boolean done = false;
            for (int n = Math.min(3, w.length - i); n >= 1 && !done; n--) {
                String run = String.join("", java.util.Arrays.copyOfRange(w, i, i + n));
                String word = sounds.get(skeleton(run));
                if (word != null && !run.equals(word) && run.length() >= 4 && edit(run, word) <= word.length() / 3 + (n > 1 ? 1 : 0)) {
                    out.add(word);
                    i += n;
                    done = true;
                }
            }
            if (!done) out.add(w[i++]);
        }
        return String.join(" ", out);
    }

    /** How well this reading fits what the Wisp understands (0..~2). */
    static double fit(String text) {
        String fixed = WispTalk.voiceFix(correct(text));
        double s = 0;
        WispTalk.Parse p = WispTalk.parse(fixed);
        if (p.intent() != WispTalk.Intent.UNKNOWN) s = Math.max(s, Math.min(1.0, p.score() / 3.0));
        s = Math.max(s, WispQA.confidence(fixed));
        if (WispTalk.addressed(fixed)) s += 0.35;                           // "hey wisp ...": spoken to it
        return s;
    }

    /** The best of the readings (most likely first), put right for its name. */
    public static String pick(List<String> readings) {
        String best = null;
        double top = -1;
        for (int i = 0; i < readings.size(); i++) {
            double sc = fit(readings.get(i)) + Math.max(0, 0.4 - 0.05 * i);
            if (sc > top) {
                top = sc;
                best = readings.get(i);
            }
        }
        return best == null ? "" : WispTalk.voiceFix(correct(best));
    }
}
