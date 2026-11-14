/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class ShowcaseRules {
    public static final int PRELUDE = 140;
    public static final int QUOTE_HOLD = 100;
    public static final int DEPLOY = 70;
    public static final int ARES_NORMAL = 240;
    public static final int ARES_WARNING = 60;
    public static final int ARES_SWEEP = 200;
    public static final int PLASMA_SPLIT = 40;
    public static final int TESLA_ARM = 24;
    public static final int NUKE_FUSE = 72;
    public static final int DRAGON_CHARGE = 60;
    public static final int TRANSFORM = 40;

    private ShowcaseRules() {
    }

    public static int aresCycle(boolean berserk) {
        return berserk ? 500 : 240;
    }

    public static int aresStage(int tick, boolean berserk) {
        int t = Math.floorMod(tick, ShowcaseRules.aresCycle(berserk));
        return t < 240 ? 0 : (t < 300 ? 1 : 2);
    }

    public static double cannonX(int index) {
        return (double)(index == 0 ? -86 : (index == 1 ? 86 : (index == 2 ? -58 : 58))) / 16.0;
    }

    public static double cannonY(int index) {
        return (double)(index < 2 ? 56 : 18) / 16.0;
    }

    public static double cannonZ() {
        return -2.25;
    }

    public static double recoil(int tick, int phase, boolean berserk, int index) {
        int interval = phase == 3 ? 100 : (berserk ? 64 : 80);
        int t = Math.floorMod(tick - index * 16, interval);
        return t >= 28 && t < 34 ? 0.28 * (1.0 - (double)(t - 28) / 6.0) : 0.0;
    }

    public static int cannonInterval(int phase, boolean berserk) {
        return phase == 3 ? 100 : (berserk ? 64 : 80);
    }

    public static float preludeReveal(float age, int glyphs) {
        return Math.max(0.0f, (age - 3.0f) * Math.max(0.41666666f, (float)(glyphs + 4) / 85.0f));
    }

    public static float preludeAlpha(float age) {
        return Math.max(0.0f, Math.min(1.0f, Math.min(age / 18.0f, (140.0f - age) / 28.0f)));
    }

    public static boolean musicAllowed(int prelude, int phase) {
        return prelude == 0 && phase < 8;
    }
}

