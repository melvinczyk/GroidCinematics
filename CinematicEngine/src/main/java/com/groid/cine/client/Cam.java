package com.groid.cine.client;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Camera moves a scene is built from, so a shot is one line instead of a page of vector maths. Each takes {@code k}, how far through the move
 * it is (0..1, shape it with {@link com.groid.cine.perform.Ease#shape} or {@link #ramp}), and gives a {@link Shot}; none of them cut, a
 * {@link Storyboard} cuts at the start of each of its shots. The envelopes ({@link #ramp}, {@link #window}) are the smooth 0..1 curves scenes
 * fade fog, tint and sound with.
 *
 * <pre>
 * Cam.orbit(boss, 14, 3, -40, 50, k, 60)                      // a quarter turn round him, 14 out and 3 up
 * Cam.dollyZoom(heart, front, 5, 5, 16, k)                    // pulled back as the lens closes: he stays, the world falls away
 * Cam.handheld(Cam.overShoulder(player, boss.position(), 2.5, 0.8, 0.4, 55), 0.15F, time)
 * </pre>
 */
public final class Cam {
    private Cam() {}

    // ------------------------------------------------------------------ envelopes

    /** 0 before {@code a}, 1 after {@code b}, a smoothstep between. */
    public static float ramp(float t, float a, float b) {
        float k = Mth.clamp((t - a) / Math.max(1e-4F, b - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    /** Up from 0 over {@code a..b}, held at 1, down to 0 over {@code c..d}. */
    public static float window(float t, float a, float b, float c, float d) {
        return ramp(t, a, b) * (1F - ramp(t, c, d));
    }

    /** {@code t} from {@code a} to {@code b} as 0..1, unshaped. */
    public static float k(float t, float a, float b) {
        return Mth.clamp((t - a) / Math.max(1e-4F, b - a), 0F, 1F);
    }

    // ------------------------------------------------------------------ moves

    /** A still camera at {@code eye} looking at {@code at}. */
    public static Shot look(Vec3 eye, Vec3 at, float fov) {
        return new Shot(eye, at, fov, false);
    }

    /** From {@code from} to {@code to} in a straight line, looking at {@code at} the whole way. */
    public static Shot dolly(Vec3 from, Vec3 to, Vec3 at, float k, float fov) {
        return new Shot(from.lerp(to, k), at, fov, false);
    }

    /** Straight up or down over {@code base}, from {@code fromY} to {@code toY} above it, looking at {@code at}. */
    public static Shot crane(Vec3 base, Vec3 at, double fromY, double toY, float k, float fov) {
        return new Shot(base.add(0, Mth.lerp(k, fromY, toY), 0), at, fov, false);
    }

    /**
     * Round {@code center} at {@code radius}, {@code height} over it, from {@code fromDeg} to {@code toDeg} (compass degrees as Minecraft's yaw:
     * 0 south, 90 west), looking at it.
     */
    public static Shot orbit(Vec3 center, double radius, double height, float fromDeg, float toDeg, float k, float fov) {
        Vec3 dir = Vec3.directionFromRotation(0, Mth.lerp(k, fromDeg, toDeg));
        return new Shot(center.add(dir.scale(radius)).add(0, height, 0), center, fov, false);
    }

    /** As {@link #orbit(Vec3, double, double, float, float, float, float)}, round an entity's middle, the angles from the way it faces. */
    public static Shot orbit(Entity e, double radius, double height, float fromDeg, float toDeg, float k, float fov) {
        Vec3 mid = e.position().add(0, e.getBbHeight() * 0.5, 0);
        return orbit(mid, radius, height, e.getYRot() + fromDeg, e.getYRot() + toDeg, k, fov);
    }

    /**
     * The dolly zoom: the camera pulled from {@code fromDist} to {@code toDist} along {@code dir} from {@code subject} while the lens narrows so the
     * subject keeps the same size ({@code width} blocks fill the frame), and the world behind it rushes away (or in).
     */
    public static Shot dollyZoom(Vec3 subject, Vec3 dir, double width, double fromDist, double toDist, float k) {
        double dist = Mth.lerp(k, fromDist, toDist);
        float fov = (float) Math.toDegrees(2 * Math.atan(width * 0.5 / Math.max(0.1, dist)));
        return new Shot(subject.add(dir.normalize().scale(dist)), subject, Mth.clamp(fov, 5F, 110F), false);
    }

    /**
     * Behind {@code e} and off its right shoulder ({@code back}, {@code side}, {@code up} blocks from its eyes, on its own facing), looking past it at
     * {@code at}. Show the player's own body with {@link CineScript#showSelf} when {@code e} is them.
     */
    public static Shot overShoulder(Entity e, Vec3 at, double back, double side, double up, float fov) {
        Vec3 eyes = e.getEyePosition();
        Vec3 f = at.subtract(eyes).multiply(1, 0, 1);
        f = f.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, e.getYRot()) : f.normalize();
        Vec3 right = new Vec3(-f.z, 0, f.x);
        return new Shot(eyes.subtract(f.scale(back)).add(right.scale(side)).add(0, up, 0), at, fov, false);
    }

    /** Riding along with {@code e}: {@code front, right, up} from its feet on its own facing, looking {@code lookFront} ahead of it at {@code lookUp}. */
    public static Shot track(Entity e, double front, double right, double up, double lookFront, double lookUp, float fov) {
        Vec3 f = Vec3.directionFromRotation(0, e.getYRot());
        Vec3 r = new Vec3(-f.z, 0, f.x);
        Vec3 base = e.position();
        return new Shot(base.add(f.scale(front)).add(r.scale(right)).add(0, up, 0), base.add(f.scale(lookFront)).add(0, lookUp, 0), fov, false);
    }

    /**
     * A hand-held camera: the shot's eye and aim wander a little ({@code amount} ~0.1 subtle, ~0.5 a run), smooth and the same on every screen
     * (worked out from the scene's {@code time}, not a random source).
     */
    public static Shot handheld(Shot s, float amount, float time) {
        double t = time * 0.05;
        Vec3 drift = new Vec3(wave(t, 1.0, 2.3), wave(t, 1.7, 3.1) * 0.6, wave(t, 1.3, 2.9)).scale(amount);
        Vec3 aim = new Vec3(wave(t + 7, 0.9, 2.1), wave(t + 3, 1.1, 2.7), wave(t + 5, 0.8, 1.9)).scale(amount * 0.6);
        return new Shot(s.eye().add(drift), s.lookAt().add(aim), s.fov(), s.roll() + (float) wave(t + 11, 0.7, 1.6) * amount * 2.5F,
                s.cut(), s.free(), s.exact());
    }

    /** The shot tilted {@code roll} degrees (a dutch angle: unease). */
    public static Shot dutch(Shot s, float roll) {
        return new Shot(s.eye(), s.lookAt(), s.fov(), roll, s.cut(), s.free(), s.exact());
    }

    private static double wave(double t, double a, double b) {
        return Math.sin(t * a * 6.283) * 0.6 + Math.sin(t * b * 6.283 + 1.3) * 0.4;
    }
}
