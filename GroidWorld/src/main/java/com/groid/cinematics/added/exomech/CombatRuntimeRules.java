/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class CombatRuntimeRules {

    private CombatRuntimeRules() {
    }

    public static int detail(double distanceSquared) {
        return distanceSquared > 5184.0 ? 0 : (distanceSquared > 1296.0 ? 1 : 2);
    }

    public static int ringSegments(int quality, float radius) {
        return quality == 0 ? 12 : (quality == 1 ? 20 : (radius < 1.0f ? 20 : 32));
    }

    public static int helixSteps(int quality) {
        return quality == 0 ? 0 : (quality == 1 ? 12 : 24);
    }

    public static int particleDetail(int setting) {
        return setting >= 2 ? 0 : (setting == 1 ? 1 : 2);
    }

    public static double[] local(double x, double y, double z, double scale, double yaw) {
        double a = Math.toRadians(yaw);
        double s = Math.sin(a);
        double c = Math.cos(a);
        return new double[]{(-c * x + s * z) * scale, y * scale, (-s * x - c * z) * scale};
    }
}

