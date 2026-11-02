package com.groid.cinematics.added.asterion.physics;

import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Quaternionf;
import org.joml.Vector3fc;

public final class SwordAttackMotion {
    private SwordAttackMotion() {
    }

    public static double angle(double aim, int side, double progress) {
        double t = MathCompat.clamp(progress, 0.0, 1.0);
        t = t * t * (3.0 - 2.0 * t);
        return aim + (double)side * (t - 0.5) * Math.PI / 2.0;
    }

    public static Vec3 point(Vec3 origin, double aim, double radius, int side, double progress) {
        double a = SwordAttackMotion.angle(aim, side, progress);
        return origin.add(Math.cos(a) * radius, 1.3, Math.sin(a) * radius);
    }

    public static Quaternionf sweepRotation(double angle, int side) {
        Vec3 radial = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
        Vec3 travel = new Vec3(-Math.sin(angle) * (double)side, 0.0, Math.cos(angle) * (double)side);
        return SwordAttackMotion.basis(radial.cross(travel).normalize(), radial);
    }

    public static Quaternionf flightRotation(Vec3 direction) {
        Vec3 up;
        Vec3 edge;
        Vec3 blade = direction.normalize();
        if (blade.lengthSqr() < 1.0E-9) {
            blade = new Vec3(0.0, 0.0, 1.0);
        }
        if ((edge = (up = new Vec3(0.0, 1.0, 0.0)).subtract(blade.scale(up.dot(blade)))).lengthSqr() < 1.0E-6) {
            edge = new Vec3(1.0, 0.0, 0.0);
        }
        return SwordAttackMotion.basis(blade.cross(edge.normalize()).normalize(), blade);
    }

    private static Quaternionf basis(Vec3 x, Vec3 y) {
        Vec3 z = x.cross(y).normalize();
        return new Quaternionf().setFromNormalized((Matrix3fc)new Matrix3f().setColumn(0, (Vector3fc)x.toVector3f()).setColumn(1, (Vector3fc)y.toVector3f()).setColumn(2, (Vector3fc)z.toVector3f())).normalize();
    }
}

