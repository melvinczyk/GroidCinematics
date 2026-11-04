package com.groid.cinematics.memory.delve;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * The Delve's difficulty dial (docs/delve/ROGUELIKE.md §4): a level 0-6 carried on the orb, cumulative, each level a named mechanic.
 * Set by sneak-using an orb, up to the highest level the player has earned ({@link Remembrance}).
 */
public final class Pact {
    public static final int MAX = 6;
    public static final String[] NAMES = {"", "Hunter's Pact", "Thin Veil", "Swarm", "Hard Bargains", "Relentless", "The Forgetting"};
    public static final String[] DESC = {"",
            "elites, champions and guardians gain a trait",
            "rests and mending rooms heal half",
            "fights hold a quarter more foes",
            "prices and rerolls cost a third more",
            "every fight room is bent by a mutator",
            "no opening gift; Remembrance perks halved"};
    private static final String TAG = "groid_pact";

    private Pact() {}

    public static int of(ItemStack orb) {
        CompoundTag t = orb.getTag();
        return t == null ? 0 : Math.max(0, Math.min(MAX, t.getInt(TAG)));
    }

    public static void set(ItemStack orb, int level) {
        if (level <= 0) {
            if (orb.getTag() != null) orb.getTag().remove(TAG);
        } else orb.getOrCreateTag().putInt(TAG, Math.min(MAX, level));
    }

    /** True when {@code level} carries pact {@code n} (they are cumulative). */
    public static boolean has(int level, int n) {
        return level >= n;
    }

    public static int extraTraits(int level) {
        return has(level, 1) ? 1 : 0;
    }

    public static float healMult(int level) {
        return has(level, 2) ? 0.5f : 1f;
    }

    public static double budgetMult(int level) {
        return has(level, 3) ? 1.25 : 1.0;
    }

    public static int price(int level, int base) {
        return has(level, 4) ? (int) Math.ceil(base * 1.35) : base;
    }

    public static double spoilsMult(int level) {
        return Math.min(2.0, 1 + 0.2 * level);
    }

    public static double echoMult(int level) {
        return 1 + 0.25 * level;
    }
}
