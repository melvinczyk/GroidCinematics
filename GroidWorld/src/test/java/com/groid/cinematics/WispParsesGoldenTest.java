package com.groid.cinematics;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Split out of WispGoldenTest so Gradle runs it in its own test JVM, in parallel with the others. */
class WispParsesGoldenTest {
    /** The full parse (intent, slot, score, guess) and the hearing repair of every case sentence, not only the runner's pass count. */
    @Test void parses() throws Exception {
        var parse = Class.forName(WispGoldenTest.WISP + "WispTalk").getMethod("parse", String.class);
        var pick = Class.forName(WispGoldenTest.WISP + "WispHearing").getMethod("pick", List.class);
        StringBuilder out = new StringBuilder();
        for (String s : WispGoldenTest.sentences()) out.append(s).append("  ->  ").append(parse.invoke(null, s)).append("  heard: ").append(pick.invoke(null, List.of(s))).append('\n');
        Golden.check("wisp_parses", out.toString());
    }
}
