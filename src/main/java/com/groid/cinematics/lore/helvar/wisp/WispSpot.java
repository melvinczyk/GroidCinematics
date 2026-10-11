package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Where a player's Wisp hovers, as that player wants it ({@code /wispspot}). Kept on the player (so it is theirs on every machine and survives a
 * restart) and carried by their Wisp, so everyone sees each Wisp where its own player put it, and nobody else's setting moves it.
 */
public final class WispSpot {
    private WispSpot() {}

    public static final double SIDE = 1.8, AHEAD = 2.6, HEIGHT = -0.3;
    private static final String KEY = "GroidWispSpot";

    /** {side, ahead, height} for this player: theirs if they set one, else the defaults. */
    public static double[] of(Player p) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(KEY)) return new double[]{SIDE, AHEAD, HEIGHT};
        CompoundTag t = d.getCompound(KEY);
        return new double[]{t.getDouble("S"), t.getDouble("A"), t.getDouble("H")};
    }

    public static void set(Player p, double side, double ahead, double height) {
        CompoundTag t = new CompoundTag();
        t.putDouble("S", Math.max(-6, Math.min(6, side)));
        t.putDouble("A", Math.max(-4, Math.min(8, ahead)));
        t.putDouble("H", Math.max(-3, Math.min(3, height)));
        p.getPersistentData().put(KEY, t);
    }

    public static void reset(Player p) {
        p.getPersistentData().remove(KEY);
    }
}
