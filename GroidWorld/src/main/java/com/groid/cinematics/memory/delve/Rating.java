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

    /** Level of a depth-0 foe, and levels gained per depth step (0-17): floor 1 foes are level 1-7, floor 3's 15-21, which the run's gear (tiers 1-4) can answer. */
    static final double LEVEL_BASE = 1, LEVEL_STEP = 1.2, LEVEL_PER_RATING = 0.05;

    /**
     * The Auto Leveling level the delve gives its foes: set by depth, not by where the orb was found (the old find-distance formula put floor 1 at level 71, about
     * 7x health: unwinnable). A far orb adds {@link #LEVEL_PER_RATING} a rating point, a Pact {@link #LEVEL_PER_PACT}; {@code scale} (delveLevelScale) multiplies the lot. 0: leave levels alone.
     */
    public static int level(OrbTier tier, int blocks, int depth, int pact) {
        return level(of(tier, blocks), CineConfig.DELVE_LEVEL_SCALE.get(), depth, pact);
    }

    static int level(int rating, double scale, int depth, int pact) {
        if (scale <= 0) return 0;
        return (int) Math.max(1, Math.round((LEVEL_BASE + LEVEL_STEP * depth) * scale * (1 + LEVEL_PER_RATING * rating) * (1 + LEVEL_PER_PACT * pact)));
    }
}
