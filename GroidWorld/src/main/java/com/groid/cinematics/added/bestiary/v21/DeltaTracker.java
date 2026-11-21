/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.v21;

public interface DeltaTracker {
    public float getGameTimeDeltaPartialTick(boolean var1);

    default public float getGameTimeDeltaTicks() {
        return 1.0f;
    }

    default public float getRealtimeDeltaTicks() {
        return 1.0f;
    }

    public static DeltaTracker of(float partial) {
        return frozen -> partial;
    }
}

