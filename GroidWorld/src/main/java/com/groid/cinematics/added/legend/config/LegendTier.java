package com.groid.cinematics.added.legend.config;

import com.groid.cinematics.added.legend.entity.boss.*;
import net.minecraft.world.entity.LivingEntity;

/**
 * GROID (by hand, never overwritten by tools/port_legendary.py): the legends' heavy-hit cap, kept from the original's LegendTier (LegendHitRules: no single
 * blow from a legend deals more than its attack times this). Its damage tiers are not: they fed the config's scaling, and a memory boss's numbers are the
 * Memory Duel's.
 */
public final class LegendTier {
    private LegendTier() {}

    public static double heavyCap(LivingEntity boss) {
        if (boss instanceof NotchEntity) return 1.75D;
        if (boss instanceof HerobrineEntity) return 1.8D;
        if (boss instanceof BlackBoneEntity || boss instanceof NaeusEntity || boss instanceof NullEntity) return 1.85D;
        if (boss instanceof Entity303Entity) return 1.9D;
        return Double.MAX_VALUE;
    }
}
