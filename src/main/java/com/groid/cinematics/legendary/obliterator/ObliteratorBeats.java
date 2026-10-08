package com.groid.cinematics.legendary.obliterator;

/**
 * The Obliterator's scenes in ticks: the same numbers on the server (which holds the Teleport Machine and the boss) and on every
 * client (which films it). It has no voice: its only words are its own ("Your Doom Approaches."), so nothing here depends on audio.
 * <p>
 * Lore: the tyrant of the End's sea of nothing, jailed there by the Dragon and waiting for the Dragon to die; the Space Station's
 * machine opens a door to it. Azazel's influence never reached it. It is an <i>eye</i> first (its spawn animation: a lone eye drifts
 * out of the dark, and a body assembles round it out of whatever the dark can spare) and when its body is broken the eye is what is
 * left (its death animation leaves the eye floating over the wreck). Its hounds, the Annihilation Pursuers, are its watch.
 */
public final class ObliteratorBeats {
    /** The ritual at the machine and the boss's arrival (and the same scene for a boss that joined the world some other way); its second and third forms; its end. */
    public static final String WAKE = "obliterator_wake", WAKE_SHORT = "obliterator_wake_short", PHASE2 = "obliterator_phase2",
            PHASE3 = "obliterator_phase3", DEATH = "obliterator_death";
    /** The lengths of its own animations (state 1 spawn 8.0 s, state 2 4.04 s, state 48 6.58 s, state 60 5.08 s). */
    public static final int SPAWN_ANIM = 160, P2_ANIM = 81, P3_ANIM = 132, DEATH_ANIM = 102;
    /** Ticks the machine's own ritual takes from the crystal to the summon (its activeTicks reaches 70). */
    public static final int RITUAL = 70;

    private ObliteratorBeats() {}

    /**
     * The Door. The Eye Crystal is set in the machine; the Station's light dies and the sky goes silent ({@code dark}); far off in
     * the void, a slow light, like an eye opening ({@code eye}); its hounds stand along the rim ({@code hounds}); the machine opens its
     * door ({@code door}) and the boss is summoned ({@code spawn}): first only its eye drifts out ({@code drift}); a body is built
     * round it ({@code build}) and stands ({@code stand}); "Your Doom Approaches." ({@code doom}); its name ({@code title}).
     */
    public static final class Wake {
        public final int dark, eye, hounds, door, spawn, drift, build, stand, doom, title, release, end;

        public Wake(boolean full) {
            if (full) {
                dark = 0;
                eye = 24;
                hounds = 84;
                door = 128;
                spawn = door + 34;
            } else {
                dark = eye = hounds = door = -4000;
                spawn = 0;
            }
            drift = spawn + 6;
            build = spawn + 74;
            stand = spawn + 128;
            doom = spawn + SPAWN_ANIM + 4;
            title = doom + 44;
            release = title + 36;
            end = title + 100;
        }
    }

    /**
     * Its second form (its own tumble, 81 ticks): portals open all round the arena and the hounds come through them
     * ({@code portals}); it re-forms; its name ({@code title}).
     */
    public static final class Phase2 {
        public final int portals = 6, hounds = 30, title = 52, end = P2_ANIM + 40;
    }

    /**
     * Its third form (its own collapse and re-forming, 132 ticks): the arena's light is taken, then the sky ({@code dark}); its
     * silence; the green ring of the power it keeps ({@code ring}); its name ({@code title}).
     */
    public static final class Phase3 {
        public final int dark = 8, ring = 92, title = 84, end = P3_ANIM + 40;
    }

    /**
     * Its end (its death animation, 102 ticks, its wreck held at {@link #HOLD} while ours plays): the body falls; its eye rises out
     * of the wreck ({@code eye}) and looks at you; the green light of the arena drains ({@code drain}); the eye closes ({@code close}, the
     * dark takes the screen from the edges, full at {@code black}, and it is removed in it at {@code release}); the sky returns ({@code title}).
     */
    public static final class Death {
        public static final int HOLD = 100;
        public final int eye = 66, drain = 112, close = 160, black = 192, release = 196, title = 236, end = 300;
    }
}
