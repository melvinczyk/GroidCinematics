/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import net.minecraft.util.Mth;

final class Fall {
    private Fall() {
    }

    static float topple(float t, float at, float ticks) {
        float u = (t - at) / ticks;
        if (u <= 0.0f) {
            return 0.0f;
        }
        if (u < 1.0f) {
            return u * u * (0.3f + 0.7f * u);
        }
        float s = t - at - ticks;
        return 1.0f - 0.08f * (float)Math.exp(-s / 3.5f) * Mth.sin((float)(s * 1.05f));
    }

    static float shudder(float t, float at) {
        float s = t - at;
        if (s <= 0.0f) {
            return 0.0f;
        }
        return (float)Math.exp(-s / 3.0f) * Mth.sin((float)(s * 1.7f));
    }

    static float slump(float t, float at, float ticks) {
        float u = (t - at) / ticks;
        if (u <= 0.0f) {
            return 0.0f;
        }
        if (u >= 1.0f) {
            float s = t - at - ticks;
            return 1.0f + 0.06f * (float)Math.exp(-s / 4.0f) * Mth.sin((float)(s * 0.9f));
        }
        return u * u * (3.0f - 2.0f * u);
    }
}

