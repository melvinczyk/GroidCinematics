package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.port.compat.MathCompat;

public final class MinotaurAnimationTiming {
    public static final double WALK_LENGTH = 2.439;
    public static final double RUN_LENGTH = 1.343;
    public static final double ROAR_SOUND_SECONDS = 2.75;
    public static final int AXE_RELEASE = 15;
    public static final int[] COMBO_HITS = new int[]{19, 33, 46};
    public static final int[] SWORD_COMBO_HITS = new int[]{18, 42};
    public static final int PUNCH_SINGLE_HIT = 25;
    public static final Track CLEAVE = MinotaurAnimationTiming.track(48, 2.3864, 18.0, 0.9091);
    public static final Track CHOP = MinotaurAnimationTiming.track(40, 1.9583, 26.0, 1.25);
    public static final Track SLAM = MinotaurAnimationTiming.track(44, 1.9583, 26.0, 1.25);
    public static final Track COMBO = new Track(new double[]{0.0, 19.0, 33.0, 46.0, 73.0}, new double[]{0.0, 0.9583, 1.6667, 2.2917, 3.625});
    public static final Track SWORD_COMBO = new Track(new double[]{0.0, 18.0, 42.0, 73.0}, new double[]{0.0, 0.9166666666666666, 2.0833333333333335, 3.625});
    public static final Track SPIN = MinotaurAnimationTiming.track(36, 1.8, 19.0, 0.95);
    public static final Track THROW = MinotaurAnimationTiming.track(30, 1.25, 15.0, 0.7083);
    public static final Track RUBBLE = MinotaurAnimationTiming.track(58, 1.9583, 26.0, 1.2917);
    public static final Track CHAIN = MinotaurAnimationTiming.track(36, 1.7917, 25.0, 1.25);
    public static final Track ARROWS = MinotaurAnimationTiming.track(38, 1.7917, 20.0, 1.25);
    public static final Track PUNCH = MinotaurAnimationTiming.track(40, 1.9583, 25.0, 1.25);
    public static final Track BACK_KICK = MinotaurAnimationTiming.track(30, 1.5, 15.0, 0.75);
    public static final Track DRAW_SWORD = MinotaurAnimationTiming.track(34, 1.7083, new double[0]);
    public static final Track DRAW_AXE = MinotaurAnimationTiming.track(24, 1.0, new double[0]);
    public static final Track SHEATHE_SWORD = MinotaurAnimationTiming.track(24, 1.5417, new double[0]);
    public static final Track SHEATHE_AXE = MinotaurAnimationTiming.track(20, 1.0, new double[0]);
    public static final Track ROAR = MinotaurAnimationTiming.track(150, 7.4713, new double[0]);
    public static final int ENTRY_CAMERA_TICKS = 50;
    public static final int ENTRY_BREAK_TICK = 162;
    public static final int ENTRY_WALK_END_TICK = 190;
    public static final int ENTRY_END_TICK = 290;
    public static final float ENTRY_ROAR_PITCH = 1.5f;
    public static final Track ENTRY_ROAR = new Track(new double[]{0.0, 190.0, 210.0, 290.0}, new double[]{0.0, 0.0, 2.75, 7.4713});
    public static final Track FIRE_ROAR = new Track(new double[]{0.0, 18.0, 24.0, 78.0, 92.0, 108.0}, new double[]{0.0, 2.5862, 3.0172, 5.364, 6.1303, 7.4713});
    public static final Track BELCH = MinotaurAnimationTiming.track(65, 3.25, new double[0]);
    public static final Track LEAP = MinotaurAnimationTiming.track(20, 0.9703, new double[0]);
    public static final Track LAND = MinotaurAnimationTiming.track(23, 1.4, new double[0]);
    public static final Track DIES = MinotaurAnimationTiming.track(85, 2.9583, new double[0]);
    public static final Track REVIVE = MinotaurAnimationTiming.track(30, 0.6667, new double[0]);

    public static boolean crossedFootstep(double previous, double current, boolean walking) {
        double length = walking ? 2.439 : 1.343;
        double first = (double)(walking ? 29 : 18) / 24.0;
        double second = (double)(walking ? 58 : 32) / 24.0;
        return Math.floor((current - first) / length) > Math.floor((previous - first) / length) || Math.floor((current - second) / length) > Math.floor((previous - second) / length);
    }

    public static double entryWalkDistance(double tick, double distance) {
        double t = MathCompat.clamp((tick - 162.0) / 28.0, 0.0, 1.0);
        return distance * (t + Math.sin(Math.PI * t) / Math.PI);
    }

    private MinotaurAnimationTiming() {
    }

    public static double chargeSeconds(double tick, int windup) {
        return MathCompat.clamp(tick / (double)Math.max(1, windup), 0.0, 1.0) * 3.4849;
    }

    private static Track track(int end, double length, double ... events) {
        double[] ticks = new double[events.length / 2 + 2];
        double[] frames = new double[ticks.length];
        for (int i = 0; i < events.length / 2; ++i) {
            ticks[i + 1] = events[i * 2];
            frames[i + 1] = events[i * 2 + 1];
        }
        ticks[ticks.length - 1] = end;
        frames[frames.length - 1] = length;
        return new Track(ticks, frames);
    }

    public static final class Track {
        private final double[] ticks;
        private final double[] frames;

        private Track(double[] ticks, double[] frames) {
            this.ticks = ticks;
            this.frames = frames;
        }

        public int roarSoundTick() {
            int tick = 1;
            while ((double)tick <= this.ticks[this.ticks.length - 1]) {
                if (this.seconds(tick) >= 2.75) {
                    return tick;
                }
                ++tick;
            }
            throw new IllegalStateException("Roar clip does not reach frame 66");
        }

        public double seconds(double tick) {
            if (tick <= 0.0) {
                return 0.0;
            }
            for (int i = 1; i < this.ticks.length; ++i) {
                if (!(tick <= this.ticks[i])) continue;
                double alpha = (tick - this.ticks[i - 1]) / (this.ticks[i] - this.ticks[i - 1]);
                return this.frames[i - 1] + alpha * (this.frames[i] - this.frames[i - 1]);
            }
            return this.frames[this.frames.length - 1];
        }
    }
}

