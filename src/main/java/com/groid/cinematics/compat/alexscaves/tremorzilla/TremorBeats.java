package com.groid.cinematics.compat.alexscaves.tremorzilla;

/**
 * The Tremorzilla's scenes in ticks, the same numbers on the server (which holds it) and every client (which films it).
 * A kaiju: it never speaks. Its own roars (Alex's Caves', Citadel, 60 ticks each) are what it does.
 */
public final class TremorBeats {
    public static final String WAKE = "tremor_wake", ASH = "tremor_ash", ULTRA = "tremor_ultra", DEATH = "tremor_fall";
    public static final int ROAR = 60;

    public enum Kind { WAKE, ASH, ULTRA, DEATH }

    private TremorBeats() {}

    /**
     * It Rises: a green storm over the spot, lightning into it, then it is there; it roars, then throws its atomic breath
     * straight up into the storm and the clouds burn.
     */
    public static final class Wake {
        public final int storm = 0, strike = 48, reveal = 112, roar = 124, charge = 172, beam = 236, beamEnd = 300, title = 214, end = 360;
    }

    /**
     * Phase two, the transformation: a slow wide look at it standing, its spines charging, then close on the chest as the
     * green skin cracks and the charred grey comes up through it; the spines let go and it roars, seen from the ground.
     */
    public static final class Ash {
        public final int charge = 12, crack = 56, turn = 132, roar = 138, beam = 228, beamEnd = 292, end = 336;
    }

    /**
     * Ultra, the transformation: held, its spines charge and flicker between green and violet as the core goes critical,
     * a white flash and it is black and violet; the second roar, and a violet breath into the sky.
     */
    public static final class Ultra {
        public final int charge = 10, flicker = 70, turn = 118, roar = 128, beam = 232, beamEnd = 296, title = 196, end = 350;
    }

    /**
     * It Falls: it does not go over. It staggers, roars at the sky one last time, its breath sputters out of it, the core
     * runs away until it is lit through, and the meltdown takes it whole.
     */
    public static final class Death {
        public final int stagger = 0, roar = 24, beam = 124, beamEnd = 176, core = 176, melt = 256, title = 270, end = 366;
    }
}
