package com.groid.cinematics.eeeab.immortal;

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

    /**
     * The Ward Wakes: the Builders' hall, empty and dark. Their rune circle draws itself on the floor, rune by rune. One
     * drum, and the skeleton ranks stand up out of the floor together, facing the door. The inscription writes itself in
     * the air: THE LAND SHALL NOT BE TAKEN. The circle spins up; the core in its chest lights; it wakes in its own
     * animation (the roar at the end), the title under it.
     */
    public static final class Wake {
        public final int circle = 20, ranks = 74, script = 132, core = 204, release = 252, roar, title, end;

        public Wake() {
            roar = release + 62;
            title = release + spawnTicks() + 6;
            end = title + 84;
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
