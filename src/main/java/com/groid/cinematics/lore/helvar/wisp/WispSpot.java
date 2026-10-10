package com.groid.cinematics.lore.helvar.wisp;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Where the Wisp hovers, as each player wants it (client config {@code groidcinematics-client.toml}, changed in game with {@code /wispspot}). It only
 * moves the Wisp as that player sees it; the server's own position (what other players see) keeps the defaults.
 */
public final class WispSpot {
    private WispSpot() {}

    public static final double SIDE = 1.8, AHEAD = 2.6, HEIGHT = -0.3;
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue SIDE_V, AHEAD_V, HEIGHT_V;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        SIDE_V = b.comment("How far to the side of you the Wisp hovers, in blocks. Positive: your left, negative: your right. In game: /wispspot left|right|side <n>.").defineInRange("wispSide", SIDE, -6.0, 6.0);
        AHEAD_V = b.comment("How far ahead of you the Wisp hovers, in blocks (negative: behind you). In game: /wispspot ahead <n>.").defineInRange("wispAhead", AHEAD, -4.0, 8.0);
        HEIGHT_V = b.comment("How high the Wisp hovers relative to your eyes, in blocks (negative: below). In game: /wispspot height <n>.").defineInRange("wispHeight", HEIGHT, -3.0, 3.0);
        SPEC = b.build();
    }

    public static double side() {
        return get(SIDE_V, SIDE);
    }

    public static double ahead() {
        return get(AHEAD_V, AHEAD);
    }

    public static double height() {
        return get(HEIGHT_V, HEIGHT);
    }

    private static double get(ForgeConfigSpec.DoubleValue v, double fallback) {
        try {
            return v.get();
        } catch (IllegalStateException e) {                                              // config not loaded yet
            return fallback;
        }
    }
}
