package com.groid.cinematics.added.mechmonstrosity.client.fx;

import com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** GROID: a bolt of blue lightning: a jagged, flickering line (re-rolled every other tick) with a hot core, a wide halo, forks and a flare at each end. */
public class MechArcRenderer extends EntityRenderer<MechArcEntity> {
    public MechArcRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    public ResourceLocation getTextureLocation(MechArcEntity e) { return FxDraw.BOLT; }

    public boolean shouldRender(MechArcEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

    public void render(MechArcEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 to = e.end().subtract(e.position());
        double len = to.length();
        if (len < 0.2) return;
        float age = e.tickCount + pt;
        float fade = 1f - (float) Math.pow(Mth.clamp(age / Math.max(1, e.life()), 0, 1), 2);
        Vec3 cam = FxDraw.camRel(e, pt);
        PoseStack.Pose p = pose.last();
        VertexConsumer bolt = FxDraw.buf(buffers, FxDraw.BOLT);
        Random rng = new Random(e.getId() * 104729L + e.tickCount / 2);
        Vec3 dir = to.scale(1 / len);
        Vec3 s1 = dir.cross(new Vec3(0, 1, 0));
        if (s1.lengthSqr() < 1e-6) s1 = new Vec3(1, 0, 0);
        s1 = s1.normalize();
        Vec3 s2 = dir.cross(s1).normalize();
        int segs = Math.max(4, (int) (len / 1.2));
        double amp = Math.min(1.4, 0.25 + len * 0.045) * (e.width() > 0.6 ? 1.6 : 1);
        Vec3[] pts = new Vec3[segs + 1];
        for (int i = 0; i <= segs; i++) {
            double k = i / (double) segs, edge = Math.sin(k * Math.PI);
            Vec3 off = s1.scale((rng.nextDouble() - 0.5) * 2 * amp * edge).add(s2.scale((rng.nextDouble() - 0.5) * 2 * amp * edge));
            pts[i] = to.scale(k).add(off);
        }
        float w = e.width();
        for (int i = 0; i < segs; i++) {
            FxDraw.strip(bolt, p, pts[i], pts[i + 1], cam, w * 2.6, 0, 1, FxDraw.rgba(0.4f, 0.75f, 1f, 0.4f * fade));
            FxDraw.strip(bolt, p, pts[i], pts[i + 1], cam, w * 1.2, 0, 1, FxDraw.rgba(0.7f, 0.92f, 1f, 0.9f * fade));
            FxDraw.strip(bolt, p, pts[i], pts[i + 1], cam, w * 0.45, 0, 1, FxDraw.rgba(1f, 1f, 1f, fade));
        }
        for (int f = 0; f < 2 && segs > 3; f++) {                                  // forks
            int at = 1 + rng.nextInt(segs - 2);
            Vec3 prev = pts[at];
            Vec3 d = dir.add(s1.scale(rng.nextGaussian() * 0.9)).add(s2.scale(rng.nextGaussian() * 0.9)).normalize();
            for (int k = 0; k < 3; k++) {
                Vec3 nxt = prev.add(d.scale(0.8 + rng.nextDouble() * 1.4)).add(s1.scale((rng.nextDouble() - 0.5) * 0.9));
                FxDraw.strip(bolt, p, prev, nxt, cam, w * 0.6, 0, 1, FxDraw.rgba(0.75f, 0.93f, 1f, 0.8f * fade));
                prev = nxt;
            }
        }
        VertexConsumer fl = FxDraw.buf(buffers, FxDraw.FLARE);
        FxDraw.billboard(fl, p, Vec3.ZERO, cam, 1.2 + w * 5, age, FxDraw.rgba(0.8f, 0.95f, 1f, fade));
        FxDraw.billboard(fl, p, to, cam, 1.6 + w * 7, -age, FxDraw.rgba(1f, 1f, 1f, fade));
    }
}
