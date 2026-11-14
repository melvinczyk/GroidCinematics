/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.WrathAttack;
import java.util.Arrays;

public final class FlurryPressureRules {
    public static final int CYCLE = 100;
    public static final int SEGMENT_CYCLE = 32;
    public static final int SEGMENT_WARNING = 24;
    public static final int SEGMENT_LOCK = 16;
    public static final int EMITTERS = 3;
    public static final int SEGMENT_SHOTS = 5;
    public static final int TWIN_SHOTS = 7;
    public static final int TWIN_CYCLE = 16;
    public static final int TWIN_WARNING = 12;
    public static final double MIN_RANGE = 12.0;
    public static final double MAX_RANGE = 80.0;

    private FlurryPressureRules() {
    }

    public static int cycleTick(int tick) {
        if (tick < 0) {
            return -1;
        }
        int t = tick % WrathAttack.EXO_FLURRY.ticks;
        return t >= WrathAttack.EXO_FLURRY.ticks - 8 ? -1 : t % 100;
    }

    public static int segmentLocal(int tick) {
        int k = FlurryPressureRules.cycleTick(tick);
        return k < 0 || k >= 96 ? -1 : k % 32;
    }

    public static boolean segmentShot(int tick) {
        return FlurryPressureRules.segmentLocal(tick) == 24;
    }

    public static int twinLocal(int tick, int variant) {
        int rounds;
        int k = FlurryPressureRules.cycleTick(tick);
        if (k < 0 || variant != 1 && variant != 3) {
            return -1;
        }
        int elapsed = k - (variant == 1 ? 52 : 60);
        int n = rounds = variant == 1 ? 3 : 2;
        if (elapsed < 0 || elapsed >= rounds * 16) {
            return -1;
        }
        int local = elapsed % 16;
        int fire = tick % WrathAttack.EXO_FLURRY.ticks - local + 12;
        return fire >= WrathAttack.EXO_FLURRY.ticks - 8 ? -1 : local;
    }

    public static boolean twinShot(int tick, int variant) {
        return FlurryPressureRules.twinLocal(tick, variant) == 12;
    }

    public static boolean inRange(double distanceSqr) {
        return Double.isFinite(distanceSqr) && distanceSqr >= 144.0 && distanceSqr <= 6400.0;
    }

    public static int[] selectEmitters(double[] distances, boolean[] visible) {
        if (distances.length != visible.length) {
            throw new IllegalArgumentException("\u4f53\u8282\u8ddd\u79bb\u4e0e\u53ef\u89c1\u6027\u6570\u91cf\u4e0d\u4e00\u81f4");
        }
        int[] selected = new int[3];
        Arrays.fill(selected, -1);
        for (int slot = 0; slot < selected.length; ++slot) {
            double nearest = Double.POSITIVE_INFINITY;
            for (int i = 0; i < distances.length; i += 4) {
                if (!visible[i] || !FlurryPressureRules.inRange(distances[i]) || distances[i] >= nearest) continue;
                boolean spaced = true;
                for (int prior = 0; prior < slot; ++prior) {
                    if (selected[prior] < 0 || Math.abs(selected[prior] - i) >= 8) continue;
                    spaced = false;
                    break;
                }
                if (!spaced) continue;
                selected[slot] = i;
                nearest = distances[i];
            }
        }
        return selected;
    }
}

