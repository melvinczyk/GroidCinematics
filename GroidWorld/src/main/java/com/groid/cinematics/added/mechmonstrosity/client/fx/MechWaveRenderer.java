package com.groid.cinematics.added.mechmonstrosity.client.fx;

import com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** GROID: an energy ring on the ground: a wall of blue light that stands on the ring, bright at its foot, and a flat glowing band behind its leading edge. */
public class MechWaveRenderer extends EntityRenderer<MechWaveEntity> {
    private static final int SEGS = 72;

    public MechWaveRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    public ResourceLocation getTextureLocation(MechWaveEntity e) { return FxDraw.WAVE; }

    public boolean shouldRender(MechWaveEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

    public void render(MechWaveEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        float prog = Mth.clamp((e.tickCount + pt) / Math.max(1, e.life()), 0, 1);
        float eased = 1f - (1f - prog) * (1f - prog) * (1f - prog);
        float r = e.shrinks() ? e.maxRadius() * (1f - prog) : e.maxRadius() * eased;
        if (r < 0.2f) return;
        float a = e.shrinks() ? 0.35f + 0.65f * prog : 1f - prog * prog;
        float h = 1.2f + r * 0.05f;
        VertexConsumer c = FxDraw.buf(buffers, FxDraw.WAVE);
        PoseStack.Pose p = pose.last();
        float band = Math.min(r, 3.4f + r * 0.12f);
        for (int i = 0; i < SEGS; i++) {
            double a0 = i * Math.PI * 2 / SEGS, a1 = (i + 1) * Math.PI * 2 / SEGS;
            float u0 = i * 6f / SEGS, u1 = (i + 1) * 6f / SEGS;
            Vec3 o0 = new Vec3(Math.cos(a0) * r, 0.03, Math.sin(a0) * r), o1 = new Vec3(Math.cos(a1) * r, 0.03, Math.sin(a1) * r);
            Vec3 t0 = o0.add(0, h, 0), t1 = o1.add(0, h, 0);
            float[] col = FxDraw.rgba(0.6f, 0.9f, 1f, a);
            FxDraw.quad(c, p, o0, t0, t1, o1, u0, 0, u1, 1, col);                    // the wall (V 0 at the foot = bright)
            Vec3 i0 = new Vec3(Math.cos(a0) * (r - band), 0.04, Math.sin(a0) * (r - band)), i1 = new Vec3(Math.cos(a1) * (r - band), 0.04, Math.sin(a1) * (r - band));
            FxDraw.quad(c, p, o0.add(0, 0.01, 0), i0, i1, o1.add(0, 0.01, 0), u0, 0, u1, 1, FxDraw.rgba(0.5f, 0.85f, 1f, a * 0.85f));    // the flat band (V 0 at the edge)
        }
    }
}
