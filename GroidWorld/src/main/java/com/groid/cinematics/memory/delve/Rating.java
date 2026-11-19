package com.groid.cinematics.memory.delve;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.memory.OrbTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * An orb's rating (docs/delve/ROGUELIKE.md): how far out it was found, measured against the configured "far" distance for its tier (orbFarOverworld and the like). Each
 * {@code orbRatingStep} (a share of that distance) beyond it adds one point, to {@code orbRatingMax}. The rating raises the delve's Fragments and rewards and, a little, its foes'
 * health and damage ({@link #boost}). An orb with no distance is a rating 0.
 */
public final class Rating {
    private static final String TAG = "groid_found";
    public static final double FRAGMENTS = 0.12, REWARDS = 0.08, HP_PER_POINT = 0.05, DMG_PER_POINT = 0.03, HP_PER_PACT = 0.03, DMG_PER_PACT = 0.02;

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


    /** The orb's rating and the Pact on top of the delve's own depth ramp: health and damage multipliers for every foe. Auto Leveling has no say in the memory realm. */
    public static Boost boost(OrbTier tier, int blocks, int pact) {
        Boost b = boost(tier == null ? 0 : of(tier, blocks), pact);
        double f = tierFoes(tier);
        return new Boost(b.hp() * f, b.dmg() * f);
    }

    /** What the orb's tier does to foes (docs/delve/PROGRESSION.md 4.4): Artifact x1.0, Heirloom x1.1, Esoteric x1.2, health and damage. It is a risk, not a gate. */
    public static double tierFoes(OrbTier tier) {
        return tier == null ? 1 : tierFoes(tier.ordinal());
    }

    /** As above by rank: 0 Artifact, 1 Heirloom, 2 Esoteric ({@code OrbTier.ordinal()}). */
    static double tierFoes(int rank) {
        return 1 + 0.1 * Math.max(0, Math.min(2, rank));
    }

    static Boost boost(int rating, int pact) {
        return new Boost(1 + HP_PER_POINT * rating + HP_PER_PACT * pact, 1 + DMG_PER_POINT * rating + DMG_PER_PACT * pact);
    }

    /** Health and damage multipliers ({@link #boost}). */
    public record Boost(double hp, double dmg) {
        public static final Boost NONE = new Boost(1, 1);

        /** Both multipliers times {@code power}: a dungeon deeper in the tree starts harder (Descents). */
        public Boost scaled(double power) {
            return power == 1 ? this : new Boost(hp * power, dmg * power);
        }
    }
}
