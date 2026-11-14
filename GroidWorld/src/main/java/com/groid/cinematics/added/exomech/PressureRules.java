/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechMotionRules;

public final class PressureRules {
    private PressureRules() {
    }

    public static double radius(double requested, double minimum, double maximum) {
        return MechMotionRules.clamp(requested, minimum + 4.0, maximum - 4.0);
    }

    public static double boundedRadius(double requested, double current, double minimum, double maximum) {
        return MechMotionRules.clamp(requested, minimum, Math.max(maximum, current - 4.0));
    }

    public static double sweepPitch(int ray, int rays, double age, double speed, double base, double amplitude) {
        return MechMotionRules.clamp(base + Math.sin(age * speed * 0.019 + (double)ray * Math.PI * 2.0 / (double)rays) * amplitude, -75.0, 70.0);
    }

    public static double[] direction(double yaw, double pitch) {
        double a = Math.toRadians(yaw);
        double b = Math.toRadians(pitch);
        double c = Math.cos(b);
        return new double[]{Math.sin(a) * c, Math.sin(b), Math.cos(a) * c};
    }

    public static double[] fan(int shot, int count, double spacing) {
        double y;
        double x = ((double)shot - (double)(count - 1) / 2.0) * spacing;
        double d = y = count < 4 ? 0.0 : (double)(shot % 3 - 1) * spacing * 0.75;
        if (shot == count / 2) {
            x = 0.0;
            y = 0.0;
        }
        return new double[]{x, y};
    }
}

