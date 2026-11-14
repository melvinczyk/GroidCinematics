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

}

