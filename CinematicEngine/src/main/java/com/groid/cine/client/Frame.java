package com.groid.cine.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * A shot composed by intent, the way an operator frames one, instead of a camera position typed in: who it is on, how much of the
 * world the frame's height takes in at them, from which side, from how low or high, and where on the screen they sit (the thirds, with
 * room to look into). The eye and the aim follow from those; move the subject and the framing holds.
 *
 * <pre>
 * Frame.on(face, yaw).height(1.4).angle(30).tilt(8).place(-0.33F, 0.15F).shot()   // a close three-quarter from a little below, on the left third
 * Frame.on(face, yaw).with(other).height(3).angle(90).shot()                       // a two-shot, side on
 * </pre>
 * Angles: {@code angle} is round from the subject's front (0 straight on, 90 its left side, -90 its right, 180 behind); {@code tilt} &gt; 0
 * puts the camera below the eyes looking up (a hero, a threat), &lt; 0 above looking down (small, beaten). {@code place} is the
 * subject's spot on screen, -1..1 of the half frame (+x right, +y up): ±0.33 is a third.
 */
public final class Frame {
    private Vec3 subject;
    private final float facing;
    private double height = 2.4, aspect = 16.0 / 9.0;
    private float angle = 20F, tilt = 0F, fov = 50F, sx = 0F, sy = 0.12F, roll = 0F;
    private Vec3 other;

    private Frame(Vec3 subject, float facing) {
        this.subject = subject;
        this.facing = facing;
    }

    /** Framed on {@code subject} (a face: its eyes), who faces {@code facing} (yaw). */
    public static Frame on(Vec3 subject, float facing) { return new Frame(subject, facing); }

    /** The world's height the frame takes in at the subject, in blocks: ~0.8 an extreme close-up, ~1.4 a close-up, ~2.6 a medium, ~7 a wide. */
    public Frame height(double blocks) { this.height = blocks; return this; }

    /** Round from the subject's front, degrees (+ toward its left). */
    public Frame angle(float deg) { this.angle = deg; return this; }

    /** + from below looking up, - from above looking down, degrees. */
    public Frame tilt(float deg) { this.tilt = deg; return this; }

    /** Where the subject sits on screen, -1..1 of the half frame. */
    public Frame place(float x, float y) { this.sx = x; this.sy = y; return this; }

    public Frame fov(float deg) { this.fov = deg; return this; }

    public Frame roll(float deg) { this.roll = deg; return this; }

    /** The screen's width over its height (16:9 unless said). */
    public Frame aspect(double a) { this.aspect = a; return this; }

    /** A two-shot: {@code other} in frame too (the framing's middle between them, the height grown until both fit with room). */
    public Frame with(Vec3 other) { this.other = other; return this; }

    /** How far the camera stands off the subject for this framing. */
    public double distance() {
        return frameHeight() * 0.5 / Math.tan(Math.toRadians(fov) * 0.5);
    }

    private Vec3 middle() { return other == null ? subject : subject.lerp(other, 0.5); }

    private double frameHeight() {
        if (other == null) return height;
        Vec3 d = other.subtract(subject);
        // the pair seen across: their spread across the view and up it, with a fifth to spare round them
        Vec3 view = dir();
        Vec3 right = new Vec3(-view.z, 0, view.x).normalize();
        double across = Math.abs(d.dot(right)), up = Math.abs(d.y);
        return Math.max(height, Math.max(across * 1.4 / aspect, up * 1.4));
    }

    /** From the subject toward the camera. */
    private Vec3 dir() {
        double yaw = Math.toRadians(facing + angle), pitch = Math.toRadians(-tilt);
        return new Vec3(-Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
    }

    public Vec3 eye() { return middle().add(dir().scale(distance())); }

    public Shot shot() {
        Vec3 mid = middle();
        double dist = distance();
        Vec3 eye = mid.add(dir().scale(dist));
        Vec3 forward = mid.subtract(eye).normalize();
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = right.cross(forward).normalize();
        double tv = Math.tan(Math.toRadians(fov) * 0.5);
        // aim off the subject so it lands where it was placed
        Vec3 aim = mid.subtract(right.scale(sx * aspect * tv * dist)).subtract(up.scale(sy * tv * dist));
        return new Shot(eye, aim, Mth.clamp(fov, 5F, 110F), roll, false);
    }
}
