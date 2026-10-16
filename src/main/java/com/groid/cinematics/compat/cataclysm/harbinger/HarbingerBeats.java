package com.groid.cinematics.compat.cataclysm.harbinger;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The Harbinger's scenes in ticks, the same numbers on the server (which holds it) and every client (which films it). It
 * never speaks: it is a machine, and its only words are its console's.
 */
public final class HarbingerBeats {
    public static final String BOOT = "harbinger_boot", BOOT_SHORT = "harbinger_boot_short";

    private HarbingerBeats() {}

    /**
     * <b>Boot</b>: the Builders' prototype, hunched dead in the dark of its factory since they walked away from it. A Nether
     * Star is offered. It floats from your hand to the empty socket in its chest and seats with a clang that rings through the
     * factory; light runs out along its plating, steam blows from every vent, its console wakes and reads out what the
     * Builders left in it (PROTOTYPE 01, PATTERN: WITHER, STABILITY 3%, INSTRUCTION: HOLD, never answered), the stability
     * climbs and the whole machine strains against its own power, and then it stands: Cataclysm's own power-up (40 ticks).
     * Between the console and the straining, the camera goes inside its head: its own view, a scan of you in runic readouts, THREAT,
     * ANNIHILATE, and its old instruction (HOLD) fighting the new one until its readout is gibberish.
     */
    public static final class Boot {
        public static final String BANK = "harbinger";
        /** The dormant machine in the dark (0), the star leaves your hand (start), the star seats in the chest (insert). */
        public final int start = 70, insert = 120;
        /** Its console reads (log); it looks up and scans you from inside its own head (scan); locks on (lock); the order (annihilate);
         *  the order fights its old one (glitch); the whole machine strains (surge); it is told to stand (power); it is up; the title. */
        public final int log = 134, scan = 204, lock, annihilate, glitch, surge, power, up, title, release, end;

        public Boot() {
            lock = scan + len("scan", 30) + 22;
            annihilate = lock + len("threat", 46) + 24;
            glitch = annihilate + len("annihilate", 36) + 20;
            surge = glitch + Math.max(60, len("glitch", 110) - 30);
            power = surge + 64;
            up = power + 40;
            title = power + 34;
            release = up + 22;
            end = release + 86;
        }

        private static int len(String line, int fallback) {
            return VoiceBank.ticks(BANK, line, fallback) + 8;
        }
    }
}
