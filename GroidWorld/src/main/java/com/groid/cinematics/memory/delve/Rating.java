package com.groid.cinematics.memory.delve;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.memory.OrbTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * An orb's rating (docs/delve/RATING.md): how far out it was found, measured against the configured "far" distance for its tier (orbFarOverworld and the like). Each
 * {@code orbRatingStep} (a share of that distance) beyond it adds one point, to {@code orbRatingMax}. The rating raises the delve's Fragments and rewards; the mob level the delve
 * stamps follows the distance itself, the way Auto Leveling's own levels follow the distance from spawn. An orb with no distance is a rating 0.
 */
public final class Rating {
    private static final String TAG = "groid_found";
    public static final double FRAGMENTS = 0.12, REWARDS = 0.08, LEVEL_PER_DEPTH = 0.04, LEVEL_PER_PACT = 0.04;

    private Rating() {}

    /** Blocks from the origin where the orb was found; 0 if unknown. */
    public static int found(ItemStack orb) {
        CompoundTag t = orb.getTag();
        return t == null ? 0 : Math.max(0, t.getInt(TAG));
    }

    public static void put(ItemStack orb, int blocks) {
        if (blocks > 0) orb.getOrCreateTag().putInt(TAG, blocks);
        else if (orb.getTag() != null) orb.getTag().remove(TAG);
    }

    public static int far(OrbTier t) {
        return switch (t) {
            case ARTIFACT -> CineConfig.ORB_FAR_OVERWORLD.get();
            case HEIRLOOM -> CineConfig.ORB_FAR_NETHER.get();
            case ESOTERIC -> CineConfig.ORB_FAR_END.get();
        };
    }

    /** The rating of an orb of {@code tier} found {@code blocks} out. */
    public static int of(OrbTier tier, int blocks) {
        return of(far(tier), CineConfig.ORB_RATING_STEP.get(), CineConfig.ORB_RATING_MAX.get(), blocks);
    }

    static int of(int far, double step, int max, int blocks) {
        double over = blocks / (double) far - 1;
        if (over <= 0) return 0;
        return Math.min(max, (int) Math.floor(over / step));
    }

    /** The distance that counts: capped where the top rating ends, so a very far orb is not a spike. An orb with none is taken as found at the minimum. */
    static double counted(double far, double step, int max, int blocks) {
        if (blocks <= 0) return far;
        return Math.min(blocks, far * (1 + step * max));
    }

    /** The Auto Leveling level the delve gives its foes: the level that distance would carry, a share of it (delveLevelShare), up with depth (0-17) and Pact. 0: leave levels alone. */
    public static int level(OrbTier tier, int blocks, int depth, int pact) {
        return level(counted(far(tier), CineConfig.ORB_RATING_STEP.get(), CineConfig.ORB_RATING_MAX.get(), blocks), CineConfig.DELVE_LEVEL_PER_BLOCK.get(), CineConfig.DELVE_LEVEL_SHARE.get(), depth, pact);
    }

    static int level(double counted, double perBlock, double share, int depth, int pact) {
        if (share <= 0) return 0;
        return (int) Math.max(1, Math.round(counted * perBlock * share * (1 + LEVEL_PER_DEPTH * depth) * (1 + LEVEL_PER_PACT * pact)));
    }
}
