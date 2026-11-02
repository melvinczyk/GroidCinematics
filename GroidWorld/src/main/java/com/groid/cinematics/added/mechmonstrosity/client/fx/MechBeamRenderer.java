package com.groid.cinematics.added.mechmonstrosity.client.fx;

import com.groid.cinematics.added.mechmonstrosity.fx.MechBeamEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/**
 * GROID: draws the death laser: while charging a growing, spinning flare at the cannon; while firing a wide blue beam (a scrolling outer glow, a hotter middle and a
 * white core, ribbons turned to the camera plus two crossed planes so it has body from every side), a flare at the muzzle, a glow and ground ring where it lands,
 * and bolts crackling round it. Everything is additive and full-bright.
 */
public class MechBeamRenderer extends EntityRenderer<MechBeamEntity> {
    public MechBeamRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    public ResourceLocation getTextureLocation(MechBeamEntity e) { return FxDraw.BEAM; }

    public boolean shouldRender(MechBeamEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

    public void render(MechBeamEntity e, float yawIgnored, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = e.tickCount + pt;
        Vec3 cam = FxDraw.camRel(e, pt);
        PoseStack.Pose p = pose.last();
        VertexConsumer flare = FxDraw.buf(buffers, FxDraw.FLARE), glow = FxDraw.buf(buffers, FxDraw.GLOW);
        Vec3 origin = Vec3.ZERO;
        if (e.phase() == MechBeamEntity.CHARGING) {
            float k = Mth.clamp(age / 34f, 0, 1);
            double size = 1.0 + 6.5 * k * k + 0.25 * Math.sin(age * 1.7);
            FxDraw.billboard(glow, p, origin, cam, size * 1.9, 0, FxDraw.rgba(0.5f, 0.85f, 1f, 0.55f * k + 0.15f));
            FxDraw.billboard(flare, p, origin, cam, size, age * 0.35, FxDraw.rgba(1, 1, 1, 0.6f + 0.4f * k));
            FxDraw.billboard(flare, p, origin, cam, size * 0.6, -age * 0.5, FxDraw.rgba(0.6f, 0.9f, 1f, 0.9f));
            return;
        }
        float yaw = Mth.rotLerp(pt, e.yawO, e.yaw()), pitch = Mth.lerp(pt, e.pitchO, e.pitch());
        float len = Mth.lerp(pt, e.lenO, e.length());
        Vec3 dir = MechBeamEntity.direction(yaw, pitch);
        Vec3 end = dir.scale(len);
        float t = e.phaseTicks() + pt;
        float grow = e.phase() == MechBeamEntity.FIRING ? Mth.clamp(t / 3f, 0, 1) : Mth.clamp(1f - t / 8f, 0, 1);
        float wf = grow * (1f + 0.07f * Mth.sin(age * 1.9f));
        float a = Mth.clamp(grow * 1.4f, 0, 1);
        VertexConsumer beam = FxDraw.buf(buffers, FxDraw.BEAM);
        float scroll = -age * 0.11f;
        float rep = len / 14f;
        FxDraw.soft(beam, p, dir, len, cam, 2.35 * wf, scroll, rep, FxDraw.rgba(0.45f, 0.8f, 1f, 0.55f * a));
        FxDraw.soft(beam, p, dir, len, cam, 1.45 * wf, scroll * 1.7f, rep, FxDraw.rgba(0.6f, 0.9f, 1f, 0.8f * a));
        FxDraw.soft(beam, p, dir, len, cam, 0.7 * wf, scroll * 2.6f, rep, FxDraw.rgba(1f, 1f, 1f, a));
        Vec3 s1 = dir.cross(new Vec3(0, 1, 0));
        if (s1.lengthSqr() < 1e-6) s1 = new Vec3(1, 0, 0);
        s1 = s1.normalize();
        Vec3 s2 = dir.cross(s1).normalize();
        FxDraw.softSide(beam, p, dir, len, s1.scale(1.7 * wf), scroll * 1.3f, rep, FxDraw.rgba(0.5f, 0.85f, 1f, 0.4f * a));
        FxDraw.softSide(beam, p, dir, len, s2.scale(1.7 * wf), scroll * 1.3f + 0.3f, rep, FxDraw.rgba(0.5f, 0.85f, 1f, 0.4f * a));
        // the cannon's flare and the glow where it lands
        double pulse = 1 + 0.12 * Math.sin(age * 2.3);
        FxDraw.billboard(glow, p, origin, cam, 9 * wf * pulse, 0, FxDraw.rgba(0.5f, 0.85f, 1f, 0.7f * a));
        FxDraw.billboard(flare, p, origin, cam, 6 * wf * pulse, age * 0.4, FxDraw.rgba(1, 1, 1, a));
        FxDraw.billboard(glow, p, end, cam, 11 * wf * pulse, 0, FxDraw.rgba(0.45f, 0.8f, 1f, 0.75f * a));
        FxDraw.billboard(flare, p, end, cam, 7 * wf, -age * 0.3, FxDraw.rgba(1, 1, 1, 0.9f * a));
        FxDraw.flat(flare, p, end.add(0, 0.06, 0), 13 * wf * pulse, FxDraw.rgba(0.5f, 0.85f, 1f, 0.85f * a));
        FxDraw.flat(glow, p, end.add(0, 0.05, 0), 19 * wf, FxDraw.rgba(0.4f, 0.75f, 1f, 0.45f * a));
        // crackling bolts round the beam
        VertexConsumer bolt = FxDraw.buf(buffers, FxDraw.BOLT);
        Random rng = new Random(e.getId() * 7919L + e.tickCount);
        for (int i = 0; i < 9 && len > 4; i++) {
            double s0 = 2 + rng.nextDouble() * (len - 3);
            double ang = rng.nextDouble() * Math.PI * 2, rad = 0.9 + rng.nextDouble() * 1.7;
            Vec3 c0 = dir.scale(s0).add(s1.scale(Math.cos(ang) * rad)).add(s2.scale(Math.sin(ang) * rad));
            Vec3 prev = c0;
            for (int k = 0; k < 3; k++) {
                double ang2 = ang + (rng.nextDouble() - 0.5) * 1.4, rad2 = 1.0 + rng.nextDouble() * 1.9;
                Vec3 nxt = dir.scale(s0 + (k + 1) * (1.0 + rng.nextDouble() * 1.6) * (rng.nextBoolean() ? 1 : -1)).add(s1.scale(Math.cos(ang2) * rad2)).add(s2.scale(Math.sin(ang2) * rad2));
                FxDraw.strip(bolt, p, prev, nxt, cam, 0.16, 0, 1, FxDraw.rgba(0.8f, 0.95f, 1f, 0.9f * a));
                prev = nxt;
            }
        }
    }
}
