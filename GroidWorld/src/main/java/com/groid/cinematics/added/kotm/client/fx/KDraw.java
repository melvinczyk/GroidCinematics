package com.groid.cinematics.added.kotm.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * GROID: drawing for the KOTM attack kit: full-bright, additive (the eyes render type: colour adds to the frame, so a colour scaled down fades it) and
 * the textured shapes the effects are built from: tubes, spheres, rings, billboards, flat quads. Coordinates are relative to the pose.
 */
public final class KDraw {
    private KDraw() {}

    public static RenderType glow(ResourceLocation tex) {
        return RenderType.eyes(tex);
    }

    public static RenderType solidTranslucent(ResourceLocation tex) {
        return RenderType.entityTranslucent(tex);
    }

    /** The camera relative to an entity's drawn position. */
    public static Vec3 camRel(Entity e, float pt) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return cam.subtract(Mth.lerp(pt, e.xo, e.getX()), Mth.lerp(pt, e.yo, e.getY()), Mth.lerp(pt, e.zo, e.getZ()));
    }

    /** A vertex; {@code a} scales the colour (additive drawing has no alpha). */
    public static void v(VertexConsumer c, Matrix4f m, Matrix3f n, double x, double y, double z, float u, float w, float r, float g, float b, float a) {
        c.vertex(m, (float) x, (float) y, (float) z).color(r * a, g * a, b * a, a).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 1, 0).endVertex();
    }

    /** A vertex for a translucent (not additive) layer: alpha is alpha. */
    public static void vt(VertexConsumer c, Matrix4f m, Matrix3f n, double x, double y, double z, float u, float w, float r, float g, float b, float a, int light) {
        c.vertex(m, (float) x, (float) y, (float) z).color(r, g, b, a).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
    }

    /** A quad seen from both sides. */
    public static void quad(VertexConsumer c, PoseStack.Pose p, Vec3 a, Vec3 b, Vec3 cc, Vec3 d, float u0, float v0, float u1, float v1, float[] col) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        v(c, m, n, a.x, a.y, a.z, u0, v0, col[0], col[1], col[2], col[3]);
        v(c, m, n, b.x, b.y, b.z, u0, v1, col[0], col[1], col[2], col[3]);
        v(c, m, n, cc.x, cc.y, cc.z, u1, v1, col[0], col[1], col[2], col[3]);
        v(c, m, n, d.x, d.y, d.z, u1, v0, col[0], col[1], col[2], col[3]);
        v(c, m, n, d.x, d.y, d.z, u1, v0, col[0], col[1], col[2], col[3]);
        v(c, m, n, cc.x, cc.y, cc.z, u1, v1, col[0], col[1], col[2], col[3]);
        v(c, m, n, b.x, b.y, b.z, u0, v1, col[0], col[1], col[2], col[3]);
        v(c, m, n, a.x, a.y, a.z, u0, v0, col[0], col[1], col[2], col[3]);
    }

    public static float[] col(int rgb, float a) {
        return new float[]{((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, Mth.clamp(a, 0, 1)};
    }

    public static float[] white(float a) {
        return new float[]{1, 1, 1, Mth.clamp(a, 0, 1)};
    }

    /**
     * A tube along +z from 0 to {@code len}, {@code sides} faces, radius {@code r0} at the start and {@code r1} at the end, the texture wrapped round it
     * once a face and running along it from {@code v0} to {@code v1} (scroll v0 for flow), colour {@code aStart} at the start to {@code aEnd} at the end.
     */
    public static void tube(VertexConsumer c, PoseStack.Pose p, int sides, double len, double r0, double r1, float v0, float v1, float[] col, float aStart, float aEnd) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        for (int j = 0; j < sides; j++) {
            double a0 = Math.PI * 2 * j / sides, a1 = Math.PI * 2 * (j + 1) / sides;
            double x0 = Math.cos(a0), y0 = Math.sin(a0), x1 = Math.cos(a1), y1 = Math.sin(a1);
            v(c, m, n, x0 * r0, y0 * r0, 0, j, v0, col[0], col[1], col[2], col[3] * aStart);
            v(c, m, n, x0 * r1, y0 * r1, len, j, v1, col[0], col[1], col[2], col[3] * aEnd);
            v(c, m, n, x1 * r1, y1 * r1, len, j + 1, v1, col[0], col[1], col[2], col[3] * aEnd);
            v(c, m, n, x1 * r0, y1 * r0, 0, j + 1, v0, col[0], col[1], col[2], col[3] * aStart);
        }
    }

    /** A sphere of radius {@code r} about the origin, the texture wrapped {@code uRep} times round it (turn it with uOff). */
    public static void sphere(VertexConsumer c, PoseStack.Pose p, double r, int slices, int stacks, float uRep, float uOff, float[] col) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        for (int i = 0; i < stacks; i++) {
            double t0 = Math.PI * i / stacks, t1 = Math.PI * (i + 1) / stacks;
            for (int j = 0; j < slices; j++) {
                double f0 = Math.PI * 2 * j / slices, f1 = Math.PI * 2 * (j + 1) / slices;
                float u0 = uOff + uRep * j / slices, u1 = uOff + uRep * (j + 1) / slices, w0 = (float) i / stacks, w1 = (float) (i + 1) / stacks;
                double[][] q = {pt(r, t0, f0), pt(r, t1, f0), pt(r, t1, f1), pt(r, t0, f1)};
                float[][] uv = {{u0, w0}, {u0, w1}, {u1, w1}, {u1, w0}};
                for (int k = 0; k < 4; k++) v(c, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
                for (int k = 3; k >= 0; k--) v(c, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
            }
        }
    }

    private static double[] pt(double r, double t, double f) {
        return new double[]{r * Math.sin(t) * Math.cos(f), r * Math.cos(t), r * Math.sin(t) * Math.sin(f)};
    }

    /** A flat ring on the ground plane from {@code r0} to {@code r1}, the texture's u round it ({@code uRep} times), v across. */
    public static void annulus(VertexConsumer c, PoseStack.Pose p, double r0, double r1, int segs, float uRep, float[] col, float aIn, float aOut) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        for (int j = 0; j < segs; j++) {
            double a0 = Math.PI * 2 * j / segs, a1 = Math.PI * 2 * (j + 1) / segs;
            float u0 = uRep * j / segs, u1 = uRep * (j + 1) / segs;
            double c0 = Math.cos(a0), s0 = Math.sin(a0), c1 = Math.cos(a1), s1 = Math.sin(a1);
            v(c, m, n, c0 * r0, 0, s0 * r0, u0, 0, col[0], col[1], col[2], col[3] * aIn);
            v(c, m, n, c0 * r1, 0, s0 * r1, u0, 1, col[0], col[1], col[2], col[3] * aOut);
            v(c, m, n, c1 * r1, 0, s1 * r1, u1, 1, col[0], col[1], col[2], col[3] * aOut);
            v(c, m, n, c1 * r0, 0, s1 * r0, u1, 0, col[0], col[1], col[2], col[3] * aIn);
            v(c, m, n, c1 * r0, 0, s1 * r0, u1, 0, col[0], col[1], col[2], col[3] * aIn);
            v(c, m, n, c1 * r1, 0, s1 * r1, u1, 1, col[0], col[1], col[2], col[3] * aOut);
            v(c, m, n, c0 * r1, 0, s0 * r1, u0, 1, col[0], col[1], col[2], col[3] * aOut);
            v(c, m, n, c0 * r0, 0, s0 * r0, u0, 0, col[0], col[1], col[2], col[3] * aIn);
        }
    }

    /** A standing band round the y axis at radius {@code r}, {@code h} tall, v from the ground (1) up (0). */
    public static void band(VertexConsumer c, PoseStack.Pose p, double r, double rTop, double h, int segs, float uRep, float[] col) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        for (int j = 0; j < segs; j++) {
            double a0 = Math.PI * 2 * j / segs, a1 = Math.PI * 2 * (j + 1) / segs;
            float u0 = uRep * j / segs, u1 = uRep * (j + 1) / segs;
            double c0 = Math.cos(a0), s0 = Math.sin(a0), c1 = Math.cos(a1), s1 = Math.sin(a1);
            double[][] q = {{c0 * r, 0, s0 * r}, {c0 * rTop, h, s0 * rTop}, {c1 * rTop, h, s1 * rTop}, {c1 * r, 0, s1 * r}};
            float[][] uv = {{u0, 1}, {u0, 0}, {u1, 0}, {u1, 1}};
            for (int k = 0; k < 4; k++) v(c, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
            for (int k = 3; k >= 0; k--) v(c, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
        }
    }

    /** A camera-facing square sprite of side {@code size} at {@code at}, turned {@code rot} radians. */
    public static void billboard(VertexConsumer c, PoseStack.Pose p, Vec3 at, Vec3 camRel, double size, double rot, float[] col) {
        Vec3 toCam = camRel.subtract(at).normalize();
        Vec3 right = new Vec3(0, 1, 0).cross(toCam);
        if (right.lengthSqr() < 1e-9) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = toCam.cross(right);
        double h = size * 0.5, cs = Math.cos(rot), sn = Math.sin(rot);
        Vec3 r = right.scale(cs).add(up.scale(sn)).scale(h), u = up.scale(cs).subtract(right.scale(sn)).scale(h);
        quad(c, p, at.subtract(r).add(u), at.subtract(r).subtract(u), at.add(r).subtract(u), at.add(r).add(u), 0, 0, 1, 1, col);
    }

    /** A flat square on the ground of side {@code size}, turned {@code rot} radians. */
    public static void flat(VertexConsumer c, PoseStack.Pose p, double size, double rot, float[] col) {
        double h = size * 0.5, cs = Math.cos(rot) * h, sn = Math.sin(rot) * h;
        quad(c, p, new Vec3(-cs + sn, 0, -sn - cs), new Vec3(-cs - sn, 0, -sn + cs), new Vec3(cs - sn, 0, sn + cs), new Vec3(cs + sn, 0, sn - cs), 0, 0, 1, 1, col);
    }
}
