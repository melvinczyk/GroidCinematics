package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;

/**
 * The Realm Warden's scene in ticks, the same numbers on the server (which holds it) and every client (which films it). A Builder
 * guardian gone wrong: it never speaks, only its machine sounds and its console.
 */
public final class RealmBeats {
    public static final String WAKE = "realm_wake", OVERLOAD = "realm_overload", DEATH = "realm_death";

    private RealmBeats() {}

    public static int activateTicks() {
        return EntityRealmWarden.ACTIVATE_ANIMATION.getDuration();
    }

    /**
     * The Forgotten Construct: a machine left knelt in its hall. Its console wakes and reads out what it was left with (a guard with
     * nothing to tell it what it guards). The conduits in the floor light and crawl into it, power erupts out of the ground round
     * it, arcs leap to its plating, the booster on its back coughs and catches; the power peaks and it boots. It rises in its own
     * activation (its voice, the left fist, the right, both), and the title.
     */
    public static final class Wake {
        public final int console = 40, lines = 62, arcs = 118, booster = 158, peak = 208, release = 232;
        public final int voice, fistL, fistR, fists, title, end;

        public Wake() {
            voice = release + 20;
            fistL = release + 45;
            fistR = release + 54;
            fists = release + 70;
            title = fists + 8;
            end = release + activateTicks() + 62;
        }
    }

    /**
     * Overload (its second phase): the blow that breaks it. It reels, shorting out, electricity all over it; it folds to its knees
     * and goes dark, still crackling. Then the floor cracks red under it, red power wells up out of the ground in geysers and a
     * column through it; its eyes come on red, and it slowly gets up again in its own activation, red where it was blue, and
     * overloads: the fists come down and the red power bursts out of it. Title.
     */
    public static final class Overload {
        public final int kneel = 10, down = 30, dark = 62, cracks = 80, geysers = 104, column = 128, eyes = 150, rise = 166;
        public final int voice, fistL, fistR, fists, burst, title, end;

        public Overload() {
            voice = rise + 20;
            fistL = rise + 45;
            fistR = rise + 54;
            fists = rise + 70;
            burst = fists + 4;
            title = fists + 14;
            end = rise + activateTicks() + 64;
        }
    }

    /**
     * Its death: the killing blow; it shorts out red, staggering in its own death; the core builds and blows; its body bursts apart
     * into every part it was built from, thrown and scattered over the floor, arcing to each other; one by one they go dark, the
     * eyes last. The machine is dead.
     */
    public static final class Death {
        public final int core = 34, split = 56, settle = 96, fade = 110, eyes = 170, end = 220;
    }
}
