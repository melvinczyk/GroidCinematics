package com.groid.cine.perform;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Where a head looks, as a pure function of time: a list of {@link Look}s (from a time on, look at that point), turned to with the
 * speed of a real glance (quick out, a small overshoot, settled), with the little darts of attention a living face makes while it holds
 * a look. Gives the head's turn off the body, degrees: yaw (+ to the actor's right, as Minecraft's yaw grows) and pitch (+ down).
 * The same at every time on every screen, so a cutscene's camera and its simulator see the same face.
 */
public final class Gaze {
    private Gaze() {}

    /** Where something is at a time (a face that moves, a point that does not). */
    @FunctionalInterface
    public interface Target { Vec3 at(float time); }

    /** From {@code at} (ticks) on, look at {@code target} (null: straight ahead). */
    public record Look(float at, Target target) {
        public static Look at(float at, Vec3 point) { return new Look(at, point == null ? null : t -> point); }
    }

    /** The head's turn off the body: yaw, pitch. {@code head} is where the head is now, {@code bodyYaw} the way the body faces. */
    public static float[] aim(Vec3 head, float bodyYaw, List<Look> looks, float time, long seed) {
        return aim(head, bodyYaw, looks, time, seed, 75F, 40F);
    }

    public static float[] aim(Vec3 head, float bodyYaw, List<Look> looks, float time, long seed, float maxYaw, float maxPitch) {
        int i = -1;
        for (int j = 0; j < looks.size(); j++) if (looks.get(j).at() <= time) i = j;
        float[] to = i < 0 ? new float[2] : angles(head, bodyYaw, point(looks.get(i), time), maxYaw, maxPitch);
        if (i >= 0) {
            float[] from = i == 0 ? new float[2] : angles(head, bodyYaw, point(looks.get(i - 1), time), maxYaw, maxPitch);
            float dy = to[0] - from[0], dp = to[1] - from[1];
            float span = Math.max(Math.abs(dy), Math.abs(dp));
            float dur = Mth.clamp(3F + span / 8F, 3F, 16F);
            float k = turn((time - looks.get(i).at()) / dur);
            to = new float[]{from[0] + dy * k, from[1] + dp * k};
        }
        // attention darting about the target: a small shift held a while, every second or so
        float beat = 18F + 14F * unit(seed, 0);
        int n = (int) Math.floor(time / beat);
        float u = time - n * beat;
        float k = Mth.clamp(u / 2.5F, 0F, 1F);
        float jy = Mth.lerp(k, dart(seed, n - 1, 1), dart(seed, n, 1)), jp = Mth.lerp(k, dart(seed, n - 1, 2), dart(seed, n, 2));
        return new float[]{to[0] + jy * 3.0F, to[1] + jp * 1.6F};
    }

    private static Vec3 point(Look l, float time) { return l.target() == null ? null : l.target().at(time); }

    /** The turn's shape: quick out of the old look, past the new by a little, settled (u 0..1+). */
    public static float turn(float u) {
        if (u <= 0) return 0F;
        if (u >= 1.6F) return 1F;
        if (u < 1F) {
            float e = 1F - (1F - u) * (1F - u) * (1F - u);
            return e * 1.06F;
        }
        return 1.06F - 0.06F * Mth.clamp((u - 1F) / 0.6F, 0F, 1F);
    }

    /** The yaw and pitch from a head facing {@code bodyYaw} to {@code target}, clamped as a neck turns. */
    public static float[] angles(Vec3 head, float bodyYaw, Vec3 target, float maxYaw, float maxPitch) {
        if (target == null) return new float[2];
        Vec3 d = target.subtract(head);
        double flat = Math.sqrt(d.x * d.x + d.z * d.z);
        if (flat < 1e-4 && Math.abs(d.y) < 1e-4) return new float[2];
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, flat));
        return new float[]{Mth.clamp(Mth.wrapDegrees(yaw - bodyYaw), -maxYaw, maxYaw), Mth.clamp(pitch, -maxPitch, maxPitch)};
    }

    private static float dart(long seed, int n, int axis) { return unit(seed * 31 + n * 7919L + axis * 104729L, axis) * 2F - 1F; }

    /** A fixed number in 0..1 for a seed. */
    public static float unit(long seed, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + salt * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return (h >>> 11) / (float) (1L << 53);
    }
}
