package com.groid.cinematics.alexscaves.tremorzilla;

/**
 * The Tremorzilla's scenes in ticks, the same numbers on the server (which holds it) and every client (which films it).
 * A kaiju: it never speaks. Its own roars (Alex's Caves', Citadel, 60 ticks each) are what it does.
 */
public final class TremorBeats {
    public static final String WAKE = "tremor_wake", ULTRA = "tremor_ultra", DEATH = "tremor_fall";
    public static final int ROAR = 60;

    public enum Kind { WAKE, ULTRA, DEATH }

    private TremorBeats() {}

    /** The Kaiju Rises: a green storm over the spot, lightning into it, then it is there, and roars. */
    public static final class Wake {
        public final int storm = 0, strike = 48, reveal = 112, roar = 124, title = 144, end = 236;
    }

    /** Ultra: held in place, its spines charge to full and burn, then the second roar. */
    public static final class Ultra {
        public final int charge = 10, full = 78, roar = 84, title = 104, end = 196;
    }

    /** The Kaiju Falls: it goes over, its core runs away, and the meltdown takes the body. */
    public static final class Death {
        public final int fall = 0, core = 70, melt = 140, title = 150, end = 236;
    }
}
