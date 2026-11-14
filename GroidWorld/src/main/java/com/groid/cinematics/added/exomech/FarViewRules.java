/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class FarViewRules {
    public static final int RANGE = 2048;
    public static final int TRACKING_CHUNKS = 128;
    public static final int SYNC_INTERVAL = 2;
    public static final int LEASE_TICKS = 40;
    public static final int PACKET_ENTITIES = 32;

    public static boolean inRange(double distanceSquared) {
        return Double.isFinite(distanceSquared) && distanceSquared >= 0.0 && distanceSquared <= 4194304.0;
    }

    public static double boxDistanceSquared(double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double dx = Math.max(0.0, Math.max(minX - x, x - maxX));
        double dy = Math.max(0.0, Math.max(minY - y, y - maxY));
        double dz = Math.max(0.0, Math.max(minZ - z, z - maxZ));
        return dx * dx + dy * dy + dz * dz;
    }

    private FarViewRules() {
    }
}

