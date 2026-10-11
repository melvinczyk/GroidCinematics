package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * The words players actually use, loaded into {@link WispTalk} on top of its core cues: slang ("ayo", "bet", "no cap", "my bad"), shorthand ("brb", "gtg", "afk"),
 * and plain English in far more of the ways people say it. They live in {@code assets/groidcinematics/wisp_lexicon.txt} (one phrase a line:
 * {@code C|INTENT|weight|phrase}, or {@code G|TABLE|value|phrase} for the gift, place, topic, chat and tally tables), so adding a phrase never means touching code.
 * A phrase may hold a slot, {@code {color}}: it stands for every colour word ({@link WispColor#WORDS}), so "turn {color}" is one line, not twenty-eight.
 * Stretched and misspelt words are handled by the matcher, and "bro", "bruh", "dude" and the like are filler to it, so none of the phrases need them.
 * Nothing here is checked by hand: {@code WispTalk --check} parses every phrase back and reports any that another intent outbids.
 */
final class WispLexicon {
    static final String FILE = "/assets/groidcinematics/wisp_lexicon.txt";

    private WispLexicon() {}

    /** The phrases a line stands for: itself, or one for each value of the slot it holds. */
    static java.util.List<String> expand(String phrase) {
        if (!phrase.contains("{color}")) return java.util.List.of(phrase);
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String c : WispColor.WORDS) out.add(phrase.replace("{color}", c));
        return out;
    }

    static void load() {
        try (InputStream in = WispLexicon.class.getResourceAsStream(FILE)) {
            if (in == null) return;                                                         // no phrasebook: the core cues still work
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line; (line = r.readLine()) != null; ) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.split("\\|", 4);
                if (f.length < 4) continue;
                try {
                    if (f[0].equals("C")) for (String phrase : expand(f[3])) WispTalk.cue(Intent.valueOf(f[1]), Double.parseDouble(f[2]), phrase);
                    else if (f[0].equals("R")) WispTalk.rx(Intent.valueOf(f[1]), Double.parseDouble(f[2]), f[3]);
                    else if (f[0].equals("G")) {
                        Map<String, String> table = switch (f[1]) {
                            case "GIFTS" -> WispTalk.GIFTS;
                            case "TALLIES" -> WispTalk.TALLIES;
                            case "STRUCTURES" -> WispTalk.STRUCTURES;
                            case "TOPICS" -> WispTalk.TOPICS;
                            case "CHATS" -> WispTalk.CHATS;
                            default -> null;
                        };
                        if (table != null) table.put(String.join(" ", WispTalk.tokens(f[3])), f[2]);
                    }
                } catch (IllegalArgumentException ignored) {                                // a line with an intent that no longer exists: skipped
                }
            }
        } catch (java.io.IOException ignored) {
        }
    }
}
