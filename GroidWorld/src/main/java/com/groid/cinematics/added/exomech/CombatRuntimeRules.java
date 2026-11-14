/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class CombatRuntimeRules {
    public static final int EMPTY_TIMEOUT = 600;
    public static final int MISSING_TIMEOUT = 600;
    public static final int TICKET_REFRESH = 8;
    public static final int TICKET_TIMEOUT = 80;
    public static final int BEAM_LEASE = 3;
    public static final int PARTICIPANT_RADIUS = 160;
    public static final int MOVEMENT_RADIUS = 112;
    public static final int PART_SYNC_INTERVAL = 2;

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

    public static boolean keepDetail(float x, float y, float z, int material, int detail) {
        if (detail == 2 || material >= 10 && material <= 16) {
            return true;
        }
        float largest = Math.max(x, Math.max(y, z));
        return detail == 1 ? largest >= 0.3f : largest >= 0.65f;
    }

    public static double[] local(double x, double y, double z, double scale, double yaw) {
        double a = Math.toRadians(yaw);
        double s = Math.sin(a);
        double c = Math.cos(a);
        return new double[]{(-c * x + s * z) * scale, y * scale, (-s * x - c * z) * scale};
    }
}

