/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.lab.util;

public class TravelopticsEffectBypass {
    private static boolean bypassActive = false;

    public static void runWithBypass(Runnable action) {
        bypassActive = true;
        try {
            action.run();
        }
        finally {
            bypassActive = false;
        }
    }

    public static boolean isBypassActive() {
        return bypassActive;
    }
}

