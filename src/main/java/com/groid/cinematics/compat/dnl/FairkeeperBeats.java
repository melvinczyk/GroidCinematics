package com.groid.cinematics.compat.dnl;

/**
 * The Fairkeepers' scene in ticks, the same numbers on the server and every client. They are stone and never speak (the lore: lifeless
 * golems made in the likeness of the World Serpents, to scare searchers away from the Throne), so there are no voice lines.
 */
public final class FairkeeperBeats {
    public static final String WAKE = "fairkeepers_wake";
    /** The mod's own timeline from the idol being used (measured): the serpents are made at 58, burst in and cross the room, and are idle at about 275. */
    public static final int SPAWN = 58, CROSS = 200, IDLE = 276;

    private FairkeeperBeats() {}

    /**
     * <b>The Duel of Duality</b>: the Redstone Idol set in the Serpent Caller; the stone wakes and the temple shakes; two stone serpents
     * (Boros, Ouros) wake in turn: Boros breaks out of the wall high up and dives under the floor; Ouros comes up through it; they cross the room over the caller and rear up to hold it.
     */
    public static final class Wake {
        /** The idol takes (0); the room shakes (rumble); the serpents are made (spawn); they cross over the caller (cross); the title (title). */
        public final int idol = 0, rumble = 34, spawn = SPAWN, diveEnd = 118, burst = 182, cross = 214, title = IDLE, release = IDLE + 24, end = IDLE + 96;
    }
}
