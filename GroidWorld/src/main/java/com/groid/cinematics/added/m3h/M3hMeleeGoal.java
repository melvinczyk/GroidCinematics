package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastEngageGoal;
import net.minecraft.world.entity.PathfinderMob;

/**
 * GROID: the M3H beasts' fight goal: the shared {@link BeastEngageGoal} (stops at the jaws, never idles with a target, recovers by its style) at
 * {@link #CHASE} times the originals' speed. Its swing fires the attack the timer armed ({@code *AttacksProcedure} on the attack event), which lands
 * where the target stood when the move began: a telegraph to step out of.
 */
public class M3hMeleeGoal extends BeastEngageGoal {
    static final double CHASE = 1.3;

    /** {@code followUnseen} kept for the originals' calls; the goal always follows. */
    public M3hMeleeGoal(PathfinderMob mob, double speed, boolean followUnseen) {
        super(mob, speed * CHASE, true);
    }
}
