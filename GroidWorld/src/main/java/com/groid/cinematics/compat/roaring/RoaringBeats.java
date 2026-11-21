package com.groid.cinematics.compat.roaring;

/** The Roaring Knight's scene in ticks: the same numbers on the server (which holds it) and every client (which films it). It never speaks. */
public final class RoaringBeats {
    public static final String UNSEAL = "roaring_unseal";

    private RoaringBeats() {}

    /**
     * <b>The Unsealing</b>. The Knight was the first Ward of the Overworld; it went mad, and the Builders forged a blade that could
     * hold it in a dimension of its own. The Dark World is that prison: the blade still hangs over it, point to its head, in the
     * ring of the Builders' seal. Someone has opened the door with a Knife (a shard of that blade).
     * <pre>
     *  seal    black; low over the floor the seal draws itself in gold, glyph by glyph, round a figure under a huge hanging blade
     *  crane   up the length of the blade to the rings that turn at its hilt
     *  face    close on the bowed Knight, the point a hand's breadth over its head; the blade begins to hum
     *  bow     its own spawn animation starts: it strains against the blade (cracks run down it), till the blade snaps
     *  snap    white; the blade shatters, the seal breaks, the roar (red rings); it hangs in the air as the shards fall
     *  orbit   the camera round it as it rises and then comes down, a turn of the head, the draw of the sword
     *  blink   free: it moves in a ring of blinks round the arena, slashing, the camera cutting with it
     *  lift    it rises, swords up; falls; a white cut runs across the floor to the camera
     *  land    it lands facing whoever came, points; the title
     * </pre>
     */
    public static final class Unseal {
        public final int seal = 0, crane = 64, face = 122, bow = 176;
        /** Its own spawn animation (11 s) runs from {@code bow}: the tremble, the head thrown back at +70, the draw at +176. */
        public final int crack = bow + 30, snap = bow + 68, orbit = bow + 98, turn = bow + 146, draw = bow + 176, drawn = bow + 205, free = bow + 220;
        public final int blinkLen = 14, blinks = 6, blink0 = free, lift = blink0 + blinkLen * blinks + 6, fall = lift + 36, land = fall + 18, point = land + 8,
                title = point + 40, release = title + 70, end = release + 6;
    }
}
