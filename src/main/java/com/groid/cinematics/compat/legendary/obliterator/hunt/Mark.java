package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * The Obliterator's Mark on a player, 0 to {@link #MAX}: one more for each finished scan. It never fades with time; only the Null Eye
 * lowers it, and the Hunt Alpha's death clears it. Kept in the player's persisted data, so it survives death.
 */
public final class Mark {
    public static final int MAX = 5;
    private static final String KEY = "GroidHuntMark", VEIL = "GroidHuntVeil";

    private Mark() {}

    private static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static int get(Player p) {
        return data(p).getInt(KEY);
    }

    public static void set(Player p, int level) {
        data(p).putInt(KEY, Math.max(0, Math.min(MAX, level)));
    }

    /** Raises (or, negative, lowers) the Mark; returns the new level. */
    public static int add(Player p, int by) {
        set(p, get(p) + by);
        return get(p);
    }

    /** The Wisp's veil lasts until this game time. */
    public static boolean veiled(Player p, long now) {
        return data(p).getLong(VEIL) > now;
    }

    public static void veil(Player p, long until) {
        data(p).putLong(VEIL, until);
    }
}
