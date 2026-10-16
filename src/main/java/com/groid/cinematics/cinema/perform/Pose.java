package com.groid.cinematics.cinema.perform;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A body position as offsets from a model's rest: per bone, rotation in degrees (x, y, z) and position in model units. A bone a
 * pose does not mention is at rest in it.
 */
public final class Pose {
    /** rx ry rz px py pz */
    final Map<String, float[]> bones = new LinkedHashMap<>();

    public static Pose of() {
        return new Pose();
    }

    public Pose rot(String bone, float x, float y, float z) {
        float[] a = bones.computeIfAbsent(bone, k -> new float[6]);
        a[0] += x;
        a[1] += y;
        a[2] += z;
        return this;
    }

    public Pose pos(String bone, float x, float y, float z) {
        float[] a = bones.computeIfAbsent(bone, k -> new float[6]);
        a[3] += x;
        a[4] += y;
        a[5] += z;
        return this;
    }

    /** This pose and {@code o} laid together (rotations and positions add). */
    public Pose plus(Pose o) {
        Pose p = new Pose();
        for (var e : bones.entrySet()) p.bones.put(e.getKey(), e.getValue().clone());
        for (var e : o.bones.entrySet()) {
            float[] a = p.bones.computeIfAbsent(e.getKey(), k -> new float[6]);
            for (int i = 0; i < 6; i++) a[i] += e.getValue()[i];
        }
        return p;
    }

    /** This pose scaled to {@code k} of itself. */
    public Pose scaled(float k) {
        Pose p = new Pose();
        for (var e : bones.entrySet()) {
            float[] a = e.getValue().clone();
            for (int i = 0; i < 6; i++) a[i] *= k;
            p.bones.put(e.getKey(), a);
        }
        return p;
    }

    /** The same pose seen in a mirror: left and right swapped, y and z rotations negated. */
    public Pose mirrored() {
        Pose p = new Pose();
        for (var e : bones.entrySet()) {
            String b = e.getKey();
            String m = b.startsWith("left_") ? "right_" + b.substring(5) : b.startsWith("right_") ? "left_" + b.substring(6) : b;
            float[] a = e.getValue().clone();
            a[1] = -a[1];
            a[2] = -a[2];
            a[3] = -a[3];
            p.bones.put(m, a);
        }
        return p;
    }
}
