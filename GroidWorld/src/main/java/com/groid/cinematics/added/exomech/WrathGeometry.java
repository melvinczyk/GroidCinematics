/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.WrathAttack;

public final class WrathGeometry {
    public static final double CYCLONE_RADIUS = 12.0;
    public static final double CYCLONE_INNER = 2.2;
    public static final double CYCLONE_EDGE = 0.32;
    public static final double CYCLONE_HEIGHT = 7.0;

    private WrathGeometry() {
    }

    public static double dashSpeed(double requested, double movement) {
        return Math.max(0.0, Math.min(4.5, requested * Math.min(1.5, Math.max(0.0, movement))));
    }

    public static double engagementRadius(double minimum, double maximum) {
        return Math.max(minimum + 4.0, Math.min(30.0, maximum * 0.78));
    }

    public static double pursuit(double distance, double radius) {
        return Math.min(1.8, 1.0 + Math.max(0.0, distance - radius) / 40.0);
    }

    public static boolean targetJump(double distanceSquared) {
        return distanceSquared > 1024.0;
    }

    public static double contactRadius(int variant) {
        return variant == 0 ? 1.5 : (variant == 2 ? 1.4 : 1.0);
    }

    public static double[] blade(double angle, double radius) {
        double x = Math.cos(angle) * radius;
        double z = Math.sin(angle) * radius;
        return new double[]{x, z * 0.7071067811865476, z * 0.7071067811865476};
    }

    public static int dashWarning(int requested) {
        return Math.max(24, requested);
    }

    public static boolean firing(int local, int warning, int duration) {
        return local >= warning && local < warning + duration;
    }

    public static int localTime(int clock, WrathAttack attack) {
        int t = clock - 0;
        return attack == WrathAttack.EXO_FLURRY && t >= 0 ? t % attack.ticks : t;
    }

    public static boolean recovering(int tick, WrathAttack attack) {
        return tick < 0 || tick >= attack.ticks - 8;
    }
}

