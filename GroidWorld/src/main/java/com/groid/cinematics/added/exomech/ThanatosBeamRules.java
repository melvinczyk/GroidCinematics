/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.StormCombatRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ThanatosBeamRules {
    public static final int CHANNEL = 37;
    public static final int WARNING_START = 36;
    public static final int LOCK = 90;
    public static final int FIRE = 110;
    public static final int END = 300;
    public static final int WARNING = 74;
    public static final int DURATION = 190;
    public static final double TRACKING = Math.toRadians(0.65);
    public static final double MAX_PITCH = Math.toRadians(25.0);

    private ThanatosBeamRules() {
    }

    public static boolean warning(int tick) {
        return tick >= 36 && tick < 110;
    }

    public static boolean firing(int tick) {
        return tick >= 110 && tick < 300;
    }

    public static float progress(float activeTick) {
        return Math.max(0.0f, Math.min(1.0f, activeTick / 189.0f));
    }

    public static float heat(float activeTick) {
        float p = ThanatosBeamRules.progress(activeTick);
        return p * p * (3.0f - 2.0f * p);
    }

    public static float maximumRadius(float configured) {
        return Math.max(6.0f, Math.min(24.0f, configured * 6.0f));
    }

    public static float range(float configured) {
        return Math.max(144.0f, Math.min(384.0f, configured * 1.5f));
    }

    public static float radius(float maximum, float activeTick) {
        return maximum;
    }

    public static float envelope(float distance, float radius) {
        return StormCombatRules.annihilationEnvelope(Math.max(0.0f, distance), radius);
    }

    public static float[] shellColor(float activeTick) {
        return new float[]{1.0f, 0.035f, 0.09f};
    }

    public static float[] coreColor(float activeTick) {
        return new float[]{1.0f, 0.95f, 0.98f};
    }

    public static Vec3 aim(Vec3 desired, Vec3 fallback) {
        return ThanatosBeamRules.aimFromPivot(desired, fallback, 0.0);
    }

    public static Vec3 aimFromPivot(Vec3 desired, Vec3 fallback, double muzzleHeight) {
        Vec3 flat;
        if (desired.lengthSqr() < 1.0E-6) {
            desired = fallback;
        }
        if ((flat = new Vec3(desired.x, 0.0, desired.z)).lengthSqr() < 1.0E-6) {
            flat = new Vec3(fallback.x, 0.0, fallback.z);
        }
        if (flat.lengthSqr() < 1.0E-6) {
            flat = new Vec3(0.0, 0.0, 1.0);
        }
        double elevation = Math.atan2(desired.y, desired.horizontalDistance());
        double pitch = elevation - Math.asin(Math.max(-1.0, Math.min(1.0, muzzleHeight / Math.max(0.001, desired.length()))));
        pitch = Math.max(-MAX_PITCH, Math.min(MAX_PITCH, pitch));
        return flat.normalize().scale(Math.cos(pitch)).add(0.0, Math.sin(pitch), 0.0);
    }

    public static Vec3 track(Vec3 current, Vec3 desired, int tick) {
        if (tick >= 90 && tick <= 110) {
            return current;
        }
        if (tick >= 300) {
            return current;
        }
        Vec3 target = ThanatosBeamRules.aim(desired, current);
        double limit = tick < 90 ? 0.055 : TRACKING * Math.min(1.0, (double)(tick - 110) / 20.0);
        double[] direction = StormCombatRules.steer(current.x, current.y, current.z, target.x, target.y, target.z, limit);
        return new Vec3(direction[0], direction[1], direction[2]);
    }

    public static boolean intersects(AABB box, Vec3 start, Vec3 end, float maximum) {
        double half;
        Vec3 delta = end.subtract(start);
        float length = (float)delta.length();
        if (length < 0.001f) {
            return false;
        }
        Vec3 axis = delta.scale((double)(1.0f / length));
        Vec3 center = box.getCenter();
        double along = center.subtract(start).dot(axis);
        if (along + (half = (Math.abs(axis.x) * box.getXsize() + Math.abs(axis.y) * box.getYsize() + Math.abs(axis.z) * box.getZsize()) * 0.5) < 0.0 || along - half > (double)length) {
            return false;
        }
        AABB broad = box.inflate((double)maximum);
        if (!broad.contains(start) && broad.clip(start, end).isEmpty()) {
            return false;
        }
        for (int i = 0; i < 64; ++i) {
            double from = Math.pow((double)i / 64.0, 1.5);
            double to = Math.pow((double)(i + 1) / 64.0, 1.5);
            Vec3 a = start.add(delta.scale(from));
            Vec3 b = start.add(delta.scale(to));
            double lo = 0.0;
            double hi = 1.0;
            for (int n = 0; n < 14; ++n) {
                double u = lo + (hi - lo) / 3.0;
                double v = hi - (hi - lo) / 3.0;
                if (box.distanceToSqr(a.lerp(b, u)) < box.distanceToSqr(a.lerp(b, v))) {
                    hi = v;
                    continue;
                }
                lo = u;
            }
            double u = (lo + hi) * 0.5;
            double r = maximum * ThanatosBeamRules.envelope((float)((double)length * (from + (to - from) * u)), maximum);
            if (box.distanceToSqr(a.lerp(b, u)) <= r * r) {
                return true;
            }
            double ra = maximum * ThanatosBeamRules.envelope((float)((double)length * from), maximum);
            double rb = maximum * ThanatosBeamRules.envelope((float)((double)length * to), maximum);
            if (!(box.distanceToSqr(a) <= ra * ra) && !(box.distanceToSqr(b) <= rb * rb)) continue;
            return true;
        }
        return false;
    }
}

