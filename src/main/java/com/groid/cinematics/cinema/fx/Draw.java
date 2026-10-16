package com.groid.cinematics.cinema.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Shapes for scene effects, in world coordinates (drawn camera-relative: every call takes the camera's position). */
public final class Draw {
    private Draw() {}

    /** Packs 0..1 r g b a. */
    public static int argb(float a, float r, float g, float b) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | ((int) (Mth.clamp(r, 0, 1) * 255) << 16)
                | ((int) (Mth.clamp(g, 0, 1) * 255) << 8) | (int) (Mth.clamp(b, 0, 1) * 255);
    }

    public static int scale(int argb, float k) {
        int a = (int) (((argb >>> 24) & 255) * Mth.clamp(k, 0, 4));
        return (Math.min(255, a) << 24) | (argb & 0xFFFFFF);
    }

    private static void v(VertexConsumer vc, Matrix4f m, Vec3 p, Vec3 cam, int c) {
        vc.vertex(m, (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z))
                .color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).endVertex();
    }

    private static void vt(VertexConsumer vc, Matrix4f m, Vec3 p, Vec3 cam, int c, float u, float w) {
        vc.vertex(m, (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z))
                .color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).uv(u, w).endVertex();
    }

    /** A quad a b c d (glow), one colour per corner. */
    public static void quad(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) {
        Matrix4f m = pose.last().pose();
        v(vc, m, a, cam, ca);
        v(vc, m, b, cam, cb);
        v(vc, m, c, cam, cc);
        v(vc, m, d, cam, cd);
    }

    /** A textured quad (additive), uv per corner. */
    public static void quadUv(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int col,
                              float u0, float v0, float u1, float v1) {
        Matrix4f m = pose.last().pose();
        vt(vc, m, a, cam, col, u0, v0);
        vt(vc, m, b, cam, col, u1, v0);
        vt(vc, m, c, cam, col, u1, v1);
        vt(vc, m, d, cam, col, u0, v1);
    }

    /** A camera-facing textured square of half-size {@code r} at {@code p}, turned {@code spin} radians in the view plane. */
    public static void billboard(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 p, float r, float spin, int col) {
        Quaternionf rot = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        Vector3f[] corners = {new Vector3f(-1, -1, 0), new Vector3f(1, -1, 0), new Vector3f(1, 1, 0), new Vector3f(-1, 1, 0)};
        float cs = Mth.cos(spin), sn = Mth.sin(spin);
        Vec3[] w = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            Vector3f c = corners[i];
            Vector3f q = new Vector3f(c.x() * cs - c.y() * sn, c.x() * sn + c.y() * cs, 0).mul(r);
            rot.transform(q);
            w[i] = p.add(q.x(), q.y(), q.z());
        }
        quadUv(vc, pose, cam, w[0], w[1], w[2], w[3], col, 0, 1, 1, 0);
    }

    /** A flat ring on the ground at {@code y}: inner radius coloured {@code ci}, outer {@code co}. */
    public static void ring(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 center, double rIn, double rOut, int segments, int ci, int co) {
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2 * i / segments, a1 = Math.PI * 2 * (i + 1) / segments;
            Vec3 i0 = center.add(Math.cos(a0) * rIn, 0, Math.sin(a0) * rIn);
            Vec3 i1 = center.add(Math.cos(a1) * rIn, 0, Math.sin(a1) * rIn);
            Vec3 o1 = center.add(Math.cos(a1) * rOut, 0, Math.sin(a1) * rOut);
            Vec3 o0 = center.add(Math.cos(a0) * rOut, 0, Math.sin(a0) * rOut);
            quad(vc, pose, cam, i0, i1, o1, o0, ci, ci, co, co);
        }
    }

    /**
     * A textured tube round {@code base}, {@code height} tall, radius {@code r0} at the bottom and {@code r1} at the top, the
     * texture wrapped {@code wraps} times round and scrolled up by {@code scroll}; {@code twist} turns the top round.
     */
    public static void tube(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 base, double height, double r0, double r1, int segments,
                            int colBottom, int colTop, float wraps, float vRepeat, float scroll, double twist) {
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2 * i / segments, a1 = Math.PI * 2 * (i + 1) / segments;
            Vec3 b0 = base.add(Math.cos(a0) * r0, 0, Math.sin(a0) * r0);
            Vec3 b1 = base.add(Math.cos(a1) * r0, 0, Math.sin(a1) * r0);
            Vec3 t1 = base.add(Math.cos(a1 + twist) * r1, height, Math.sin(a1 + twist) * r1);
            Vec3 t0 = base.add(Math.cos(a0 + twist) * r1, height, Math.sin(a0 + twist) * r1);
            float u0 = wraps * i / segments, u1 = wraps * (i + 1) / segments;
            vt(vc, m, b0, cam, colBottom, u0, vRepeat + scroll);
            vt(vc, m, b1, cam, colBottom, u1, vRepeat + scroll);
            vt(vc, m, t1, cam, colTop, u1, scroll);
            vt(vc, m, t0, cam, colTop, u0, scroll);
        }
    }

    /** A glowing strip along the ground from {@code a} to {@code b}, {@code width} wide, colour fading to its edges. */
    public static void strip(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int core, int edge) {
        Vec3 d = b.subtract(a);
        Vec3 side = new Vec3(-d.z, 0, d.x);
        if (side.lengthSqr() < 1e-8) return;
        side = side.normalize().scale(width / 2);
        // two halves: edge, core, core, edge
        quad(vc, pose, cam, a.add(side), b.add(side), b, a, edge, edge, core, core);
        quad(vc, pose, cam, a, b, b.subtract(side), a.subtract(side), core, core, edge, edge);
    }
}
