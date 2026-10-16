package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.github.alexthe666.citadel.animation.Animation;

/**
 * The Luxtructosaurus' scenes in ticks, the same numbers on the server (which holds it) and every client (which films it).
 * A Titan: it never speaks, it is only revealed. Its own animations (Alex's Caves', Citadel) are what it does.
 */
public final class LuxBeats {
    public static final String WAKE = "lux_wake", RAGE = "lux_rage", DEATH = "lux_fall";

    public enum Kind { WAKE, RAGE, DEATH }

    private LuxBeats() {}

    public static int ticks(Animation a) {
        return a.getDuration();
    }

    public static int summonTicks() {
        return ticks(LuxtructosaurusEntity.ANIMATION_SUMMON);
    }

    public static int roarTicks() {
        return ticks(LuxtructosaurusEntity.ANIMATION_ROAR);
    }

    public static int deathTicks() {
        return ticks(LuxtructosaurusEntity.ANIMATION_EPIC_DEATH);
    }

    /**
     * The Bone King Wakes: the Ominous Catalyst falls into the volcano's throat; the ground cracks; the sky goes red and
     * the volcano erupts; it climbs out in its own summon animation, and roars.
     */
    public static final class Wake {
        public final int fall = 36, hit = 70, cracks = 84, erupt = 128, release = 176;
        public final int roar, title, end;

        public Wake() {
            roar = release + summonTicks();
            title = roar + 30;
            end = roar + roarTicks() + 90;
        }
    }

    /** The Mountain Speaks (the enrage): it is held rearing, then the roar that sets the volcano in it alight. */
    public static final class Rage {
        public final int build = 0, release = 52;
        public final int title, end;

        public Rage() {
            title = release + roarTicks() / 2 + 14;
            end = release + roarTicks() + 70;
        }
    }

    /** The Bone King Falls: it dissolves into ash in its own animation, the red lifts. */
    public static final class Death {
        public final int fall = 0, soul, title, end;

        public Death() {
            soul = deathTicks() - 30;
            title = deathTicks() - 6;
            end = deathTicks() + 90;
        }
    }
}
