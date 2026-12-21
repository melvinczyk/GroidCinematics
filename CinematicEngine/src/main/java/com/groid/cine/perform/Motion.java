package com.groid.cine.perform;

import net.minecraft.world.phys.Vec3;

/**
 * Secondary motion derived from where an actor goes, never keyed (NarrativeCraft's actors read as alive because the game derives their
 * lean and body lag from the real movement; this does it for a path that is a function of time): the body leans into a start, rocks back
 * at a stop and settles, banks into a turn, and the body trails the head round a turn. Pure: the same at every time on every screen.
 *
 * <pre>
 * Motion m = Motion.of(t -> pos(t), t -> yaw(t), time, Motion.FLOAT);
 * torso += (m.pitch(), -m.lag(), m.roll());  head += (0, m.lag() * 0.8, 0);
 * </pre>
 */
public record Motion(float pitch, float roll, float lag, float speed) {
    public static final Motion STILL = new Motion(0, 0, 0, 0);

    /** How a body carries itself: lean degrees per block/s of acceleration, the most, the spring that is its inertia, how far the body trails. */
    public record Carry(float lean, float bank, float max, Spring body, Spring turn, float trail) {}

    /** Floating (a ghost, a flier): loose, leans far, slow to settle. */
    public static final Carry FLOAT = new Carry(7F, 5F, 22F, Spring.of(1.3F, 0.38F), Spring.of(2.0F, 0.6F), 0.7F);
    /** Walking: a little lean, quick to settle. */
    public static final Carry WALK = new Carry(4F, 3F, 10F, Spring.of(2.2F, 0.5F), Spring.of(2.8F, 0.75F), 0.55F);
    /** Heavy (a big boss): slow, small lean, long settle. */
    public static final Carry HEAVY = new Carry(3F, 2F, 8F, Spring.of(1.0F, 0.45F), Spring.of(1.4F, 0.8F), 0.4F);

    @FunctionalInterface
    public interface Yaw { float at(float time); }

    /**
     * At {@code time}: {@code pitch} + leans forward, {@code roll} + leans to the actor's right, {@code lag} degrees the body is behind
     * the facing (+ when the facing has turned right of the body), {@code speed} blocks a second.
     */
    public static Motion of(Spring.Point path, Yaw yaw, float time, Carry c) {
        Vec3 v = vel(path, time);
        // the inertia: a spring chasing the velocity; what the body feels is the velocity it has not caught up with
        Vec3 felt = v.subtract(c.body().point(t -> vel(path, t), time));
        double y = Math.toRadians(yaw.at(time));
        Vec3 fwd = new Vec3(-Math.sin(y), 0, Math.cos(y)), right = new Vec3(-Math.cos(y), 0, -Math.sin(y));
        float pitch = clamp((float) felt.dot(fwd) * c.lean(), c.max());
        float roll = clamp((float) felt.dot(right) * c.bank(), c.max());
        // the body trails the facing round a turn (unwrapped against now, so a turn through 180 is not a spin)
        float now = yaw.at(time);
        double body = c.turn().at(t -> now + wrap(yaw.at(t) - now), time);
        float lag = clamp((float) (now - body) * c.trail(), 35F);
        return new Motion(pitch, roll, lag, (float) v.length());
    }

    /** Blocks a second, from a tick either side. */
    public static Vec3 vel(Spring.Point path, float t) {
        return path.at(t + 1).subtract(path.at(t - 1)).scale(10);
    }

    private static float clamp(float v, float m) { return Math.max(-m, Math.min(m, v)); }

    private static float wrap(float d) {
        d %= 360F;
        if (d >= 180F) d -= 360F;
        if (d < -180F) d += 360F;
        return d;
    }
}
