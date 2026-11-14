package com.groid.cinematics.added.ember.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** GROID (by hand, never overwritten by the port): the original claimed one boss-music track per area. Boss music is not ported, so nothing is ever claimed. */
public final class BossMusicManager {
    private BossMusicManager() {}

    public static boolean tryClaimMusic(Level level, Entity boss) {
        return false;
    }

    public static void releaseMusic(Level level, Entity boss) {}
}
