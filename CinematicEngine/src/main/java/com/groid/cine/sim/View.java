package com.groid.cine.sim;

import com.groid.cine.client.Shot;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * A camera as the screen sees it: where it is, its axes (forward, right, up, after the roll) and its lens. Projects the world onto the
 * screen exactly as the game draws it: Minecraft's field of view is vertical, the frame {@link #ASPECT} wide.
 * Screen units: x from -1 (left edge) to 1 (right edge), y from -1 (bottom) to 1 (top).
 */
public record View(Vec3 eye, Vec3 f, Vec3 r, Vec3 u, double tanV, double tanH, float fov, float roll) {
    /** The scenes are filmed and checked at 16:9. */
    public static final double ASPECT = 16.0 / 9.0;

    public static View of(Shot s) { return of(s, ASPECT); }

    public static View of(Shot s, double aspect) {
        Vec3 f = s.lookAt().subtract(s.eye());
        f = f.lengthSqr() < 1e-12 ? new Vec3(0, 0, 1) : f.normalize();
        Vec3 r = f.cross(new Vec3(0, 1, 0));
        r = r.lengthSqr() < 1e-9 ? new Vec3(1, 0, 0) : r.normalize();
        Vec3 u = r.cross(f).normalize();
        if (s.roll() != 0) {
            double a = Math.toRadians(s.roll()), c = Math.cos(a), si = Math.sin(a);
            Vec3 r2 = r.scale(c).add(u.scale(si)), u2 = u.scale(c).subtract(r.scale(si));
            r = r2;
            u = u2;
        }
        double tv = Math.tan(Math.toRadians(s.fov()) / 2);
        return new View(s.eye(), f, r, u, tv, tv * aspect, s.fov(), s.roll());
    }

    /** Where {@code p} falls on the screen: {x, y, depth}; null behind the lens (or within 5 cm of it). */
    @Nullable
    public double[] project(Vec3 p) {
        Vec3 d = p.subtract(eye);
        double z = d.dot(f);
        if (z < 0.05) return null;
        return new double[]{d.dot(r) / (z * tanH), d.dot(u) / (z * tanV), z};
    }

    /** True when {@code p} is in front of the lens and within {@code margin} of the frame (1: the edge itself). */
    public boolean inFrame(Vec3 p, double margin) {
        double[] s = project(p);
        return s != null && Math.abs(s[0]) <= margin && Math.abs(s[1]) <= margin;
    }

    /** How much of the frame's height one block fills at {@code depth}. */
    public double blockFill(double depth) { return 1.0 / (2 * depth * tanV); }

    /** The frame's height filled by something {@code height} tall standing at {@code at} (its middle): 1 = the whole frame. */
    public double fill(Vec3 at, double height) {
        double[] s = project(at);
        return s == null ? 0 : height * blockFill(s[2]);
    }

    /** The lens's pitch, degrees: + looking up. */
    public double pitch() { return Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, f.y)))); }

    /** The lens's heading, Minecraft yaw degrees (0 = +z, 90 = -x). */
    public double yaw() { return Math.toDegrees(Math.atan2(-f.x, f.z)); }

    /** The angle between two views' axes, degrees. */
    public double turnTo(View o) { return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, f.dot(o.f))))); }

    /**
     * Which way something facing {@code yaw} (Minecraft degrees) points across the screen: -1 left .. 1 right, and how much toward the lens
     * (the second value: 1 straight at it, -1 straight away).
     */
    public double[] facing(float yaw) {
        double ry = Math.toRadians(yaw);
        Vec3 d = new Vec3(-Math.sin(ry), 0, Math.cos(ry));
        return new double[]{d.dot(r), -d.dot(f)};
    }

    /** The vertical angle from the lens to {@code p}, degrees: + the point is above the lens (the camera looks up at it). */
    public double elevationTo(Vec3 p) {
        Vec3 d = p.subtract(eye);
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        return Math.toDegrees(Math.atan2(d.y, Math.max(1e-6, h)));
    }
}
