/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class FxDraw {
    private final VertexConsumer vc;
    private final Matrix4f m;
    private final Vec3 origin;
    private final Vec3 cam;
    private final Vector3f left;
    private final Vector3f up;

    public FxDraw(VertexConsumer vc, Matrix4f m, Vec3 origin, Vec3 cam, Vector3f left, Vector3f up) {
        this.vc = vc;
        this.m = m;
        this.origin = origin;
        this.cam = cam;
        this.left = left;
        this.up = up;
    }

    public Vec3 cam() {
        return this.cam;
    }

    private void v(double x, double y, double z, float[] c, float a) {
        Vtx.of(this.vc).addVertex(this.m, (float)(x - this.origin.x), (float)(y - this.origin.y), (float)(z - this.origin.z)).setColor(c[0], c[1], c[2], FxDraw.clamp(a)).end();
    }

    private static float clamp(float a) {
        return a < 0.0f ? 0.0f : Math.min(a, 1.0f);
    }

    public void ribbon(Vec3 a, Vec3 b, float width, float[] c, float alpha) {
        this.ribbon(a, b, width, width, c, alpha, alpha);
    }

    public void ribbon(Vec3 a, Vec3 b, float wa, float wb, float[] c, float alphaA, float alphaB) {
        if (alphaA <= 0.002f && alphaB <= 0.002f) {
            return;
        }
        double dy = b.y - a.y;
        double mz = (a.z + b.z) * 0.5 - this.cam.z;
        double dz = b.z - a.z;
        double my = (a.y + b.y) * 0.5 - this.cam.y;
        double sx = dy * mz - dz * my;
        double mx = (a.x + b.x) * 0.5 - this.cam.x;
        double dx = b.x - a.x;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (l < 1.0E-9) {
            return;
        }
        double ha = (double)wa * 0.5;
        double hb = (double)wb * 0.5;
        this.v(a.x + (sx /= l) * ha, a.y + (sy /= l) * ha, a.z + (sz /= l) * ha, c, alphaA);
        this.v(a.x - sx * ha, a.y - sy * ha, a.z - sz * ha, c, alphaA);
        this.v(b.x - sx * hb, b.y - sy * hb, b.z - sz * hb, c, alphaB);
        this.v(b.x + sx * hb, b.y + sy * hb, b.z + sz * hb, c, alphaB);
    }

    public void ground(double ax, double ay, double az, double bx, double by, double bz, float width, float[] c, float alpha) {
        if (alpha <= 0.002f) {
            return;
        }
        double dx = bx - ax;
        double dz = bz - az;
        double l = Math.sqrt(dx * dx + dz * dz);
        if (l < 1.0E-9) {
            return;
        }
        double sx = -dz / l * (double)width * 0.5;
        double sz = dx / l * (double)width * 0.5;
        double ex = dx / l * (double)width * 0.25;
        double ez = dz / l * (double)width * 0.25;
        this.v(ax + sx - ex, ay, az + sz - ez, c, alpha);
        this.v(ax - sx - ex, ay, az - sz - ez, c, alpha);
        this.v(bx - sx + ex, by, bz - sz + ez, c, alpha);
        this.v(bx + sx + ex, by, bz + sz + ez, c, alpha);
    }

    public void wall(double ax, double az, double bx, double bz, double y, double h, float[] c, float alpha) {
        if (alpha <= 0.002f) {
            return;
        }
        this.v(ax, y, az, c, alpha);
        this.v(bx, y, bz, c, alpha);
        this.v(bx, y + h, bz, c, 0.0f);
        this.v(ax, y + h, az, c, 0.0f);
    }

    public void spike(Vec3 p, float angle, float len, float width, float[] c, float alpha) {
        float cs = (float)Math.cos(angle);
        float sn = (float)Math.sin(angle);
        float ux = this.left.x * cs + this.up.x * sn;
        float uy = this.left.y * cs + this.up.y * sn;
        float uz = this.left.z * cs + this.up.z * sn;
        float wx = -this.left.x * sn + this.up.x * cs;
        float wy = -this.left.y * sn + this.up.y * cs;
        float wz = -this.left.z * sn + this.up.z * cs;
        float hw = width * 0.5f;
        this.v(p.x + (double)(ux * len), p.y + (double)(uy * len), p.z + (double)(uz * len), c, 0.0f);
        this.v(p.x + (double)(wx * hw), p.y + (double)(wy * hw), p.z + (double)(wz * hw), c, alpha);
        this.v(p.x - (double)(ux * len), p.y - (double)(uy * len), p.z - (double)(uz * len), c, 0.0f);
        this.v(p.x - (double)(wx * hw), p.y - (double)(wy * hw), p.z - (double)(wz * hw), c, alpha);
    }

    public void glow(Vec3 p, float size, float[] c, float alpha, float spin) {
        for (int i = 0; i < 4; ++i) {
            this.spike(p, spin + (float)i * 0.785f, size, size * 1.1f, c, alpha * 0.5f);
        }
    }
}

