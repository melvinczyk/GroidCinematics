package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;

/**
 * The Realm Warden's scene in ticks, the same numbers on the server (which holds it) and every client (which films it). A Builder
 * guardian gone wrong: it never speaks, only its own machine voice.
 */
public final class RealmBeats {
    public static final String WAKE = "realm_wake";

    private RealmBeats() {}

    public static int activateTicks() {
        return EntityRealmWarden.ACTIVATE_ANIMATION.getDuration();
    }

    /**
     * The Warden Wakes: a dead machine in the dark, dust on it. A spark runs over its frame, then another; the Builders' conduits
     * light in the floor and crawl into it, arcs leaping from the ground to its plating; the booster on its back coughs smoke and
     * catches; the eyes light. Then it rises in its own activation (the mod's: the voice, the left fist, the right, both), and the title.
     */
    public static final class Wake {
        public final int spark = 36, lines = 76, arcs = 112, booster = 150, eyes = 196, release = 228;
        public final int voice, fistL, fistR, fists, title, end;

        public Wake() {
            voice = release + 20;
            fistL = release + 45;
            fistR = release + 54;
            fists = release + 70;
            title = fists + 8;
            end = release + activateTicks() + 56;
        }
    }
}
