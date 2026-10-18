package com.groid.cinematics.compat.alexscaves.tremorzilla;

/**
 * The Tremorzilla's scenes in ticks, the same numbers on the server (which moves it) and every client (which films it). A kaiju:
 * it never speaks. Everything it does in them is its own: Alex's Caves' walk, roars, spines, charge and beam (its real beam,
 * fired and aimed by {@link TremorBeam}); the only motion of ours is the death (its fall, posed on its own model).
 */
public final class TremorBeats {
    public static final String WAKE = "tremor_wake", SEA = "tremor_sea", ULTRA = "tremor_ultra", DEATH = "tremor_death", AWAKEN = "tremor_awaken";
    /** Alex's Caves' roars run 60 ticks. */
    public static final int ROAR = 60;
    /** Its breath gets ready ({@code ANIMATION_PREPARE_BREATH}) for this long before the beam leaves its jaw. */
    public static final int PREPARE = 16;

    public enum Kind { WAKE, SEA, ULTRA, DEATH }

    private TremorBeats() {}

    /**
     * On land (an egg's hatchling grown, a spawn egg, a command): footfalls shake the ground before anything is seen; a foot comes
     * down by the lens; it walks out of its own dust, huge against the sky; it stops, lowers its head to look, and roars. Its spines
     * light from the tail to the head, and its breath goes out across the land.
     */
    public static final class Wake {
        public final int steps = 0, foot = 50, walk = 96, stop = 190, look = 196, roar = 220, charge = 284, prepare = 344, beam = prepare + PREPARE,
                sweep = beam + 20, beamEnd = beam + 70, title = beamEnd + 6, end = beamEnd + 80;
    }

    /**
     * From the deep ocean (its own natural rising): the sea goes still; its spines break the surface, lit, and cut through the water
     * at the camera; it stands up out of the sea with the water pouring off it, roars, charges, and puts its breath across the sea.
     */
    public static final class Sea {
        public final int still = 0, spines = 50, cut = 70, rise = 170, risen = 240, roar = 250, charge = 316, prepare = 370, beam = prepare + PREPARE,
                beamEnd = beam + 70, title = beamEnd + 6, end = beamEnd + 80;
    }

    /**
     * Ultra, a third of its health left: it reels and smokes, the red comes through its hide in flickers, the spines charge red and
     * the core lets go in a blast that throws everything back; red now, it roars and puts a red beam into the sky.
     */
    public static final class Ultra {
        public final int reel = 0, veins = 30, charge = 60, pulse = 130, roar = 150, prepare = 214, beam = prepare + PREPARE, beamEnd = beam + 54,
                title = 160, end = beamEnd + 34;
    }

    /**
     * Death: the last blow; it reels and roars at the sky; the spines sputter and try a last breath that dies in its jaw; its knees
     * go, it falls forwards flat on its belly, and the light runs out of its spines from the tail to the head. Then the Drowned Father wakes ({@link Awaken}),
     * and {@link #MELTDOWN} ticks later its core goes up in Alex's Caves' nuclear blast.
     */
    public static final class Death {
        public final int blow = 0, roar = 14, sputter = 76, prepare = 104, beam = prepare + PREPARE, choke = beam + 24, knees = 150, fall = 172,
                ground = 196, still = 226, fade = 232, end = 300;
    }

    /** After {@link Awaken}: 15 seconds of siren while the core runs away, then the blast. */
    public static final int MELTDOWN = 300;

    /**
     * The Drowned Father wakes: the dark, deep under the rock; then Dagonzilla's own eyes (Ben's Titans' model and glow) open in it,
     * one and then the other, and hold on the viewer. Plays where it fell; sets {@code DagonAwake}.
     */
    public static final class Awaken {
        public final int dark = 0, rumble = 30, eye1 = 70, eye2 = 104, open = 140, narrow = 200, title = 170, end = 260;
    }

    /** The turn to ash (two thirds health), in the world: it reels, smoke pours off it, the hide greys in flickers, it roars, the pulse goes off. */
    public static final class Ash {
        public final int flicker = 10, turn = 56, roar = 60, pulse = 92, end = 104;
    }
}
