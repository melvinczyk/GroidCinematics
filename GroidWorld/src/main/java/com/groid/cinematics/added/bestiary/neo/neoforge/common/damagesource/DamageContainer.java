/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.common.damagesource;

public final class DamageContainer {
    private DamageContainer() {
    }

    @FunctionalInterface
    public static interface IReductionFunction {
        public float modify(DamageContainer var1, float var2);
    }

    public static enum Reduction {
        INVULNERABILITY,
        MOB_EFFECTS,
        ARMOR,
        ENCHANTMENTS,
        ABSORPTION;

    }
}

