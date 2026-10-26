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
     * The Forgotten Construct: a machine left knelt in the dark of a factory nobody has worked in for ages; one dead work-light over
     * it. The hall's floodlights clank on down the aisle, one after another. Its console wakes and reads out what it was left with
     * (a guard with nothing to tell it what it guards). The conduits in the floor light and crawl into it, arcs leap to its plating,
     * the booster on its back coughs and catches. Then inside its head: a scan sweeps you, reads you, finds you nowhere in its
     * records, and locks on: INTRUDER. It rises in its own activation (its voice, the left fist, the right, both), the floodlights
     * blowing out over it, and the title.
     */
    public static final class Wake {
        public final int lamps = 54, console = 128, lines = 150, arcs = 206, booster = 246, scan = 296, lock = 344, intruder = 356, release = 392;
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
