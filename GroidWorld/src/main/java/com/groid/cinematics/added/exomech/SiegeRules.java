/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechMotionRules;

public final class SiegeRules {
    public static final float BODY_MULTIPLIER = 1.5f;
    public static final float PROJECTILE_MULTIPLIER = 2.0f;
    public static final float BASE_HEALTH = 1800.0f;
    public static final double ENGAGEMENT_MULTIPLIER = 0.6;
    public static final double HEIGHT_MULTIPLIER = 0.5;
    public static final double LASER_RANGE_MULTIPLIER = 1.75;
    public static final float THANATOS_MULTIPLIER = 1.5f;
    public static final float ARES_SCALE = 2.6999998f;
    public static final float TWINS_SCALE = 2.475f;
    public static final float DRAGON_SCALE = 4.0499997f;
    public static final int SPINE_SAMPLES = 512;
    public static final double ARES_SPEED = 0.72;
    public static final double TWINS_SPEED = 1.12;
    public static final double DIVE_SPEED = 1.85;
    public static final double DRAGON_SPEED = 1.18;
    public static final int STRIKE_WARNING = 32;
    public static final int STRIKE_ACTIVE = 10;
    public static final int WAVE_WARNING = 26;
    public static final int WAVE_ACTIVE = 32;
    public static final float STRIKE_RADIUS = 2.0f;
    public static final float WAVE_RADIUS = 16.0f;
    public static final float WAVE_HALF_WIDTH = 0.45f;

    private SiegeRules() {
    }

    public static float projectile(float radius) {
        return radius * 2.0f;
    }

    public static float scale(int variant) {
        return variant == 0 ? 2.6999998f : (MechMotionRules.twin(variant) ? 2.475f : 4.0499997f);
    }

    public static float tailScale(int index) {
        return index > 93 ? Math.max(0.32f, 1.0f - (float)(index - 93) * 0.085f) : 1.0f;
    }

    public static double segmentSpacing(int index) {
        return index == 0 ? 2.6324998140335083 : 2.6324998140335083 * (double)(SiegeRules.tailScale(index) + SiegeRules.tailScale(index - 1)) * 0.5;
    }

    public static int volleyInterval(int phase, boolean berserk) {
        return phase == 3 ? 52 : (berserk ? 23 : 32);
    }

    public static float waveRadius(int activeTick) {
        return 2.0f + 14.0f * Math.max(0.0f, Math.min(1.0f, (float)activeTick / 32.0f));
    }

    public static boolean waveIntersects(double minX, double minZ, double maxX, double maxZ, double radius) {
        return SiegeRules.waveIntersects(minX, minZ, maxX, maxZ, radius, 0.45f);
    }

    public static boolean waveIntersects(double minX, double minZ, double maxX, double maxZ, double radius, double halfWidth) {
        double nearestX;
        nearestX = minX > 0.0 ? minX : maxX < 0.0 ? -maxX : 0.0;
        double nearestZ = minZ > 0.0 ? minZ : (maxZ < 0.0 ? -maxZ : 0.0);
        double nearest = Math.max(nearestX, nearestZ);
        double farthest = Math.max(Math.max(Math.abs(minX), Math.abs(maxX)), Math.max(Math.abs(minZ), Math.abs(maxZ)));
        return nearest <= radius + halfWidth && farthest >= radius - halfWidth;
    }
}

