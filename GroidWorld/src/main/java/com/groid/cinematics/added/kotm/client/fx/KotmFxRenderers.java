package com.groid.cinematics.added.kotm.client.fx;

import com.groid.cine.client.CineFx;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmBeamEntity;
import com.groid.cinematics.added.kotm.fx.KotmBlastEntity;
import com.groid.cinematics.added.kotm.fx.KotmDebrisEntity;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.fx.KotmFxEntity;
import com.groid.cinematics.added.kotm.fx.KotmOrbEntity;
import com.groid.cinematics.added.kotm.fx.KotmPillarEntity;
import com.groid.cinematics.added.kotm.fx.KotmPortalEntity;
import com.groid.cinematics.added.kotm.fx.KotmSlashEntity;
import com.groid.cinematics.added.kotm.fx.KotmTelegraphEntity;
import com.groid.cinematics.added.kotm.fx.KotmWaveEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** GROID: the renderers of the KOTM attack kit (added/kotm/fx), and the screen hooks it calls on the client. */
public final class KotmFxRenderers {
    static final ResourceLocation RING = FxPalette.tex("telegraph_ring"), FILL = FxPalette.tex("telegraph_fill"), SLASH = FxPalette.tex("slash"), GLOW = FxPalette.tex("glow"),
            BAND = FxPalette.tex("wave_band"), CRACK = FxPalette.tex("crack"), CLOUD = FxPalette.tex("mushroom_cloud"), CLOUD_GLOW = FxPalette.tex("mushroom_cloud_glow"),
            CLOUD_PINK = FxPalette.tex("mushroom_cloud_pink"), CLOUD_PINK_GLOW = FxPalette.tex("mushroom_cloud_pink_glow"), PORTAL = FxPalette.tex("portal_pink"),
            PORTAL_BLUE = FxPalette.tex("portal_blue");

    private KotmFxRenderers() {}

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        KotmFx.screen = new KotmFx.Screen() {
            @Override
            public void shake(Vec3 at, float radius, float magnitude, int ticks) {
                CineFx.shake(at, radius, magnitude, ticks);
            }

            @Override
            public void flashNear(Vec3 at, double within, int rgb, float strength, float decay) {
                var p = Minecraft.getInstance().player;
                if (p != null && p.distanceToSqr(at) < within * within) CineFx.flash(rgb, strength, decay);
            }
        };
        e.registerEntityRenderer(KotmFx.BEAM.get(), Beam::new);
        e.registerEntityRenderer(KotmFx.WAVE.get(), Wave::new);
        e.registerEntityRenderer(KotmFx.BLAST.get(), Blast::new);
        e.registerEntityRenderer(KotmFx.ORB.get(), Orb::new);
        e.registerEntityRenderer(KotmFx.PILLAR.get(), Pillar::new);
        e.registerEntityRenderer(KotmFx.SLASH.get(), Slash::new);
        e.registerEntityRenderer(KotmFx.TELEGRAPH.get(), Telegraph::new);
        e.registerEntityRenderer(KotmFx.DEBRIS.get(), Debris::new);
        e.registerEntityRenderer(KotmFx.PORTAL.get(), Portal::new);
        e.registerEntityRenderer(KotmFx.ZONE.get(), Zone::new);
        e.registerEntityRenderer(KotmFx.VORTEX.get(), Vortex::new);
        e.registerEntityRenderer(KotmFx.ARC.get(), Arc::new);
        e.registerEntityRenderer(KotmFx.SHIELD.get(), Shield::new);
        e.registerEntityRenderer(KotmFx.PROP.get(), KotmPropRenderer::new);
    }

    /** The base: never culled (they are big and thin), no texture of their own. */
    abstract static class Base<T extends KotmFxEntity> extends EntityRenderer<T> {
        Base(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.shadowRadius = 0;
        }

        @Override
        public boolean shouldRender(T e, Frustum f, double x, double y, double z) {
            return true;
        }

        @Override
        public ResourceLocation getTextureLocation(T e) {
            return GLOW;
        }

        static float[] tint(FxPalette p, float a) {
            return KDraw.col(p.rgb, a);
        }
    }

    // ---- beam -------------------------------------------------------------------------------------------------------------------------------

    /** Alex's Caves' Tremorzilla beam, as its renderer draws it: an inner four-sided tube and an outer eight-sided one, both flowing, a flare where it lands. */
    static final class Beam extends Base<KotmBeamEntity> {
        Beam(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmBeamEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float s = e.strength(pt);
            if (s <= 0) return;
            FxPalette p = e.palette();
            float t = e.tickCount + pt;
            float w = e.width() * (e.burning() ? s : s * 0.35F);
            float len = e.burning() ? e.length() : Math.min(e.length(), 3F);
            Vec3 cam = KDraw.camRel(e, pt);
            pose.pushPose();
            // the mouth: a glow that swells while it builds
            KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, cam, e.width() * (e.burning() ? 2.6 : 1.2 + 2.4 * s), t * 0.05, tint(p, 0.6F));
            float sh = (float) Math.sin(t * 4) * 0.06F, sh2 = (float) Math.sin(t * 4 + 1.2) * 0.06F;
            pose.translate(sh, sh2, -sh);
            pose.mulPose(Axis.YP.rotationDegrees(-e.yaw()));
            pose.mulPose(Axis.XP.rotationDegrees(e.pitch()));
            if (e.burning()) {
                float flow = t * -0.25F;
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(45));
                KDraw.tube(buf.getBuffer(KDraw.glow(p.inner())), pose.last(), 4, len, w * 0.55, w, flow * 0.5F, flow * 0.5F + len * 0.5F, KDraw.white(1), 1, 1);
                KDraw.tube(buf.getBuffer(KDraw.glow(p.outer())), pose.last(), 8, len, (w + 0.25F) * 0.55, w + 0.25F, flow, flow + len * 0.15F, KDraw.white(1), 1, 0.15F);
                pose.popPose();
                // the flare where it lands, turned to face the camera
                pose.popPose();
                pose.pushPose();
                Vec3 end = e.dir().scale(len);
                VertexConsumer ec = buf.getBuffer(KDraw.glow(p.end(e.tickCount)));
                KDraw.billboard(ec, pose.last(), end, cam, w * 5, t * 0.15, KDraw.white(1));
                KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), end, cam, w * 6, 0, tint(p, 0.5F));
            }
            pose.popPose();
        }

        @Override
        public boolean shouldRender(KotmBeamEntity e, Frustum f, double x, double y, double z) {
            return true;
        }
    }

    // ---- wave -------------------------------------------------------------------------------------------------------------------------------

    static final class Wave extends Base<KotmWaveEntity> {
        Wave(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmWaveEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float a = e.alpha(pt);
            if (a <= 0) return;
            FxPalette p = e.palette();
            float r = e.radius(pt);
            int segs = Mth.clamp((int) (r * 4), 24, 96);
            pose.pushPose();
            pose.translate(0, 0.08, 0);
            KDraw.annulus(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), Math.max(0, r - 2.2), r + 0.6, segs, r * 0.6F, KDraw.white(a), 0.0F, 1F);
            KDraw.band(buf.getBuffer(KDraw.glow(BAND)), pose.last(), r, r + e.height() * 0.35, e.height(), segs, r * 0.5F, tint(p, a));
            KDraw.band(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), r - 0.2, r + e.height() * 0.15, e.height() * 0.55, segs, r * 0.4F, KDraw.white(a * 0.8F));
            pose.popPose();
        }
    }

    // ---- blast ------------------------------------------------------------------------------------------------------------------------------

    static final class Blast extends Base<KotmBlastEntity> {
        Blast(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmBlastEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            FxPalette p = e.palette();
            float t = e.tickCount + pt;
            float sw = e.swell(pt), f = e.fade(pt), r = e.radius();
            double camD = KDraw.camRel(e, pt).length();
            f *= (float) Mth.clamp((camD - r * sw * 0.55) / (r * 0.6 + 1), 0.15, 1);       // seen from inside, the shell thins (no white screen)
            if (f > 0) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(t * 6));
                KDraw.sphere(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), r * sw, 20, 14, 3, t * 0.02F, KDraw.white(f * 0.55F));
                KDraw.sphere(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), r * sw * 0.6, 14, 10, 2, -t * 0.03F, KDraw.white(f * 0.6F));
                pose.popPose();
                Vec3 cam = KDraw.camRel(e, pt);
                KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, cam, r * 2.2 * sw, 0, tint(p, f * 0.55F));
                float flash = Mth.clamp(1 - t / 4F, 0, 1);
                if (flash > 0) KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, cam, r * 2.4, 0, KDraw.white(flash * 0.6F));
            }
            if (e.nuke()) cloud(e, t, pose, buf);
        }

        /** Alex's Caves' mushroom cloud over the blast, its size from the blast's (its own particle drew it at -scale). */
        private static void cloud(KotmBlastEntity e, float t, PoseStack pose, MultiBufferSource buf) {
            int life = e.life();
            float scale = e.radius() / 5F;
            float grow = (float) Math.log(1 + Math.max(0, t - 10) / Math.max(1, life - 10)) * 2F;
            float alpha = Mth.clamp((life - t) / 14F, 0, 1);
            float glowLife = grow < 1 ? 1 - grow : 0;
            MushroomCloud.animate(t, smin(grow, 1F, 0.5F));
            boolean pink = e.palette() == FxPalette.PINK || e.palette() == FxPalette.VIOLET;
            pose.pushPose();
            pose.translate(0, -0.5, 0);
            pose.scale(-scale, -scale, scale);
            var root = MushroomCloud.root();
            ResourceLocation base = pink ? CLOUD_PINK : CLOUD, glow = pink ? CLOUD_PINK_GLOW : CLOUD_GLOW;
            root.render(pose, buf.getBuffer(RenderType.entityTranslucent(base)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1, 1, 1, alpha);
            root.render(pose, buf.getBuffer(RenderType.eyes(base)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, alpha, alpha, alpha, alpha);
            if (glowLife > 0)
                root.render(pose, buf.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glowLife * alpha, glowLife * alpha, glowLife * alpha, glowLife * alpha);
            pose.popPose();
        }

        /** Alex's Caves' smooth minimum (ACMath.smin). */
        private static float smin(float a, float b, float k) {
            float h = Math.max(k - Math.abs(a - b), 0) / k;
            return Math.min(a, b) - h * h * k * 0.25F;
        }
    }

    // ---- orb --------------------------------------------------------------------------------------------------------------------------------

    static final class Orb extends Base<KotmOrbEntity> {
        Orb(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmOrbEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            FxPalette p = e.palette();
            float t = e.tickCount + pt;
            float sz = e.size() * Mth.clamp(t / 4F, 0.2F, 1F) * (1 + 0.06F * (float) Math.sin(t * 0.8));
            Vec3 cam = KDraw.camRel(e, pt);
            if (!e.block().isAir()) {        // a boulder: the block itself, tumbling, with a faint glow of the palette
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(t * 9));
                pose.mulPose(Axis.XP.rotationDegrees(t * 13));
                float b = e.size() * 2;
                pose.scale(b, b, b);
                pose.translate(-0.5, -0.5, -0.5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(e.block(), pose, buf, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
                KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, cam, e.size() * 2.6, 0, tint(p, 0.25F));
                return;
            }
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 12));
            pose.mulPose(Axis.XP.rotationDegrees(t * 7));
            KDraw.sphere(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), sz, 16, 12, 2, t * 0.04F, KDraw.white(1));
            KDraw.sphere(buf.getBuffer(KDraw.glow(p.inner())), pose.last(), sz * 0.7, 12, 8, 3, -t * 0.08F, KDraw.white(1));
            pose.popPose();
            KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, cam, sz * 3.2, 0, tint(p, 0.6F));
            // the tail: glows trailing back along its flight
            Vec3 back = e.getDeltaMovement().scale(-1);
            if (back.lengthSqr() > 1e-4) {
                Vec3 step = back.normalize().scale(sz * 0.9);
                for (int i = 1; i <= 6; i++)
                    KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), step.scale(i), cam, sz * (3.2 - i * 0.4), i, tint(p, 0.75F - i * 0.1F));
            }
        }
    }

    // ---- pillar -----------------------------------------------------------------------------------------------------------------------------

    /** A jagged column of the ground's block: layer on layer, each turned and narrower toward the point; the ground cracks and a ring glows before it. */
    static final class Pillar extends Base<KotmPillarEntity> {
        Pillar(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmPillarEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float t = e.tickCount + pt;
            float up = e.up(pt);
            float warn = e.delay() <= 0 ? 0 : Mth.clamp(t / e.delay(), 0, 1);
            // the crack and the warning glow on the ground
            pose.pushPose();
            pose.translate(0, 0.03, 0);
            float crackA = up > 0 ? Mth.clamp(up * 1.5F, 0, 0.95F) : warn * 0.9F;
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            VertexConsumer cc = buf.getBuffer(RenderType.entityTranslucent(CRACK));
            double cs = e.radius() * 3.2 * (0.5 + 0.5 * Math.max(warn, up));
            KDraw.vt(cc, m, n, -cs, 0, -cs, 0, 0, 1, 1, 1, crackA, light);
            KDraw.vt(cc, m, n, -cs, 0, cs, 0, 1, 1, 1, 1, crackA, light);
            KDraw.vt(cc, m, n, cs, 0, cs, 1, 1, 1, 1, 1, crackA, light);
            KDraw.vt(cc, m, n, cs, 0, -cs, 1, 0, 1, 1, 1, crackA, light);
            if (up <= 0) KDraw.flat(buf.getBuffer(KDraw.glow(RING)), pose.last(), e.radius() * 2.6 * (1.4 - warn * 0.4), t * 0.1, KDraw.col(0xFF5A28, 0.4F + warn * 0.6F));
            pose.popPose();
            if (up <= 0) return;
            float h = e.height();
            var sprite = Minecraft.getInstance().getBlockRenderer().getBlockModel(e.block()).getParticleIcon();
            VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS));
            long seed = e.getId() * 7919L;
            java.util.Random rnd = new java.util.Random(seed);
            // a cluster: one great shard and a few smaller leaning round it, each a six-sided tapering point
            int shards = 1 + (int) Math.min(4, e.radius() * 2);
            for (int i = 0; i < shards; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, off = i == 0 ? 0 : e.radius() * (0.6 + rnd.nextDouble() * 0.5);
                double sh = i == 0 ? h : h * (0.45 + rnd.nextDouble() * 0.35), base = i == 0 ? e.radius() : e.radius() * (0.4 + rnd.nextDouble() * 0.3);
                float lean = i == 0 ? (float) (rnd.nextGaussian() * 4) : (float) (18 + rnd.nextDouble() * 14);
                pose.pushPose();
                pose.translate(Math.cos(a) * off, -sh * (1 - up), Math.sin(a) * off);
                pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(-a) + 90));
                pose.mulPose(Axis.ZP.rotationDegrees(-lean));
                shard(vc, pose.last(), sprite, base, sh, rnd.nextFloat() * 60, light);
                pose.popPose();
            }
        }
    }

    /** A six-sided point {@code h} tall from a base of radius {@code r}, the block's sprite on each face, lit by the world. */
    static void shard(VertexConsumer c, PoseStack.Pose p, net.minecraft.client.renderer.texture.TextureAtlasSprite sp, double r, double h, float turn, int light) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        int sides = 6;
        double tipX = r * 0.08, tipZ = -r * 0.05;
        for (int j = 0; j < sides; j++) {
            double a0 = Math.toRadians(turn + 360.0 * j / sides), a1 = Math.toRadians(turn + 360.0 * (j + 1) / sides);
            double x0 = Math.cos(a0) * r, z0 = Math.sin(a0) * r, x1 = Math.cos(a1) * r, z1 = Math.sin(a1) * r;
            float u0 = sp.getU0(), u1 = sp.getU1(), v0 = sp.getV0(), v1 = sp.getV1(), um = (u0 + u1) / 2;
            float shade = 0.7F + 0.3F * (float) Math.abs(Math.cos((a0 + a1) / 2));
            int[] q = {0};
            double[][] pts = {{x0, 0, z0}, {x1, 0, z1}, {tipX, h, tipZ}, {tipX, h, tipZ}};
            float[][] uv = {{u0, v1}, {u1, v1}, {um, v0}, {um, v0}};
            for (int k = 0; k < 4; k++)
                c.vertex(m, (float) pts[k][0], (float) pts[k][1], (float) pts[k][2]).color(shade, shade, shade, 1F).uv(uv[k][0], uv[k][1])
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, (float) Math.cos((a0 + a1) / 2), 0.3F, (float) Math.sin((a0 + a1) / 2)).endVertex();
        }
    }

    // ---- zone -----------------------------------------------------------------------------------------------------------------------------------

    /** A pool on the ground: its colour's pulse texture, slowly turning, a bright rim, bubbling. */
    static final class Zone extends Base<com.groid.cinematics.added.kotm.fx.KotmZoneEntity> {
        private static final net.minecraft.resources.ResourceLocation TIDE = new net.minecraft.resources.ResourceLocation("groidcinematics", "textures/kotm/fx/tide.png");
        Zone(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(com.groid.cinematics.added.kotm.fx.KotmZoneEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float r = e.radius(pt), t = e.tickCount + pt;
            if (r <= 0.05) return;
            FxPalette p = e.palette();
            pose.pushPose();
            pose.translate(0, 0.03, 0);
            float a = Mth.clamp((e.life() - t) / 20F, 0, 1);
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            if (e.kind() == 5) {           // the tide: standing water, ankle deep, its ripples drifting; no pulse, no bubbling
                pose.translate(0, 0.3, 0);
                Matrix4f wm = pose.last().pose();
                Matrix3f wn = pose.last().normal();
                VertexConsumer w = buf.getBuffer(RenderType.entityTranslucent(TIDE));
                float d = t * 0.004F;
                for (int j = 0; j < 40; j++) {
                    double a0 = Math.PI * 2 * j / 40, a1 = Math.PI * 2 * (j + 1) / 40;
                    double x0 = Math.cos(a0) * r, z0 = Math.sin(a0) * r, x1 = Math.cos(a1) * r, z1 = Math.sin(a1) * r;
                    KDraw.vt(w, wm, wn, 0, 0, 0, d, d, 1, 1, 1, 0.8F * a, light);
                    KDraw.vt(w, wm, wn, x0, 0, z0, (float) x0 / 6 + d, (float) z0 / 6 + d, 1, 1, 1, 0.8F * a, light);
                    KDraw.vt(w, wm, wn, x1, 0, z1, (float) x1 / 6 + d, (float) z1 / 6 + d, 1, 1, 1, 0.8F * a, light);
                    KDraw.vt(w, wm, wn, 0, 0, 0, d, d, 1, 1, 1, 0.8F * a, light);
                }
                pose.popPose();
                return;
            }
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(p.pulse()));
            int segs = 32;
            for (int j = 0; j < segs; j++) {
                double a0 = Math.PI * 2 * j / segs + t * 0.01, a1 = Math.PI * 2 * (j + 1) / segs + t * 0.01;
                double wob0 = 1 + 0.06 * Math.sin(j * 1.7 + t * 0.2), wob1 = 1 + 0.06 * Math.sin((j + 1) * 1.7 + t * 0.2);
                KDraw.vt(vc, m, n, 0, 0, 0, 0.5F, 0.5F, 1, 1, 1, 0.85F * a, light);
                KDraw.vt(vc, m, n, Math.cos(a0) * r * wob0, 0, Math.sin(a0) * r * wob0, 0.5F + 0.5F * (float) Math.cos(a0), 0.5F + 0.5F * (float) Math.sin(a0), 1, 1, 1, 0.85F * a, light);
                KDraw.vt(vc, m, n, Math.cos(a1) * r * wob1, 0, Math.sin(a1) * r * wob1, 0.5F + 0.5F * (float) Math.cos(a1), 0.5F + 0.5F * (float) Math.sin(a1), 1, 1, 1, 0.85F * a, light);
                KDraw.vt(vc, m, n, 0, 0, 0, 0.5F, 0.5F, 1, 1, 1, 0.85F * a, light);
            }
            KDraw.flat(buf.getBuffer(KDraw.glow(RING)), pose.last(), r * 2.1, t * 0.02, tint(p, 0.45F * a));
            pose.popPose();
        }
    }

    // ---- vortex, arc, shield ---------------------------------------------------------------------------------------------------------------

    /** A tornado: rings stacked up a funnel, each wider than the one under it and turning faster, the palette's pulse and the wave streaks on them. */
    static final class Vortex extends Base<com.groid.cinematics.added.kotm.fx.KotmVortexEntity> {
        Vortex(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(com.groid.cinematics.added.kotm.fx.KotmVortexEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float g = e.grow(pt), t = e.tickCount + pt;
            if (g <= 0) return;
            FxPalette p = e.palette();
            float h = e.height() * g, r0 = e.radius() * g;
            Vec3 cr = KDraw.camRel(e, pt);
            if (p == FxPalette.RED || p == FxPalette.ORANGE) {
                KSwarm.fire(buf, pose, cr, t, e.radius() * 1.5F * g, h);
                return;
            }
            if (p == FxPalette.BLUE) {                       // Titanoserpant's Undertow: a swarm of water droplets
                KSwarm.water(buf, pose, cr, t, e.radius() * g, h);
                return;
            }
            g *= (float) Mth.clamp((Math.sqrt(cr.x * cr.x + cr.z * cr.z) - r0 * 1.2) / (r0 * 2 + 1), 0.12, 1);     // from inside, it thins
            int rings = 9;
            for (int i = 0; i < rings; i++) {
                float k = (float) i / rings, k1 = (float) (i + 1) / rings;
                double y0 = h * k, y1 = h * k1;
                double ra = r0 * (0.35 + 1.4 * k * k), rb = r0 * (0.35 + 1.4 * k1 * k1);
                pose.pushPose();
                pose.translate(Math.sin(t * 0.13 + i * 0.7) * 0.4 * k, y0, Math.cos(t * 0.11 + i * 0.7) * 0.4 * k);
                pose.mulPose(Axis.YP.rotationDegrees(t * (14 + i * 6)));
                KDraw.band(buf.getBuffer(KDraw.glow(BAND)), pose.last(), ra, rb, y1 - y0, 20, 3, tint(p, 0.4F * g));
                KDraw.band(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), ra * 0.9, rb * 0.9, y1 - y0, 20, 2, KDraw.white(0.16F * g));
                pose.popPose();
            }
            pose.pushPose();
            pose.translate(0, 0.05, 0);
            KDraw.annulus(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), r0 * 0.3, r0 * 1.8, 32, 4, KDraw.white(0.3F * g), 1F, 0F);
            pose.popPose();
        }
    }

    /** Lightning: a jagged line from the arc's foot to its end, new zigzags every two ticks, a white core in the palette's glow; a flash at the end. */
    static final class Arc extends Base<com.groid.cinematics.added.kotm.fx.KotmArcEntity> {
        Arc(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(com.groid.cinematics.added.kotm.fx.KotmArcEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float a = Mth.clamp((e.life() - e.tickCount - pt) / 7F, 0, 1);
            if (a <= 0) return;
            Vec3 end = e.end(), cam = KDraw.camRel(e, pt);
            double len = end.length();
            int segs = Math.max(4, (int) (len / 1.5));
            java.util.Random rnd = new java.util.Random(e.getId() * 31L + e.tickCount / 2);
            Vec3 side = end.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1e-4) side = new Vec3(1, 0, 0);
            side = side.normalize();
            Vec3 up = end.cross(side).normalize();
            // the bolt's points (and its forks) first, then each layer drawn in its own pass: a buffer of another render type closes the last one
            java.util.List<Vec3[]> segs2 = new java.util.ArrayList<>(), forks = new java.util.ArrayList<>();
            Vec3 prev = Vec3.ZERO;
            for (int i = 1; i <= segs; i++) {
                double k = (double) i / segs;
                double jit = i == segs ? 0 : Math.min(2.2, len * 0.08) * Math.sin(k * Math.PI);
                Vec3 nxt = end.scale(k).add(side.scale((rnd.nextDouble() - 0.5) * 2 * jit)).add(up.scale((rnd.nextDouble() - 0.5) * 2 * jit));
                segs2.add(new Vec3[]{prev, nxt});
                if (rnd.nextFloat() < 0.25F)
                    forks.add(new Vec3[]{nxt, nxt.add(side.scale((rnd.nextDouble() - 0.5) * 3)).add(up.scale((rnd.nextDouble() - 0.5) * 3)).add(end.normalize().scale(1.2))});
                prev = nxt;
            }
            float[] c = tint(e.palette(), a), w = KDraw.white(a);
            VertexConsumer glow = buf.getBuffer(KDraw.glow(GLOW));
            for (Vec3[] sg : segs2) stripCam(glow, pose.last(), sg[0], sg[1], cam, 0.7, c);
            for (Vec3[] sg : forks) stripCam(glow, pose.last(), sg[0], sg[1], cam, 0.3, c);
            KDraw.billboard(glow, pose.last(), end, cam, 3.5 * a, 0, c);
            VertexConsumer core = buf.getBuffer(KDraw.glow(FILL));
            for (Vec3[] sg : segs2) stripCam(core, pose.last(), sg[0], sg[1], cam, 0.16, w);
        }

        private static void stripCam(VertexConsumer c, PoseStack.Pose p, Vec3 from, Vec3 to, Vec3 cam, double half, float[] col) {
            Vec3 dir = to.subtract(from);
            Vec3 sd = dir.cross(cam.subtract(from.add(to).scale(0.5)));
            if (sd.lengthSqr() < 1e-9) return;
            sd = sd.normalize().scale(half);
            KDraw.quad(c, p, from.add(sd), from.subtract(sd), to.subtract(sd), to.add(sd), 0, 0, 1, 1, col);
        }
    }

    /** A shield dome: two shells of the palette's pulse turning against each other, thin where the camera looks straight through. */
    static final class Shield extends Base<com.groid.cinematics.added.kotm.fx.KotmShieldEntity> {
        Shield(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(com.groid.cinematics.added.kotm.fx.KotmShieldEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float t = e.tickCount + pt;
            float a = Mth.clamp(t / 6F, 0, 1) * Mth.clamp((e.life() - t) / 6F, 0, 1) * (0.75F + 0.25F * (float) Math.sin(t * 0.4));
            if (a <= 0) return;
            FxPalette p = e.palette();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 3));
            KDraw.sphere(buf.getBuffer(KDraw.glow(p.pulse())), pose.last(), e.radius(), 24, 16, 4, t * 0.01F, KDraw.white(0.32F * a));
            pose.mulPose(Axis.YP.rotationDegrees(-t * 7));
            KDraw.sphere(buf.getBuffer(KDraw.glow(RING)), pose.last(), e.radius() * 1.02, 24, 16, 6, 0, tint(p, 0.35F * a));
            pose.popPose();
        }
    }

    // ---- slash ------------------------------------------------------------------------------------------------------------------------------

    /** A crescent: an arc of light 140 degrees wide, its edge leading, tilted by its roll. */
    static final class Slash extends Base<KotmSlashEntity> {
        Slash(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmSlashEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float a = e.alpha(pt);
            if (a <= 0) return;
            FxPalette p = e.palette();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            pose.mulPose(Axis.ZP.rotationDegrees(e.roll()));
            double rad = e.span() * 0.5, thick = Math.max(0.8, e.span() * 0.2);
            int segs = 28;
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            float[] c = tint(p, a), w = KDraw.white(a * 0.85F);
            for (int pass = 0; pass < 5; pass++) {
                // passes 0-1: the blade (glow, hot core); 2-4: its trail, copies further back and fainter
                int trail = Math.max(0, pass - 1);
                VertexConsumer vc = buf.getBuffer(KDraw.glow(pass == 1 ? p.pulse() : SLASH));
                float fade = trail == 0 ? 1F : 0.5F / trail;
                float[] col = pass == 1 ? w : new float[]{c[0], c[1], c[2], c[3] * fade};
                double back = trail * 0.9;
                double r0 = (pass == 1 ? rad - thick * 0.45 : rad - thick) - back, r1 = (pass == 1 ? rad - thick * 0.15 : rad) - back;
                if (r0 <= 0.2) continue;
                for (int i = 0; i < segs; i++) {
                    double a0 = Math.toRadians(-70 + 140.0 * i / segs), a1 = Math.toRadians(-70 + 140.0 * (i + 1) / segs);
                    float u0 = (float) i / segs, u1 = (float) (i + 1) / segs;
                    // the arc bows forward (+z): x across, z ahead
                    double[][] q = {{Math.sin(a0) * r0, 0, Math.cos(a0) * r0 - rad * 0.6}, {Math.sin(a0) * r1, 0, Math.cos(a0) * r1 - rad * 0.6},
                            {Math.sin(a1) * r1, 0, Math.cos(a1) * r1 - rad * 0.6}, {Math.sin(a1) * r0, 0, Math.cos(a1) * r0 - rad * 0.6}};
                    float[][] uv = {{u0, 1}, {u0, 0}, {u1, 0}, {u1, 1}};
                    for (int k = 0; k < 4; k++) KDraw.v(vc, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
                    for (int k = 3; k >= 0; k--) KDraw.v(vc, m, n, q[k][0], q[k][1], q[k][2], uv[k][0], uv[k][1], col[0], col[1], col[2], col[3]);
                }
            }
            pose.popPose();
        }
    }

    // ---- telegraph --------------------------------------------------------------------------------------------------------------------------

    static final class Telegraph extends Base<KotmTelegraphEntity> {
        Telegraph(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmTelegraphEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float k = e.progress(pt), t = e.tickCount + pt;
            float pulse = 0.65F + 0.35F * (float) Math.sin(t * (0.4 + k * 0.8));
            FxPalette p = e.palette();
            pose.pushPose();
            pose.translate(0, 0.04, 0);
            if (!e.isLane()) {
                double d = e.a() * 2;
                KDraw.flat(buf.getBuffer(KDraw.glow(RING)), pose.last(), d, t * 0.02, tint(p, 0.9F * pulse));
                KDraw.flat(buf.getBuffer(KDraw.glow(FILL)), pose.last(), d * k, 0, tint(p, 0.75F));
            } else {
                pose.mulPose(Axis.YP.rotationDegrees(-e.c()));
                double len = e.a(), hw = e.b() * 0.5;
                Matrix4f m = pose.last().pose();
                Matrix3f n = pose.last().normal();
                VertexConsumer edge = buf.getBuffer(KDraw.glow(FILL));
                float[] c = tint(p, 0.5F * pulse);
                quadFlat(edge, m, n, -hw, 0, hw, len, c);
                float[] f = tint(p, 0.85F);
                quadFlat(buf.getBuffer(KDraw.glow(FILL)), m, n, -hw * 0.9, 0, hw * 0.9, len * k, f);
            }
            pose.popPose();
        }

        private static void quadFlat(VertexConsumer c, Matrix4f m, Matrix3f n, double x0, double z0, double x1, double z1, float[] col) {
            KDraw.v(c, m, n, x0, 0, z0, 0, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x0, 0, z1, 0, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x1, 0, z1, 1, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x1, 0, z0, 1, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x1, 0, z0, 1, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x1, 0, z1, 1, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x0, 0, z1, 0, 0.5F, col[0], col[1], col[2], col[3]);
            KDraw.v(c, m, n, x0, 0, z0, 0, 0.5F, col[0], col[1], col[2], col[3]);
        }
    }

    // ---- debris, portal -----------------------------------------------------------------------------------------------------------------------

    static final class Debris extends Base<KotmDebrisEntity> {
        Debris(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmDebrisEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float t = e.tickCount + pt;
            pose.pushPose();
            pose.translate(0, 0.4, 0);
            pose.mulPose(Axis.YP.rotationDegrees(t * (7 + e.getId() % 9)));
            pose.mulPose(Axis.XP.rotationDegrees(t * (11 + e.getId() % 7)));
            pose.scale(0.8F, 0.8F, 0.8F);
            pose.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(e.block(), pose, buf, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    static final class Portal extends Base<KotmPortalEntity> {
        Portal(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(KotmPortalEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float o = e.open(pt), t = e.tickCount + pt;
            if (o <= 0) return;
            double s = e.size() * (0.2 + 0.8 * o);
            int frame = (e.tickCount / 3) % 4;
            float v0 = frame / 4F, v1 = (frame + 1) / 4F;
            pose.pushPose();
            pose.translate(0, e.size() * 0.5, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            VertexConsumer vc = buf.getBuffer(KDraw.glow(e.blue() ? PORTAL_BLUE : PORTAL));
            for (int i = 0; i < 2; i++) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(t * (i == 0 ? 4 : -6)));
                double h = s * 0.5 * (i == 0 ? 1 : 0.8);
                KDraw.quad(vc, pose.last(), new Vec3(-h, h, 0), new Vec3(-h, -h, 0), new Vec3(h, -h, 0), new Vec3(h, h, 0), 0, v0, 1, v1, KDraw.white(o));
                pose.popPose();
            }
            KDraw.billboard(buf.getBuffer(KDraw.glow(GLOW)), pose.last(), Vec3.ZERO, KDraw.camRel(e, pt).subtract(0, e.size() * 0.5, 0), s * 1.8, 0, tint(e.palette(), o * 0.7F));
            pose.popPose();
        }
    }
}
