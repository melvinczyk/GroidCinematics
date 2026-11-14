/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.v21;

public final class TickRate {
    private static final TickRate INSTANCE = new TickRate();

    private TickRate() {
    }

    public static TickRate of(Object serverOrLevel) {
        return INSTANCE;
    }

    public boolean runsNormally() {
        return true;
    }

    public boolean isFrozen() {
        return false;
    }

    public float tickrate() {
        return 20.0f;
    }

    public void setTickRate(float rate) {
    }
}

