package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The Divine Chariot's scenes in ticks, laid out from his recorded lines ({@code voice/azazel.json}, tools/gen_voice.py: White Mask
 * Varre's voice, cloned): the same numbers on the server (which holds him) and every client (which films him). A retaken line moves
 * every beat after it. The Chariot is Azazel himself, his mind; his body sleeps in the Overworld Maze.
 */
public final class AzazelBeats {
    public static final String BANK = "azazel";
    public static final String DESCENT = "azazel_descent";
    public static final String FALL = "azazel_fall";
    /** The two phases the mod marks (50% and 25% health): {@code PHASE[0]} the first, {@code PHASE[1]} the second. */
    public static final String[] PHASE = {"azazel_phase1", "azazel_phase2"};

    private AzazelBeats() {}

    /** A line's length in ticks (a guess from its words until it is recorded). */
    public static int len(String line) {
        return VoiceBank.ticks(BANK, line, 60);
    }

    /**
     * <b>The Descent</b>, every time the Chariot comes (the rite at the Blackstone Socle, an egg, a command, the Entity Respawner):
     * <pre>
     *  dark      black; the congregation standing down the aisle, a low drone, the camera along the floor between them
     *  rite      the rite's ring lights node by node, a bell for each; the believers' chant
     *  column    the roof opens in a column of light; in it, something wrapped in wings coming down
     *  descend   the cocoon lowers over the ring
     *  unfurl    six wings burst open; the hall is hit by the light
     *  kneel     "Kneel."  (over your shoulder: him, enormous; the congregation goes to its knees, row by row)
     *  notKneel  "They kneel. You stand."  (from his side, then the room bending round the mask)
     *  guardian  "Paimon. My guardian..."  (the ash of him comes down the light, glittering: you scattered him)
     *  builders  "The Titans of this world... and you have killed them all."  (the Titans' gems, chained to his wheel)
     *  knight    "The knight knelt. I gave him the Nether."  "And you cut his strings."  (Helvar on gold strings; they snap; a laugh)
     *  work      "And now you come for me... wearing my work."  (the gems in your gear torn out of you to him)
     *  showcase  your gems circling him, slowly, the camera going round with them
     *  rage      "Kneel. Or give it back."  (the wings come down; the hall is struck)
     *  title     AZAZEL, the Divine Chariot
     * </pre>
     */
    public static final class Descent {
        public final int dark = 0, rite = 110, column = 190, descend = 300, unfurl = 384, kneel = 446;
        public final int notKneel = kneel + Math.max(62, len("kneel") + 40);
        public final int guardian = notKneel + len("not_kneel") + 40;
        public final int builders = guardian + len("guardian") + 30;
        public final int knight = builders + len("builders") + 34;
        public final int knight2 = knight + len("knight") + 14;
        public final int work = knight2 + len("knight2") + 40;
        public final int showcase = work + len("work") + 14;
        public final int rage = showcase + 90;
        public final int blow = rage + len("give") + 12;
        public final int title = blow + 40, release = title + 84, end = release + 12;
    }

    /**
     * <b>The Mind Broken</b>, his death. The mod's own end (the gold, the barrel, his removal) is let run once it is done.
     * <pre>
     *  struck    the blow; his wings fail one pair at a time; he sinks
     *  no        "No... not to you."  (the face inside the wheel, the mask long gone)
     *  root      "I saw what the Grown keep."  "The gardeners of this world... and their twin serpent gods. Day, and Night."
     *            (the roots of the world light under the floor; two serpents of light, gold and deep blue, coil through them)
     *  tend      "All the power at the root of the world... and they only tend it."
     *  took      "So I took it."  "The sun. The moon. The blood of Titans. I pressed them into stone."  (the gems set, one by one)
     *  dust      "Every blade you break gives my power back as dust."  (gear cracks into its materials)
     *  shatter   "That is mine!" and his mind breaks: everything it held pours into you
     *  absorb    (the moment it is yours: the ledger is written)
     *  unleash   the broken face again, laughing: "You fool... You have no idea what you have unleashed upon this world."
     *  ladder    black; the rarities stand up, Common to Ancient; then three more past them
     *  tiers     "All I knew is loose now. Power past the Ancient..."
     *  gems      the new gems, in a ring: "New stones. New hungers. The beasts of your world will drink of it... and grow."
     *  mem       the black: eyes of the beasts you slew open in it and go pale: "And my mind is yours now... Go in... and kill them again."
     *  myth      the Mythic ones' eyes open, one after another, huge: "And the Mythic ones... they felt my mind die..."
     *  ember     the hall again; what is left of him, an ember, sinks through the floor: "Keep it, then. My body will come for it."
     *  title     THE MIND BROKEN
     * </pre>
     */
    public static final class Fall {
        public final int struck = 0, no = 128;
        public final int root = no + len("no") + 30;
        public final int root2 = root + len("root") + 12;
        public final int tend = root2 + len("root2") + 18;
        public final int took = tend + len("tend") + 30;
        public final int took2 = took + len("took") + 10;
        public final int dust = took2 + len("took2") + 30;
        public final int shatter = dust + Math.max(len("dust") + 40, 116);
        public final int absorb = shatter + Math.max(len("mine") + 14, 40);
        public final int unleash = absorb + 40;
        public final int ladder = unleash + len("unleash") + 24, beyond = ladder + 120, tiers = beyond + 100;
        public final int gems = Math.max(beyond + 150, tiers + len("u_tiers") + 14), ugems = gems + 34;
        public final int mem = Math.max(gems + 190, ugems + len("u_gems") + 20), myth = mem + 16 + len("u_mem") + 20;
        public final int ember = myth + len("u_myth") + 60, whisper = ember + 30;
        public final int title = whisper + len("keep") + 34, release = title + 84, end = release + 12;
    }

    /**
     * <b>The Mask Cracks</b> (50% health) and <b>The Mask Falls</b> (25%): the mod's phase changes, held for a few seconds.
     * <pre>
     *  stagger  the blow: he recoils
     *  crack    close on the mask: it cracks (phase 1) or is torn off him, the face inside the wheel bared (phase 2)
     *  a, b     two lines
     *  rage     the wings come down; a ring of light goes out through the hall
     * </pre>
     */
    public static final class Phase {
        public final int stagger = 0, crack = 30, a = 74;
        public final int b, rage, blow, release, end;

        public Phase() {
            this(1);
        }

        public Phase(int phase) {
            b = a + len("phase" + phase + "_a") + 26;
            rage = b + len("phase" + phase + "_b") + 6;
            blow = rage + 12;
            release = blow + 50;
            end = release + 12;
        }
    }
}
