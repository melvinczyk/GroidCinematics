/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class VictoryRewardRules {
    private VictoryRewardRules() {
    }

    public static boolean shouldDrop(boolean controllerPresent, boolean paid, int members, boolean allDefeated) {
        return controllerPresent && !paid && members == 4 && allDefeated;
    }
}

