package com.groid.cinematics.compat.bfb;

import net.minecraft.world.entity.Entity;
import net.unusual.block_factorys_bosses.client.animation.soul_knight_wither_skeletonAnimation;
import net.unusual.block_factorys_bosses.entity.monster.SoulKnightWitherSkeletonEntity;

/**
 * Block Factory's Soul Knight Wither Skeleton, posed for a scene: a client-only copy that is not ticked, so its attack and idle clips are started
 * here and read at an exact moment. Touch only behind a try/catch for {@link Throwable}: without Block Factory's Bosses the classes are not there.
 */
public final class SoulKnight {
    public static final String ID = "block_factorys_bosses:soul_knight_wither_skeleton";

    private SoulKnight() {}

    /** How long its sword swing is, in ticks. */
    public static float attackTicks() {
        return soul_knight_wither_skeletonAnimation.ATTACK.lengthInSeconds() * 20F;
    }

    /**
     * Poses {@code e} for the draw that follows: swinging its sword {@code phase} ticks into the swing, or standing in its idle clip
     * ({@code attack} false); walking if neither is started, which is the limbs' own affair. {@code partial} is the frame's partial tick.
     * Returns false if {@code e} is not a Soul Knight.
     */
    public static boolean pose(Entity e, boolean attack, boolean walking, float phase, float partial) {
        if (!(e instanceof SoulKnightWitherSkeletonEntity k)) return false;
        // the model reads (tickCount + partial) as the clip's clock, from a start of 0
        k.tickCount = (int) Math.floor(phase - partial);
        k.attackAnimationState.stop();
        k.idleAnimationState.stop();
        if (walking) return true;
        (attack ? k.attackAnimationState : k.idleAnimationState).start(0);
        return true;
    }
}
