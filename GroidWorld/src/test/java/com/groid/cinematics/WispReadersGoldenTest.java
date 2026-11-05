package com.groid.cinematics;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Split out of WispGoldenTest so Gradle runs it in its own test JVM, in parallel with the others. */
class WispReadersGoldenTest {
    /** Every case sentence, through every reader that takes sentences as arguments. */
    @Test void readers() throws Exception {
        String[] all = WispGoldenTest.sentences();
        var rng = Class.forName(WispGoldenTest.WISP + "WispQA").getDeclaredField("RNG");      // its sample answer is a random pick: seed it
        rng.setAccessible(true);
        for (String cls : List.of("WispCalc", "WispQA", "WispJunkAsk", "WispScanAsk", "WispUndo", "WispAffect", "WispMemory", "WispView", "WispGive")) {
            ((java.util.Random) rng.get(null)).setSeed(7);                       // right before each run: other tests draw from it too
            Golden.check("wisp_reader_" + cls, WispGoldenTest.run(cls, all));
        }
    }
}
