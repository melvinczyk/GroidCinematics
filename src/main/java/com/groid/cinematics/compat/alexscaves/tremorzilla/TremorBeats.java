package com.groid.cinematics.compat.alexscaves.tremorzilla;

/**
 * The Tremorzilla's scenes and set pieces in ticks, the same numbers on the server (which holds it) and every client (which
 * films it). A kaiju: it never speaks. Its own roars (Alex's Caves', Citadel, 60 ticks each) are what it does.
 * Two cutscenes (it rises, it goes Ultra); the turn to ash and the death play out in the world, the fight's camera kept.
 */
public final class TremorBeats {
    public static final String WAKE = "tremor_wake", ULTRA = "tremor_ultra", AWAKEN = "tremor_awaken";
    public static final int ROAR = 60;

    public enum Kind { WAKE, ULTRA }

    private TremorBeats() {}

    /**
     * It Rises: the ground shakes under a still sky, cracks open in green light out from one spot, its spines break the
     * surface and the whole of it climbs up out of the earth. It roars; its spines light from the tail to the head, it
     * throws its atomic breath level across the land, and the horizon goes up.
     */
    public static final class Wake {
        public final int quake = 0, fissure = 40, breach = 90, risen = 175, roar = 186, charge = 250, beam = 282, blast = 300, beamEnd = 342,
                title = 300, end = 396;
    }

    /**
     * Ultra, critical mass: hurt and bowed, steam leaving it; red cracks run over the grey hide as the core takes hold, the
     * light gathers in its chest, and the nuclear pulse goes off in a dome. Out of the white it stands red-veined, roars, and
     * puts a red breath into the sky.
     */
    public static final class Ultra {
        public final int bow = 0, veins = 36, core = 104, pulse = 160, roar = 196, beam = 250, beamEnd = 304, title = 214, end = 336;
    }

    /**
     * The Drowned Father wakes (after the Fledgling's blast): black, then two eyes open in the dark, far off and high, and
     * hold on the player. Plays at the place it fell; sets {@code DagonAwake}.
     */
    public static final class Awaken {
        public final int dark = 0, lit = 50, eye1 = 84, eye2 = 104, stare = 150, title = 160, end = 260;
    }

    /** The turn to ash (two thirds health), in the world: it reels, smoke pours off it, the hide greys in flickers, it roars, the pulse goes off. */
    public static final class Ash {
        public final int flicker = 10, turn = 56, roar = 60, pulse = 92, end = 104;
    }

    /** Death, in the world: it does not fall. Held standing, the core runs away (siren, light through it), then it goes up in a nuclear blast. */
    public static final class Death {
        public final int roar = 16, siren = 40, blast = 130;
    }
}
