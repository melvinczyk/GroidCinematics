/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Camera
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.TextureAtlas
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.client.fx.FxDraw;
import com.groid.cinematics.added.bestiary.client.fx.FxRenderTypes;
import com.groid.cinematics.added.bestiary.client.fx.Shapes;
import com.groid.cinematics.added.bestiary.entity.LightningSpearEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class LightningSpearRenderer
extends EntityRenderer<LightningSpearEntity> {
    private static final float[] CORE = new float[]{0.95f, 0.98f, 1.0f};
    private static final float[] MID = new float[]{0.5f, 0.78f, 1.0f};
    private static final float[] HALO = new float[]{0.22f, 0.45f, 1.0f};
    private static final double TIP = 1.7;
    private static final double NECK = 0.75;
    private static final double BUTT = -1.4;

    public LightningSpearRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public void render(LightningSpearEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        int i;
        Camera cam = this.entityRenderDispatcher.camera;
        Vec3 origin = e.getPosition(pt);
        FxDraw d = new FxDraw(buf.getBuffer(FxRenderTypes.GLOW), pose.last().pose(), origin, cam.getPosition(), cam.getLeftVector(), cam.getUpVector());
        float t = (float)e.tickCount + pt;
        byte st = e.state();
        Vec3 dir = e.cDirO.add(e.cDir.subtract(e.cDirO).scale((double)pt));
        if (dir.lengthSqr() < 1.0E-6) {
            dir = new Vec3(0.0, 0.0, 1.0);
        }
        dir = dir.normalize();
        Vec3 c = origin.add(0.0, 0.3, 0.0);
        float grow = Mth.clamp((float)(t / 8.0f), (float)0.0f, (float)1.0f);
        grow = grow * grow * (3.0f - 2.0f * grow);
        float since = (float)(e.tickCount - e.stateSince) + pt;
        float flare = st == 1 ? 1.0f + 0.6f * Mth.clamp((float)(since / 9.0f), (float)0.0f, (float)1.0f) : 1.0f;
        float k = (0.85f + 0.15f * Mth.sin((float)(t * 3.1f)) * Mth.sin((float)(t * 1.7f + 1.0f))) * flare;
        Vec3 up = Math.abs(dir.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = dir.cross(up).normalize();
        Vec3 v = dir.cross(u).normalize();
        Vec3 tip = LightningSpearRenderer.at(c, dir, 1.7 * (double)grow);
        Vec3 neck = LightningSpearRenderer.at(c, dir, 0.75 * (double)grow);
        Vec3 butt = LightningSpearRenderer.at(c, dir, -1.4 * (double)grow);
        LightningSpearRenderer.line(d, butt, neck, 0.26f * grow, HALO, 0.16f * k);
        LightningSpearRenderer.line(d, butt, neck, 0.1f * grow, MID, 0.5f * k);
        LightningSpearRenderer.line(d, butt, neck, 0.035f * grow, CORE, 0.95f * k);
        LightningSpearRenderer.taper(d, neck, tip, 0.58f * grow, 0.0f, HALO, 0.2f * k);
        LightningSpearRenderer.taper(d, neck, tip, 0.3f * grow, 0.0f, MID, 0.6f * k);
        LightningSpearRenderer.taper(d, neck, tip, 0.11f * grow, 0.0f, CORE, 1.0f * k);
        d.glow(tip, 0.3f * grow * flare, CORE, 0.7f * k, t * 0.2f);
        LightningSpearRenderer.line(d, LightningSpearRenderer.at(neck, dir, -0.06 * (double)grow), LightningSpearRenderer.at(neck, dir, 0.06 * (double)grow), 0.5f * grow, HALO, 0.18f * k);
        for (i = 0; i < 3; ++i) {
            Vec3 p = LightningSpearRenderer.ring(u, v, i, 3, 0.0);
            Vec3 b0 = neck.add(p.scale(0.06 * (double)grow));
            Vec3 b1 = LightningSpearRenderer.at(neck, dir, -0.42 * (double)grow).add(p.scale(0.34 * (double)grow));
            LightningSpearRenderer.taper(d, b0, b1, 0.14f * grow, 0.02f, MID, 0.5f * k);
            LightningSpearRenderer.taper(d, b0, b1, 0.05f * grow, 0.01f, CORE, 0.85f * k);
        }
        for (i = 0; i < 3; ++i) {
            Vec3 p = LightningSpearRenderer.ring(u, v, i, 3, 0.5);
            Vec3 f0 = LightningSpearRenderer.at(butt, dir, 0.65 * (double)grow).add(p.scale(0.03 * (double)grow));
            Vec3 f1 = LightningSpearRenderer.at(butt, dir, 0.02 * (double)grow).add(p.scale(0.34 * (double)grow));
            LightningSpearRenderer.taper(d, f0, f1, 0.03f * grow, 0.24f * grow, MID, 0.35f * k);
            LightningSpearRenderer.taper(d, f0, f1, 0.01f * grow, 0.07f * grow, CORE, 0.6f * k);
        }
        int frame = (int)(t / 1.5f);
        for (Shapes.Seg s : Shapes.bolt(butt, tip, (long)e.getId() * 7919L + (long)frame, 0.04f)) {
            float ws = s.depth() == 0 ? 1.0f : 0.5f;
            d.ribbon(s.a(), s.b(), 0.1f * ws, MID, 0.35f * k);
            d.ribbon(s.a(), s.b(), 0.03f * ws, CORE, 0.9f * k);
        }
        int fil = st == 1 ? 4 : 2;
        for (int i2 = 0; i2 < fil; ++i2) {
            long seed = (long)e.getId() * 131L + (long)frame * 17L + (long)i2;
            boolean front = (seed & 1L) == 0L;
            Vec3 a = LightningSpearRenderer.at(c, dir, (front ? 1.25 : -1.2) * (double)grow);
            Vec3 out = LightningSpearRenderer.ring(u, v, Math.floorMod(seed >> 1, 7), 7, LightningSpearRenderer.frac((double)seed * 0.31)).scale(0.25 + 0.5 * LightningSpearRenderer.frac((double)seed * 0.414214)).add(dir.scale(front ? 0.25 : -0.35));
            for (Shapes.Seg s : Shapes.bolt(a, a.add(out.scale((double)grow)), seed, 0.35f)) {
                d.ribbon(s.a(), s.b(), 0.16f, HALO, 0.12f * k);
                d.ribbon(s.a(), s.b(), 0.03f, CORE, 0.7f * k);
            }
        }
        if (st == 2) {
            d.ribbon(LightningSpearRenderer.at(butt, dir, -3.5), butt, 0.0f, 0.4f, HALO, 0.0f, 0.22f);
            d.ribbon(LightningSpearRenderer.at(butt, dir, -2.5), butt, 0.0f, 0.1f, CORE, 0.0f, 0.55f);
        }
        super.render(e, yaw, pt, pose, buf, light);
    }

    private static Vec3 at(Vec3 p, Vec3 dir, double along) {
        return p.add(dir.scale(along));
    }

    private static void line(FxDraw d, Vec3 a, Vec3 b, float w, float[] c, float alpha) {
        d.ribbon(a, b, w, c, alpha);
    }

    private static void taper(FxDraw d, Vec3 a, Vec3 b, float wa, float wb, float[] c, float alpha) {
        d.ribbon(a, b, wa, wb, c, alpha, alpha * 0.85f);
    }

    private static Vec3 ring(Vec3 u, Vec3 v, int i, int n, double turn) {
        double a = ((double)i + turn) / (double)n * Math.PI * 2.0;
        return u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
    }

    private static double frac(double x) {
        return x - Math.floor(x);
    }

    public boolean shouldRender(LightningSpearEntity e, Frustum f, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(LightningSpearEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

