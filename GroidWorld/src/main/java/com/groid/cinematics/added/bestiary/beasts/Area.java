/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Telegraph;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.PacketDistributor;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public record Area(int shape, Vec3 at, float yaw, float a, float b) {
    public static final int CIRCLE = 0;
    public static final int RING = 1;
    public static final int LINE = 2;
    public static final int CONE = 3;

    public static Area circle(Vec3 at, float r) {
        return new Area(0, at, 0.0f, r, 0.0f);
    }

    public static Area ring(Vec3 at, float inner, float outer) {
        return new Area(1, at, 0.0f, inner, outer);
    }

    public static Area line(Vec3 from, float yaw, float length, float width) {
        return new Area(2, from, yaw, length, width);
    }

    public static Area cone(Vec3 from, float yaw, float radius, float halfAngle) {
        return new Area(3, from, yaw, radius, halfAngle);
    }

    public boolean contains(Entity e) {
        return this.contains(e.position()) || this.contains(e.position().add((double)(e.getBbWidth() / 2.0f), 0.0, 0.0)) || this.contains(e.position().add((double)(-e.getBbWidth() / 2.0f), 0.0, 0.0)) || this.contains(e.position().add(0.0, 0.0, (double)(e.getBbWidth() / 2.0f))) || this.contains(e.position().add(0.0, 0.0, (double)(-e.getBbWidth() / 2.0f)));
    }

    public boolean contains(Vec3 p) {
        if (Math.abs(p.y - this.at.y) > 3.5) {
            return false;
        }
        double dx = p.x - this.at.x;
        double dz = p.z - this.at.z;
        double yawR = Math.toRadians(this.yaw);
        double fx = -Math.sin(yawR);
        double fz = Math.cos(yawR);
        return switch (this.shape) {
            case 0 -> {
                if (dx * dx + dz * dz <= (double)(this.a * this.a)) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                double d = dx * dx + dz * dz;
                if (d >= (double)(this.a * this.a) && d <= (double)(this.b * this.b)) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                double f = dx * fx + dz * fz;
                double s = Math.abs(dx * fz - dz * fx);
                if (f >= -0.5 && f <= (double)this.a && s <= (double)(this.b / 2.0f) + 0.3) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= (double)this.a && (d < 0.8 || (dx * fx + dz * fz) / d >= Math.cos(this.b))) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    public static void shake(ServerLevel level, Vec3 at, float power, float radius, int ticks) {
        PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, radius + 4.0f, new Telegraph(-2, at.x, at.y, at.z, 0.0f, power, radius, ticks, 0), new CustomPacketPayload[0]);
    }

    public static void clear(ServerLevel level, Vec3 at, float r) {
        PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, 96.0, new Telegraph(-1, at.x, at.y, at.z, 0.0f, r, 0.0f, 0, 0), new CustomPacketPayload[0]);
    }

    public void show(ServerLevel level, int ticks, int colour) {
    }
}

