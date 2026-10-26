package com.groid.cinematics.compat.ydtwo.twisted;

/**
 * The Twisted Warden's intro in ticks, the same numbers on the server (which holds it) and every client (which films it). It never
 * speaks: the ground, the souls under it, and its own climb out.
 */
public final class TwistedBeats {
    public static final String WAKE = "twisted_wake";

    /** The mod's own intro (its climb out of the ground): {@code TwistedWardenEntity.INTRO_TOTAL_TICKS}, kept here so the scene needs no class of its mod. */
    public static final int INTRO = 130;

    private TwistedBeats() {}

    /**
     * Out of the Dark: a stretch of ground like any other. The ground trembles; cracks run out from one spot, souls rise out of
     * them whispering, the tremors build to a roll; the ground humps and bursts, and it climbs out in its own intro (a hand
     * through first, then the rest of it standing), the camera drawn up the length of it, and the title.
     */
    public static final class Wake {
        public final int trembles = 20, cracks = 56, souls = 84, heave = 112, burst = 148, release = 152;
        /** In the mod's intro: its hand breaks the ground, its body comes up, it stands. */
        public final int hand, body, stood, title, end;

        public Wake() {
            hand = release + 6;
            body = release + 48;
            stood = release + INTRO - 12;
            title = release + INTRO - 6;
            end = release + INTRO + 64;
        }
    }
}
