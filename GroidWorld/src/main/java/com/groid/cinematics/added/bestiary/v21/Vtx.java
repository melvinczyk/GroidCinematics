/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 *  org.joml.Vector4f
 */
package com.groid.cinematics.added.bestiary.v21;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class Vtx {
    private final VertexConsumer buf;
    private float x;
    private float y;
    private float z;
    private boolean color;
    private boolean uv;
    private boolean overlay;
    private boolean light;
    private boolean normal;
    private int r;
    private int g;
    private int b;
    private int a;
    private int ov;
    private int li;
    private float u;
    private float v;
    private float nx;
    private float ny;
    private float nz;

    private Vtx(VertexConsumer buf) {
        this.buf = buf;
    }

    public static Vtx of(VertexConsumer buf) {
        return new Vtx(buf);
    }

    public Vtx addVertex(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vtx addVertex(Matrix4f m, float x, float y, float z) {
        Vector4f p = m.transform(new Vector4f(x, y, z, 1.0f));
        return this.addVertex(p.x(), p.y(), p.z());
    }

    public Vtx addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return this.addVertex(pose.pose(), x, y, z);
    }

    public Vtx addVertex(PoseStack.Pose pose, Vector3f p) {
        return this.addVertex(pose.pose(), p.x(), p.y(), p.z());
    }

    public Vtx setColor(int r, int g, int b, int a) {
        this.color = true;
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        return this;
    }

    public Vtx setColor(float r, float g, float b, float a) {
        return this.setColor((int)(r * 255.0f), (int)(g * 255.0f), (int)(b * 255.0f), (int)(a * 255.0f));
    }

    public Vtx setColor(int argb) {
        return this.setColor(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24);
    }

    public Vtx setUv(float u, float v) {
        this.uv = true;
        this.u = u;
        this.v = v;
        return this;
    }

    public Vtx setOverlay(int overlay) {
        this.overlay = true;
        this.ov = overlay;
        return this;
    }

    public Vtx setUv1(int u, int v) {
        return this.setOverlay(u & 0xFFFF | v << 16);
    }

    public Vtx setLight(int light) {
        this.light = true;
        this.li = light;
        return this;
    }

    public Vtx setUv2(int u, int v) {
        return this.setLight(u & 0xFFFF | v << 16);
    }

    public Vtx setNormal(float x, float y, float z) {
        this.normal = true;
        this.nx = x;
        this.ny = y;
        this.nz = z;
        return this;
    }

    public Vtx setNormal(PoseStack.Pose pose, float x, float y, float z) {
        Vector3f n = pose.normal().transform(new Vector3f(x, y, z));
        return this.setNormal(n.x(), n.y(), n.z());
    }

    public void end() {
        VertexConsumer c = this.buf.vertex((double)this.x, (double)this.y, (double)this.z);
        if (this.color) {
            c = c.color(this.r, this.g, this.b, this.a);
        }
        if (this.uv) {
            c = c.uv(this.u, this.v);
        }
        if (this.overlay) {
            c = c.overlayCoords(this.ov);
        }
        if (this.light) {
            c = c.uv2(this.li);
        }
        if (this.normal) {
            c = c.normal(this.nx, this.ny, this.nz);
        }
        c.endVertex();
    }
}

