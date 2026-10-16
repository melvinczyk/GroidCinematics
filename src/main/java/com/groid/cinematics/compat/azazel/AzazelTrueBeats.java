package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The True Azazel's scenes in ticks, laid out from his recorded lines (the {@code t_*} lines of {@code voice/azazel.json}, tools/gen_voice.py:
 * the Chariot's own voice, cloned again): the same numbers on the server (which holds him) and on every client (which films him). He is the
 * body of the god whose mind was the Divine Chariot, asleep headless on his throne in the Maze, and the mod's ten lines are his, kept in order.
 */
public final class AzazelTrueBeats {
    public static final String WAKE = "azazel_true_wake";
    public static final String REFUSE = "azazel_true_refuse";
    public static final String BOW = "azazel_true_bow";
    public static final String[] PHASE = {"azazel_true_phase1", "azazel_true_phase2"};
    public static final String DEATH = "azazel_true_death";

    private AzazelTrueBeats() {}

    static int len(String line) {
        return AzazelBeats.len(line);
    }

    /** The lines of the Sleeper Wakes, in order, each with the beat that follows it (ticks of quiet after it is said). */
    public static final String[] WAKE_LINES = {"t_l1", "t_l2", "t_farce", "t_l3", "t_l4", "t_l5", "t_hands", "t_root", "t_l6", "t_l7", "t_l8", "t_gems", "t_l9", "t_l10"};
    private static final int[] GAP = {10, 16, 24, 8, 12, 22, 30, 26, 8, 4, 22, 30, 12, 0};

    /**
     * <b>The Sleeper Wakes</b> (his mask used on him: he is a body with no head, sitting on his throne):
     * <pre>
     *  dark     black; the believers' hands scraping the stone; a heartbeat; a long way down, the maze
     *  throne   the headless body on its throne, enormous, still; the camera creeping in along the floor
     *  light    (what the Chariot's death left) an ember comes down through the ceiling and sinks into the chest: it breathes
     *  mask     the trophy leaves your hand, a thread of gold; it flies up and takes its place: the head is back
     *  whole    "Mind... and body. Whole again."  he rises off the throne to his full, absurd height
     *  lines    the ten the mod gives him, with what he is between them
     *  title    AZAZEL
     * </pre>
     */
    public static final class Wake {
        public final int dark = 0, throne = 70, light = 200, mask = 330, flash = mask + 40, whole = flash + 40, rise = whole + len("t_whole") + 6;
        public final int[] at = new int[WAKE_LINES.length];
        public final int title, release, end;

        public Wake() {
            int t = rise + 70;
            for (int i = 0; i < at.length; i++) {
                at[i] = t;
                t += len(WAKE_LINES[i]) + GAP[i] + 14;
            }
            title = t + 20;
            release = title + 90;
            end = release + 12;
        }
    }

    /**
     * <b>The Refusal</b>: he laughs, drives the spear down, and the maze answers. Then the fight, as the mod makes it.
     * <pre>
     *  look    his stillness; the offer withdrawn
     *  r1, r2  "Pride. I taught you that, too."  "Then die holding it."
     *  slam    the spear into the floor: the ring of light, the pillars
     *  title   AZAZEL, the First Hand
     * </pre>
     */
    public static final class Refuse {
        public final int look = 0, r1 = 40, r2 = r1 + len("t_refuse1") + 18, raise = r2 + 6, slam = r2 + len("t_refuse2") + 24, title = slam + 30, release = title + 70, end = release + 12;
    }

    /**
     * <b>The Bow</b>: on your knees under his hand; the believers' chant swells; crimson honey; then the world goes white and you are
     * sent up (the mod's own ending of it: the wreath, the barrel, the quota).
     */
    public static final class Bow {
        public final int look = 0, b1 = 50, b2 = b1 + len("t_bow1") + 30, b3 = b2 + len("t_bow2") + 26, fade = b3 + len("t_bow3") + 30, title = fade + 14, release = title + 60, end = release + 8;
    }

    /** <b>The first crack</b> (70% health: the mask splits) and <b>the spear unbound</b> (30%: he kneels, then rises with the spear alight). */
    public static final class Phase {
        public final int stagger = 0, a = 40, b, rise, blow, release, end;
        public final int phase;

        public Phase(int phase) {
            this.phase = phase;
            b = a + len("t_p" + phase + "a") + 20;
            rise = b + len("t_p" + phase + "b") + 12;
            blow = rise + 30;
            release = blow + 50;
            end = release + 12;
        }
    }

    /**
     * <b>The Hand Opens</b> (his death): the knees go, the spear falls, the last words; the maze answers the loss of him: the believers all
     * fall at once; the gems he held roll from his open hand; the roots under the floor light.
     */
    public static final class Death {
        public final int struck = 0, d1 = 70, d2 = d1 + len("t_d1") + 30, d3 = d2 + len("t_d2") + 36, d4 = d3 + len("t_d3") + 40, fall = d4 + len("t_d4") + 20,
                absorb = fall + 60, title = fall + 130, release = title + 84, end = release + 12;
    }
}
