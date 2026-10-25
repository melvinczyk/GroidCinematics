package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;

/**
 * The Realm Warden's scene in ticks, the same numbers on the server (which holds it) and every client (which films it). A Builder
 * guardian gone wrong: it never speaks, only its machine sounds and its console.
 */
public final class RealmBeats {
    public static final String WAKE = "realm_wake";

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
}
