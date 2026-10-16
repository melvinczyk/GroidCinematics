package com.groid.cinematics.compat.eeeab.immortal;

import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss;

/**
 * The Immortal's scenes in ticks, the same numbers on the server (which holds it) and every client (which films it). It
 * never speaks: a Builder Ward has only its inscription.
 */
public final class ImmortalBeats {
    public static final String WAKE = "immortal_wake", STAGE = "immortal_stage", DEATH = "immortal_death";

    public enum Kind { WAKE, STAGE, DEATH }

    private ImmortalBeats() {}

    /** Its own animations' lengths (the mod's, in ticks). */
    public static int spawnTicks() {
        return EntityImmortalBoss.SPAWN_ANIMATION.getDuration();
    }

    public static int stageTicks() {
        return EntityImmortalBoss.SWITCH_STAGE_ANIMATION.getDuration();
    }

    public static int dieTicks() {
        return EntityImmortalBoss.DIE_ANIMATION.getDuration();
    }

    public static int ticks(com.eeeab.animate.server.animation.Animation a) {
        return a.getDuration();
    }

    /**
     * The Ward Wakes: a relic that has slept in the dark for ten thousand years, waiting for a threat to the Overworld. The
     * floor cracks and hums (subsonic); the Builders' power circle (the mod's own) fades in and turns; veins of light run
     * across the floor into it; one drum, and the dead ranks climb out of the ground, eyes lit; the inscription writes
     * itself, THE LAND SHALL NOT BE TAKEN; the core lights and the circle's power pours into it (arcs, sparks, columns);
     * it wakes in its own animation, then shows what it is: the ground slam, the uppercut, and the power unleashed, the title.
     */
    public static final class Wake {
        public final int circle = 24, veins = 66, ranks = 108, script = 160, core = 218, release = 284;
        public final int g1, g2, g3, strike1, strike2, burst, title, end;

        public Wake() {
            g1 = release + spawnTicks() + 4;
            strike1 = g1 + Math.round(ticks(EntityImmortalBoss.SMASH_GROUND_ANIMATION1) * 0.5F);
            g2 = g1 + ticks(EntityImmortalBoss.SMASH_GROUND_ANIMATION1) + 6;
            strike2 = g2 + Math.round(ticks(EntityImmortalBoss.SHORYUKEN_ANIMATION) * 0.4F);
            g3 = g2 + ticks(EntityImmortalBoss.SHORYUKEN_ANIMATION) + 6;
            burst = g3 + Math.round(ticks(EntityImmortalBoss.UNLEASH_ENERGY_ANIMATION) * 0.45F);
            title = burst + 16;
            end = g3 + ticks(EntityImmortalBoss.UNLEASH_ENERGY_ANIMATION) + 80;
        }
    }

    /** The Land Held (stage two): it takes its katana, the ranks answer, the circle burns white. */
    public static final class Stage {
        public final int hold = 0, circle = 14, ranks = 40, release = 66, end;

        public Stage() {
            end = release + stageTicks() + 40;
        }
    }

    /** The Land Taken: it falls, the ranks fall with it, the circle goes out, the inscription breaks. */
    public static final class Death {
        public final int fall = 0, ranks = 18, circle = 40, script = 60, end;

        public Death() {
            end = Math.max(dieTicks() + 20, script + 64) + 60;
        }
    }
}
