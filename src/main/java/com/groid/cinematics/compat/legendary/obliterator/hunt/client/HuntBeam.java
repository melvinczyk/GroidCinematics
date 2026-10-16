package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The beam of the Freed cutscene's analysis (ObliteratorFreedScript.renderAnalysis), made for a mob: the same sheets of green light, a wide faint one
 * and a bright core, clear at the source and brightest where it lands, and the same rings spreading from the feet of what it lands on. Two crossed
 * sheets instead of the cutscene's one, because a mob's beam is seen from every side.
 */
final class HuntBeam {
    private static final int GREEN = 0x4CFF6A, PALE = 0xE6FFEA;

    private HuntBeam() {}

    private static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /** {@code from} to {@code to} at {@code strength} 0 to 1; {@code cam} is the origin of the pose's space. {@code rings}: spread rings under the end, {@code drop} below it. */
    static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 cam, Vec3 from, Vec3 to, float strength, boolean rings, double drop, float time) {
        if (strength <= 0.01F) return;
        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1e-4) return;
        dir = dir.normalize();
        Vec3 a1 = dir.cross(new Vec3(0, 1, 0));
        if (a1.lengthSqr() < 1e-4) a1 = new Vec3(1, 0, 0);
        a1 = a1.normalize();
        Vec3 a2 = dir.cross(a1).normalize();
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double w0 = 0.35 + 0.1 * Mth.sin(time * 0.3F), w1 = 0.3;   // the cutscene's, scaled down to a mob's size
        int top = col(GREEN, 0F), foot = col(GREEN, 0.5F * strength), core = col(PALE, 0.55F * strength);
        for (Vec3 across : new Vec3[]{a1, a2}) {
            Draw.quad(g, pose, cam, from.subtract(across.scale(w0 * 3)), from.add(across.scale(w0 * 3)), to.add(across.scale(w1)), to.subtract(across.scale(w1)), top, top, foot, foot);
            Draw.quad(g, pose, cam, from.subtract(across.scale(w0)), from.add(across.scale(w0)), to.add(across.scale(w1 * 0.3)), to.subtract(across.scale(w1 * 0.3)), top, top, core, core);
        }
        if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(CineRenderTypes.glow());
        if (!rings) return;
        Vec3 feet = to.add(0, -drop + 0.06, 0);
        for (int i = 0; i < 3; i++) {
            float age = (time + i * 22) % 66F / 66F;
            ring(pose, buffers, cam, feet, 0.6 + 4.5 * age, 0.25 + 0.2 * age, 0.8F * strength * (1F - age));
        }
    }

    /** A shock ring flat on the floor round {@code c}: {@code r} out, {@code w} thick. */
    private static void ring(PoseStack pose, MultiBufferSource buffers, Vec3 cam, Vec3 c, double r, double w, float alpha) {
        if (alpha <= 0.01F || r < 0.2) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int none = col(GREEN, 0), hot = col(PALE, alpha), mid = col(GREEN, 0.5F * alpha);
        int seg = 64;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            Vec3 i0 = c.add(Math.cos(a0) * (r - w), 0, Math.sin(a0) * (r - w)), i1 = c.add(Math.cos(a1) * (r - w), 0, Math.sin(a1) * (r - w));
            Vec3 o0 = c.add(Math.cos(a0) * r, 0, Math.sin(a0) * r), o1 = c.add(Math.cos(a1) * r, 0, Math.sin(a1) * r);
            Vec3 e0 = c.add(Math.cos(a0) * (r + w * 0.4), 0, Math.sin(a0) * (r + w * 0.4)), e1 = c.add(Math.cos(a1) * (r + w * 0.4), 0, Math.sin(a1) * (r + w * 0.4));
            Draw.quad(g, pose, cam, i0, i1, o1, o0, none, none, hot, hot);
            Draw.quad(g, pose, cam, o0, o1, e1, e0, hot, hot, none, none);
            Draw.quad(g, pose, cam, i0, i1, o1, o0, mid, mid, mid, mid);
        }
        if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(CineRenderTypes.glow());
    }
}
