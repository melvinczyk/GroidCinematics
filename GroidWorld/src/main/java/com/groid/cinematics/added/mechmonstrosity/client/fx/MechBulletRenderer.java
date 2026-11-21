package com.groid.cinematics.added.mechmonstrosity.client.fx;

import com.groid.cinematics.added.mechmonstrosity.fx.MechBulletEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** GROID: a gatling round: a bright tracer streak trailing behind a hot head, and a muzzle flare where it left the gun on its first ticks. */
public class MechBulletRenderer extends EntityRenderer<MechBulletEntity> {
    public MechBulletRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    public ResourceLocation getTextureLocation(MechBulletEntity e) { return FxDraw.STREAK; }

    public boolean shouldRender(MechBulletEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

    public void render(MechBulletEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 v = e.getDeltaMovement();
        if (v.lengthSqr() < 1e-4) return;
        Vec3 dir = v.normalize();
        Vec3 cam = FxDraw.camRel(e, pt);
        PoseStack.Pose p = pose.last();
        float a = Math.min(1f, (e.tickCount + pt) / 1.5f);
        FxDraw.strip(FxDraw.buf(buffers, FxDraw.STREAK), p, dir.scale(-3.4), Vec3.ZERO, cam, 0.2, 0, 1, FxDraw.rgba(0.55f, 0.88f, 1f, a));
        FxDraw.strip(FxDraw.buf(buffers, FxDraw.STREAK), p, dir.scale(-1.7), Vec3.ZERO, cam, 0.09, 0, 1, FxDraw.rgba(1f, 1f, 1f, a));
        FxDraw.billboard(FxDraw.buf(buffers, FxDraw.GLOW), p, Vec3.ZERO, cam, 0.75, 0, FxDraw.rgba(0.6f, 0.9f, 1f, a));
        if (e.tickCount <= 3) {
            Vec3 spawn = v.scale(-(e.tickCount + pt));
            float f = 1f - (e.tickCount + pt) / 4f;
            FxDraw.billboard(FxDraw.buf(buffers, FxDraw.FLARE), p, spawn, cam, 2.6 * f + 0.4, e.tickCount * 1.9, FxDraw.rgba(1f, 1f, 1f, f));
            FxDraw.billboard(FxDraw.buf(buffers, FxDraw.GLOW), p, spawn, cam, 3.4 * f, 0, FxDraw.rgba(0.5f, 0.85f, 1f, 0.8f * f));
        }
    }
}
