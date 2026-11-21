package com.groid.cinematics.compat.cataclysm.remnant;

/** The Ancient Remnant's scenes in ticks: the same numbers on the server (which holds it) and every client (which films it). It never speaks: a Titan does not. */
public final class RemnantBeats {
    public static final String WAKE = "remnant_wake", WAKE_SHORT = "remnant_wake_short";
    /** Cataclysm's own awakening (attack state 2), in ticks. */
    public static final int AWAKEN = 80;

    private RemnantBeats() {}

    /**
     * <b>The Dry One</b>: the Pharaoh's inscription over the sleeping Titan, the Necklace of the Desert offered, and what the Titan
     * remembers: it walked the dunes before the Builders; a cult raised a pyramid over it to be kept as it is kept, and asked it for
     * its deathlessness; they went to bone. Then the hourglass of the room runs out, the sand pours into it, and it wakes.
     */
    public static final class Wake {
        /** The chamber in the dark with the inscription (card); the necklace leaves your hand (offer); it seats on the Titan (seat). */
        public final int card = 10, offer = 108, seat = 150;
        /** The memory: the Titan walking, charging and roaring across the dunes (dune); the pyramid raised over it (pyramid); the cult at its
         *  bowls (rite); the cult going to bone (bone). */
        public final int dune = 176, pyramid = 252, rite = 306, bone = 354;
        /** Back in the chamber: the hourglass over it (glass); the room's sand pours into it (drain); Cataclysm's own awakening starts (power). */
        public final int glass = 398, drain = 412, power = 484, title = power + 38, release = power + AWAKEN, end = release + 56;
    }
}
