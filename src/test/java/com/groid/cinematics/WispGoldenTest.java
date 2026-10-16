package com.groid.cinematics;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pins what the Wisp makes of text today: every tools/wisp_*_cases.txt runner, and every case sentence fed through each
 * pure reader. A refactor must leave all of it byte-identical; a deliberate change re-records with {@code -Pgolden.update}.
 */
class WispGoldenTest {
    /** The Wisp's package: the one line to change when it moves. */
    static final String WISP = "com.groid.cinematics.wisp.";

    static String run(String cls, String... args) throws Exception {
        return Golden.runMain(WISP + cls, args);
    }

    @Test void talkCases() throws Exception { Golden.check("wisp_talk_cases", run("WispTalk", "--cases", "tools/wisp_cases.txt")); }
    @Test void talkAddress() throws Exception { Golden.check("wisp_talk_address", run("WispTalk", "--address", "tools/wisp_addressing_cases.txt")); }
    @Test void talkCount() throws Exception { Golden.check("wisp_talk_count", run("WispTalk", "--count")); }
    @Test void contextCases() throws Exception { Golden.check("wisp_context_cases", run("WispContext", "--cases", "tools/wisp_context_cases.txt")); }
    @Test void contextSplits() throws Exception { Golden.check("wisp_context_splits", run("WispContext", "--splits", "tools/wisp_split_cases.txt")); }
    @Test void giveCases() throws Exception { Golden.check("wisp_give_cases", run("WispGive", "--cases", "tools/wisp_give_cases.txt")); }
    @Test void mindLost() throws Exception { Golden.check("wisp_mind_lost", run("WispMind", "--lost", "tools/wisp_lost_cases.txt")); }
    @Test void mindThanks() throws Exception { Golden.check("wisp_mind_thanks", run("WispMind", "--thanks", "tools/wisp_thanks_cases.txt")); }

    /** Every case sentence, through every reader that takes sentences as arguments. */
    @Test void readers() throws Exception {
        String[] all = sentences();
        var rng = Class.forName(WISP + "WispQA").getDeclaredField("RNG");      // its sample answer is a random pick: seed it
        rng.setAccessible(true);
        for (String cls : List.of("WispCalc", "WispQA", "WispJunkAsk", "WispScanAsk", "WispUndo", "WispAffect", "WispMemory", "WispView", "WispGive")) {
            ((java.util.Random) rng.get(null)).setSeed(7);                       // right before each run: other tests draw from it too
            Golden.check("wisp_reader_" + cls, run(cls, all));
        }
    }

    /** The full parse (intent, slot, score, guess) and the hearing repair of every case sentence, not only the runner's pass count. */
    @Test void parses() throws Exception {
        var parse = Class.forName(WISP + "WispTalk").getMethod("parse", String.class);
        var pick = Class.forName(WISP + "WispHearing").getMethod("pick", List.class);
        StringBuilder out = new StringBuilder();
        for (String s : sentences()) out.append(s).append("  ->  ").append(parse.invoke(null, s)).append("  heard: ").append(pick.invoke(null, List.of(s))).append('\n');
        Golden.check("wisp_parses", out.toString());
    }

    static String[] sentences() throws Exception {
        List<String> out = new ArrayList<>();
        for (String f : List.of("wisp_cases", "wisp_context_cases", "wisp_give_cases", "wisp_relay_cases", "wisp_split_cases", "wisp_addressing_cases", "wisp_junk_cases"))
            for (String line : Files.readAllLines(Path.of("tools/" + f + ".txt"))) {
                if (line.isBlank() || line.startsWith("#")) continue;
                int tab = line.indexOf('\t');
                out.add(tab < 0 ? line.trim() : line.substring(tab + 1).trim());
            }
        return out.toArray(String[]::new);
    }
}
