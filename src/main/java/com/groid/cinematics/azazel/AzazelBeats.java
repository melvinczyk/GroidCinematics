package com.groid.cinematics.azazel;

/**
 * The Divine Chariot's scenes in ticks: the same numbers on the server (which holds it) and every client (which films it).
 * He has no voice: what he says is typed out a letter at a time with a blip for each ({@code azazel/client/AzazelTalk}), as a
 * sound that sounds like talking, so the lines' lengths come from here and not from any recording.
 */
public final class AzazelBeats {
    public static final String DESCENT = "azazel_descent";
    public static final String FALL = "azazel_fall";
    /** The two phases the mod marks (50% and 25% health): {@code PHASE[0]} the first, {@code PHASE[1]} the second. */
    public static final String[] PHASE = {"azazel_phase1", "azazel_phase2"};

    private AzazelBeats() {}

    /**
     * <b>The Descent</b>, every time the Chariot comes (the rite finished at the Blackstone Socle, an egg, a command, the Entity
     * Respawner re-forming him): his mind, moved into the Nether, answers.
     * <pre>
     *  dark     black; the rite's ring on the floor draws itself, a bell
     *  ring     the ring lights, gold and ancient debris, sparks climbing
     *  column   the roof opens in a column of light; ash falls; wings beat somewhere above
     *  descend  the Chariot comes down the column (his own spawn animation); the hall shakes
     *  touch    he lands: a ring of gold goes out through the hall
     *  mask     close on the faceless mask, burning
     *  hands    "Hold out your hands."  (first person: yours rise)
     *  wider    "Wider."
     *  work     "...You carry my work."  (every gem you carry is drawn towards him)
     *  title    THE DIVINE CHARIOT
     * </pre>
     */
    public static final class Descent {
        public final int dark = 0, ring = 56, column = 150, descend = 236, touch = 330, mask = 352, hands = 400, handsEnd = 446, wider = 484, widerEnd = 500,
                work = 544, workEnd = 590, title = 636, release = 700, end = 712;
    }

    /**
     * <b>The Mind Broken</b>, his death. The mod's own end (his last line, the gold, the barrel) is kept; this is filmed over it and
     * the mod's ending is let run once it is done. His mind, dying, speaks to his body ("my lord"):
     * <pre>
     *  fall     he cracks; the stagger; the mod's own death animation plays whole
     *  sorry    "I'm sorry I failed to meet your expectations, my lord..."  (the mod's own line)
     *  root     what the Grown kept in the root of the world, and the hand that closed on it (apotheosis)
     *  mind     why he was two: the mind to the fire, the body to the stone
     *  fool     the knight he gave a throne to
     *  hold     what he condensed, let go
     *  crack    the mask breaks; light tears out of him and goes down through the floor
     *  dive     the light, through the Nether, out of frame
     *  ladder   black; the rarities stand up one by one, the new ones last
     *  loose    gems go out over the world; what has changed is told
     *  title    THE MIND BROKEN, over the empty hall
     * </pre>
     */
    public static final class Fall {
        public final int fall = 0, sorry = 40, sorryEnd = 118, root = 164, rootEnd = 284, mind = 330, mindEnd = 440, fool = 486, foolEnd = 604, hold = 650, holdEnd = 742,
                crack = 786, plunge = 830, dive = 842, black = 924, ladder = 960, newTiers = 1090, loose = 1170, title = 1260, release = 1332, end = 1344;
    }

    /**
     * <b>The Mask Cracks</b> (50% health) and <b>Only a Hand</b> (25%): the mod's phase changes, held for a few seconds. He is hit, the
     * mask cracks (the mod's damaged look; at 25% its low model), he says two short things and spreads his wings; the fight goes on.
     * <pre>
     *  stagger  the blow: he recoils
     *  crack    close on the mask as it breaks, gold falling off it
     *  say      two lines
     *  wings    wings spread; a ring of gold goes out through the hall
     * </pre>
     */
    public static final class Phase {
        public final int stagger = 0, crack = 30, a = 66, aEnd = 108, aUntil = 136, b = 142, bEnd = 188, bUntil = 222, wings = 196, shock = 226, release = 276, end = 288;
    }
}
