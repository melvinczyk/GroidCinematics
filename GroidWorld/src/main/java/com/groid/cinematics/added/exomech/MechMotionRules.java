/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.ShowcaseRules;

public final class MechMotionRules {
    public static final double ARES_RADIUS = 32.0;
    public static final double ARTEMIS_RADIUS = 30.0;
    public static final double APOLLO_RADIUS = 27.0;
    public static final double DRAGON_RADIUS = 35.0;

    private MechMotionRules() {
    }

    public static int group(int variant) {
        return variant == 3 ? 1 : variant;
    }

    public static boolean twin(int variant) {
        return variant == 1 || variant == 3;
    }

    public static float twinsRatio(float artemis, float artemisMax, float apollo, float apolloMax) {
        return (artemis + apollo) / Math.max(1.0f, artemisMax + apolloMax);
    }

    public static float thresholdHealth(float threshold, float maximum, float partnerHealth, float partnerMaximum) {
        return Math.max(0.0f, threshold * (maximum + partnerMaximum) - partnerHealth);
    }

    public static float wrap(float angle) {
        return (angle % 360.0f + 540.0f) % 360.0f - 180.0f;
    }

    public static float approachAngle(float old, float goal, float limit) {
        return old + Math.max(-limit, Math.min(limit, MechMotionRules.wrap(goal - old)));
    }

    public static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    public static double smooth(double value) {
        double t = MechMotionRules.clamp(value, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    public static int twinCycle(int variant, boolean second) {
        return variant == 3 ? (second ? 252 : 314) : (second ? 340 : 304);
    }

    public static double pivotX(int arm) {
        return (double)(arm == 0 ? -30 : (arm == 1 ? 30 : (arm == 2 ? -25 : 25))) / 16.0;
    }

    public static double pivotY(int arm) {
        return (double)(arm < 2 ? 82 : 65) / 16.0;
    }

    public static double pivotZ(int arm) {
        return (double)(arm < 2 ? 3 : 4) / 16.0;
    }

    public static Arm arm(double tick, int phase, boolean berserk, int arm) {
        return MechMotionRules.arm(tick, arm, ShowcaseRules.cannonInterval(phase, berserk), 28, 240, ShowcaseRules.aresCycle(berserk), berserk, true);
    }

    public static Arm arm(double tick, int arm, int interval, int warning, int normal, int period, boolean sweeping, boolean enabled) {
        double sign = arm % 2 == 0 ? -1.0 : 1.0;
        double osc = tick * 0.037 + (double)arm * 1.65;
        double local = ((tick - (double)(arm * 16)) % (double)interval + (double)interval) % (double)interval;
        double brace = enabled ? MechMotionRules.smooth(local / Math.max(1.0, (double)warning * 0.57)) * (1.0 - MechMotionRules.smooth((local - (double)warning - 4.0) / 15.0)) : 0.0;
        double cycle = (tick % (double)period + (double)period) % (double)period;
        double sweep = sweeping ? MechMotionRules.smooth((cycle - (double)normal) / 28.0) * (1.0 - MechMotionRules.smooth((cycle - (double)period + 28.0) / 28.0)) : 0.0;
        double recoilTime = local - (double)warning;
        double recoil = enabled ? 0.62 * MechMotionRules.smooth(recoilTime / 1.5) * Math.exp(-Math.max(0.0, recoilTime - 1.5) * 0.32) * (1.0 - MechMotionRules.smooth((recoilTime - 8.0) / 4.0)) : 0.0;
        double strike = enabled ? MechMotionRules.smooth((local - (double)warning + 5.0) / 5.0) * (1.0 - MechMotionRules.smooth((local - (double)warning - 5.0) / 17.0)) : 0.0;
        return new Arm(Math.sin(osc * 0.8) * 7.0 - brace * 14.0 + strike * 25.0 + sweep * (12.0 + Math.sin(tick * 0.07 + (double)arm) * 13.0), sign * (5.0 + Math.sin(osc * 0.65) * 9.0 + brace * 12.0 - strike * 21.0 + sweep * 18.0), sign * (Math.sin(osc) * 10.0 + brace * 12.0 - strike * 10.0 + sweep * (19.0 + Math.sin(tick * 0.06 + (double)arm) * 10.0)), recoil);
    }

    public static double[] rotate(double x, double y, double z, double pitch, double yaw, double roll) {
        double a = Math.toRadians(pitch);
        double b = Math.toRadians(yaw);
        double c = Math.toRadians(roll);
        double yy = y * Math.cos(a) - z * Math.sin(a);
        double zz = y * Math.sin(a) + z * Math.cos(a);
        double xx = x * Math.cos(b) + zz * Math.sin(b);
        zz = -x * Math.sin(b) + zz * Math.cos(b);
        return new double[]{xx * Math.cos(c) - yy * Math.sin(c), xx * Math.sin(c) + yy * Math.cos(c), zz};
    }

    public static double[] armPoint(int arm, double x, double y, double z, double tick, int phase, boolean berserk) {
        return MechMotionRules.armPoint(arm, x, y, z, MechMotionRules.arm(tick, phase, berserk, arm));
    }

    public static double[] armPoint(int arm, double x, double y, double z, Arm pose) {
        double[] p = MechMotionRules.rotate(x - MechMotionRules.pivotX(arm), y - MechMotionRules.pivotY(arm), z - MechMotionRules.pivotZ(arm) + pose.recoil(), pose.pitch(), pose.yaw(), pose.roll());
        return new double[]{p[0] + MechMotionRules.pivotX(arm), p[1] + MechMotionRules.pivotY(arm), p[2] + MechMotionRules.pivotZ(arm)};
    }

    public static float bodyPitch(double dy, double horizontal) {
        return (float)MechMotionRules.clamp(Math.toDegrees(Math.atan2(dy, Math.max(0.01, horizontal))), -42.0, 42.0);
    }

    public static float bank(float yawStep, double speed) {
        return (float)MechMotionRules.clamp((double)(-yawStep) * 2.5 * Math.min(1.0, speed), -24.0, 24.0);
    }

    public record Arm(double pitch, double yaw, double roll, double recoil) {
    }
}

