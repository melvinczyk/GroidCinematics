package com.groid.cinematics.added.asterion.physics;

import net.minecraft.world.phys.Vec3;

public final class ChainContact {
    private ChainContact() {
    }

    public static Response resolve(Vec3 body, Vec3 link, Vec3 tangent, Vec3 velocity, double radius) {
        Vec3 normal;
        Vec3 delta = body.subtract(link);
        if (delta.lengthSqr() >= radius * radius) {
            return null;
        }
        Vec3 lateral = delta.multiply(1.0, 0.0, 1.0);
        double distance = lateral.length();
        if (distance > 1.0E-5) {
            normal = lateral.scale(1.0 / distance);
        } else {
            normal = velocity.multiply(-1.0, 0.0, -1.0);
            if (normal.lengthSqr() < 1.0E-6) {
                normal = new Vec3(tangent.z, 0.0, -tangent.x);
            }
            if (normal.lengthSqr() < 1.0E-6) {
                normal = new Vec3(1.0, 0.0, 0.0);
            }
            normal = normal.normalize();
        }
        double target = Math.sqrt(Math.max(0.0, radius * radius - delta.y * delta.y));
        double penetration = Math.max(0.0, target - distance);
        Vec3 correction = normal.scale(Math.min(0.3, penetration + 0.003));
        double into = velocity.dot(normal);
        Vec3 resisted = into < 0.0 ? velocity.subtract(normal.scale(into)) : velocity;
        return new Response(correction, new Vec3(resisted.x * 0.65, resisted.y, resisted.z * 0.65));
    }

    public record Response(Vec3 correction, Vec3 velocity) {
    }
}

