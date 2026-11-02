package com.groid.cinematics.added.asterion.physics;

import java.util.function.BooleanSupplier;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class RigidBodyDynamics {
    private RigidBodyDynamics() {
    }

    public static void rotate(Quaternionf orientation, double x, double y, double z, double dt) {
        double speed = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(speed) || !Double.isFinite(dt) || dt <= 0.0 || speed < 1.0E-10) {
            return;
        }
        double halfAngle = speed * dt * 0.5;
        double scale = Math.sin(halfAngle) / speed;
        float qx = (float)(x * scale);
        float qy = (float)(y * scale);
        float qz = (float)(z * scale);
        float qw = (float)Math.cos(halfAngle);
        float ox = orientation.x;
        float oy = orientation.y;
        float oz = orientation.z;
        float ow = orientation.w;
        orientation.set(qw * ox + qx * ow + qy * oz - qz * oy, qw * oy - qx * oz + qy * ow + qz * ox, qw * oz + qx * oy - qy * ox + qz * ow, qw * ow - qx * ox - qy * oy - qz * oz).normalize();
    }

    public static double clampRotation(Quaternionf orientation, Quaternionf previous, BooleanSupplier clear) {
        Quaternionf desired = new Quaternionf((Quaternionfc)orientation);
        orientation.set((Quaternionfc)previous);
        if (!clear.getAsBoolean()) {
            return 0.0;
        }
        double low = 0.0;
        double high = 1.0;
        for (int i = 0; i < 6; ++i) {
            double middle = (low + high) * 0.5;
            orientation.set((Quaternionfc)previous).slerp((Quaternionfc)desired, (float)middle).normalize();
            if (clear.getAsBoolean()) {
                low = middle;
                continue;
            }
            high = middle;
        }
        orientation.set((Quaternionfc)previous).slerp((Quaternionfc)desired, (float)low).normalize();
        return low;
    }

    public static Vec3 reflect(Vec3 velocity, Vec3 normal, double restitution, double friction) {
        double closing = velocity.dot(normal);
        if (closing >= 0.0) {
            return velocity;
        }
        Vec3 tangent = velocity.subtract(normal.scale(closing));
        double tangentialSpeed = tangent.length();
        double bounce = -closing * MathCompat.clamp(restitution, 0.0, 1.0);
        double loss = Math.min(tangentialSpeed, Math.max(0.0, friction) * (1.0 + MathCompat.clamp(restitution, 0.0, 1.0)) * -closing);
        return (tangentialSpeed > 1.0E-10 ? tangent.scale(1.0 - loss / tangentialSpeed) : Vec3.ZERO).add(normal.scale(bounce));
    }

    public static Vec3 momentumCorrection(Vec3[] velocities, double[] masses, Vec3 parentVelocity) {
        Vec3 momentum = Vec3.ZERO;
        double total = 0.0;
        for (int i = 0; i < velocities.length; ++i) {
            total += masses[i];
            momentum = momentum.add(velocities[i].subtract(parentVelocity).scale(masses[i]));
        }
        return total > 1.0E-10 ? momentum.scale(1.0 / total) : Vec3.ZERO;
    }

    public static double impactDamage(double normalSpeed, double threshold) {
        double ratio = Math.max(0.0, normalSpeed) / Math.max(0.05, threshold);
        return ratio < 0.18 ? 0.0 : Math.min(1.5, ratio * ratio * 0.35);
    }
}

