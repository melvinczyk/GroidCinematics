package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the Wisp learns from being answered. When it could not read a message and asked "Did you mean '...'?", a yes teaches it: that wording becomes a phrase
 * of its phrasebook, so the next time anyone says it, it simply does it. A no teaches it too: it never asks that guess about those words again.
 * Requests that send it away, change settings or move things (see {@link WispSense#drastic}) need two yeses before they are learned.
 * Server-wide, kept in {@code config/groidcinematics_wisp_learned.txt} ({@code INTENT|yeses|words}, {@code !INTENT|words} for a no), which an operator may edit or delete.
 */
final class WispLearn {
    private WispLearn() {}

    /** A learned phrase is as strong as a written one that is never second-guessed. */
    static final double WEIGHT = 2.7;
    private static final int MIN_WORDS = 2, MAX_WORDS = 10;

    private static final Map<String, Integer> YESES = new HashMap<>();          // "INTENT|words" -> yeses
    private static final Set<String> NOES = new HashSet<>();                   // "INTENT|words"
    private static final Set<String> TAUGHT = new HashSet<>();                 // "INTENT|words" already made a cue
    private static boolean loaded;

    static File file() {
        return new File(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile(), "groidcinematics_wisp_learned.txt");
    }

    /** The words as the phrasebook compares them (slang put right, filler gone): the key a wording is learned under. */
    static String key(String text) {
        return String.join(" ", WispTalk.match(WispTalk.tokens(text)));
    }

    /** At server start: what it learned before goes back into the phrasebook. */
    static synchronized void load() {
        if (loaded) return;
        loaded = true;
        File f = file();
        if (!f.isFile()) return;
        try {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] c = line.split("\\|", 3);
                try {
                    if (c.length == 2 && c[0].startsWith("!")) NOES.add(Intent.valueOf(c[0].substring(1)) + "|" + c[1]);
                    else if (c.length == 3) {
                        Intent i = Intent.valueOf(c[0]);
                        YESES.put(i + "|" + c[2], Integer.parseInt(c[1]));
                        teach(i, c[2]);
                    }
                } catch (IllegalArgumentException ignored) {                       // an intent that no longer exists, or a bad count
                }
            }
        } catch (java.io.IOException ignored) {
        }
    }

    /** They said yes to "did you mean {@code i}?" about {@code text}. */
    static synchronized void yes(String text, Intent i) {
        String k = key(text);
        int n = k.split(" ").length;
        if (i == null || i == Intent.UNKNOWN || n < MIN_WORDS || n > MAX_WORDS) return;
        String id = i + "|" + k;
        NOES.remove(id);
        int yeses = YESES.merge(id, 1, Integer::sum);
        teach(i, k);
        save();
        if (yeses == 1) org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("[wisp] learned '{}' as {}{}", k, i, needs(i) > 1 ? " (needs one more yes)" : "");
    }

    /** They said no to "did you mean {@code i}?" about {@code text}: it does not ask that again. */
    static synchronized void no(String text, Intent i) {
        String k = key(text);
        if (i == null || k.isEmpty()) return;
        NOES.add(i + "|" + k);
        save();
    }

    /** Was this guess about these words already turned down? */
    static synchronized boolean refused(String text, Intent i) {
        return i != null && NOES.contains(i + "|" + key(text));
    }

    private static int needs(Intent i) {
        return WispSense.drastic(i) ? 2 : 1;
    }

    private static void teach(Intent i, String words) {
        String id = i + "|" + words;
        if (TAUGHT.contains(id) || YESES.getOrDefault(id, 0) < needs(i)) return;
        if (WispTalk.learn(i, WEIGHT, words)) TAUGHT.add(id);
    }

    static synchronized int count() {
        return TAUGHT.size();
    }

    private static void save() {
        List<String> out = new ArrayList<>();
        out.add("# What the Wisp learned from 'did you mean...?' answers. INTENT|yeses|words, or !INTENT|words for a no. Safe to edit or delete (server restart to reload).");
        YESES.forEach((id, n) -> {
            String[] c = id.split("\\|", 2);
            out.add(c[0] + "|" + n + "|" + c[1]);
        });
        for (String id : NOES) out.add("!" + id);
        try {
            Files.write(file().toPath(), out, StandardCharsets.UTF_8);
        } catch (java.io.IOException ignored) {
        }
    }
}
