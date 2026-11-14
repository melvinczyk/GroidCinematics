/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class BossHealthRules {
    public static final int MAX_HEALTH = 100000000;

    private BossHealthRules() {
    }

    public static int defaultHealth(int variant) {
        return variant == 1 || variant == 3 ? 900 : 1800;
    }

    public static float preserveHealth(float health, float oldMaximum, float newMaximum) {
        if (!(health > 0.0f)) {
            return 0.0f;
        }
        double ratio = Float.isFinite(oldMaximum) && oldMaximum > 0.0f ? (double)health / (double)oldMaximum : 1.0;
        return (float)(Math.max(0.0, Math.min(1.0, ratio)) * (double)newMaximum);
    }
}

