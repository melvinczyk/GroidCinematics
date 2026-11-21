package com.groid.cinematics.compat.eeeab.nameless;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;

/**
 * The Nameless Guardian's scenes in ticks, the same numbers on the server (which holds it) and every client (which films it). A
 * Builder guardian gone wrong: it never speaks, only its own machine sounds.
 */
public final class NamelessBeats {
    public static final String WAKE = "nameless_wake", MADNESS = "nameless_madness", DEATH = "nameless_death";

    private NamelessBeats() {}

    public static int activateTicks() {
        return EntityNamelessGuardian.ACTIVATE_ANIMATION.getDuration();
    }

    public static int roarTicks() {
        return EntityNamelessGuardian.ROAR_ANIMATION.getDuration();
    }

    /**
     * The waking: its chamber, dust coming down through the lamp light; the shape standing dead in the middle of it. Something in
     * it creaks; its core stutters, once, twice; its rune ring lights in the floor under it and the light climbs into it; its eyes
     * open. It wakes in its own activation, the axe comes up, and the title.
     */
    public static final class Wake {
        public final int stir = 46, flicker = 70, runes = 104, climb = 130, eyes = 160, release = 182;
        public final int stand, title, end;

        public Wake() {
            stand = release + activateTicks();
            title = release + 42;
            end = stand + 58;
        }
    }

    /**
     * Its first madness: the core in its chest overloads, light breaking out through its plating, its frame shaking; then its own
     * roar, the light bursting out of it (it throws everything back), and the title.
     */
    public static final class Madness {
        public final int crack = 18, surge = 44, roar = 64;
        public final int blast, title, end;

        public Madness() {
            blast = roar + 32;
            title = blast + 8;
            end = roar + roarTicks() + 22;
        }
    }

    /**
     * Its death, over its own death (the core building in its chest; the blast at 50): the light goes out of it, then the blast; the
     * smoke clears on what is left of it, its axe and its core in the ash, its rune ring going dark.
     */
    public static final class Death {
        public final int build = 22, blast = 50, settle = 78, title = 92, dark = 130, end = 190;
    }
}
