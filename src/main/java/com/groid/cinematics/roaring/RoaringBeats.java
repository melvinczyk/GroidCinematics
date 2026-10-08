package com.groid.cinematics.roaring;

/** The Roaring Knight's scene in ticks: the same numbers on the server (which holds it) and every client (which films it). It never speaks. */
public final class RoaringBeats {
    public static final String AURA = "roaring_aura";
    /** The mod's own {@code aura_farm} animation: seven seconds, looping. */
    public static final String ANIM = "animation.roaring_knight.aura_farm";

    private RoaringBeats() {}

    /**
     * <b>Aura</b>: the Dark Fountain's tenant steps out already fighting something that is not there ("as if it has been fighting
     * the whole time"). Low at its feet, the ring of its power drawn on the floor, an orbit while the dark pours up off it, in on
     * its face and the eye, then the burst and the wide shot.
     */
    public static final class Aura {
        public final int feet = 0, orbit = 44, face = 110, burst = 156, title = burst + 14, release = burst + 40, end = release + 30;
    }
}
