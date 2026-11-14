/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import net.minecraft.world.phys.Vec3;

public final class AresLaserRules {
    public static final int ORANGE_STAGGER = 18;
    public static final int ORANGE_ACQUIRE = 24;
    public static final int ORANGE_WARNING = 32;
    public static final int ORANGE_DURATION = 48;
    public static final int GREEN_CYCLE = 70;
    public static final int GREEN_ACQUIRE = 26;
    public static final int GREEN_WARNING = 38;
    public static final int GREEN_DURATION = 32;
    public static final double ORANGE_TRACKING = 0.012;
    private static final Vec3 FORWARD = new Vec3(0.0, 0.0, 1.0);

    private AresLaserRules() {
    }

    public static Vec3 direction(Vec3 origin, Vec3 point) {
        Vec3 delta = point.subtract(origin);
        return delta.lengthSqr() < 1.0E-8 ? FORWARD : delta.normalize();
    }

    public static boolean orangeActive(int local) {
        return local >= 0 && local < 80;
    }

    public static Vec3 orangeLock(Vec3 previous, Vec3 origin, Vec3 predicted, int local) {
        if (previous == null) {
            return predicted;
        }
        if (local < 24) {
            return AresLaserRules.track(previous, origin, predicted, 0.1);
        }
        if (local < 32) {
            return previous;
        }
        return AresLaserRules.track(previous, origin, predicted, 0.012);
    }

    private static Vec3 track(Vec3 previous, Vec3 origin, Vec3 predicted, double limit) {
        Vec3 from = AresLaserRules.direction(origin, previous);
        Vec3 to = AresLaserRules.direction(origin, predicted);
        double[] v = StormCombatRules.steer(from.x, from.y, from.z, to.x, to.y, to.z, limit);
        return origin.add(new Vec3(v[0], v[1], v[2]).scale(Math.max(0.001, origin.distanceTo(predicted))));
    }

    public static Vec3 greenPoint(Vec3 predicted, Vec3 across, int arm) {
        double lane = switch (arm) {
            case 0 -> -4.5;
            case 1 -> 1.5;
            case 2 -> -1.5;
            default -> 4.5;
        };
        return predicted.add(across.scale(lane));
    }

    public static Vec3 greenLock(Vec3 previous, Vec3 origin, Vec3 predictedLane, int local) {
        if (previous == null) {
            return predictedLane;
        }
        return local < 26 ? AresLaserRules.track(previous, origin, predictedLane, 0.08) : previous;
    }

    public static boolean attached(WrathAttack attack, int channel, int tint) {
        return channel >= 10 && channel < 14 && (attack == WrathAttack.AIMED_LASER_BURSTS && tint == 0 || attack == WrathAttack.PLASMA_CHASE_SEQUENCE && tint == 1);
    }

    public static Vec3 beamEnd(Vec3 start, Vec3 direction, double clippedLength) {
        return start.add(direction.normalize().scale(Math.max(0.0, clippedLength)));
    }
}

