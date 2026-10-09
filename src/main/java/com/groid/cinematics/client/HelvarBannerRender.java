package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.bfb.helvar.client.HelvarFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Helvar's standard on a bearer's back: a tall pole with a crossbar and his banner (a closed eye over a key, in soul-light) hung from it,
 * torn at the foot and streaming in a wind that is not there. The bearer is drawn larger (his envoy larger still), with a soul-fire flame
 * burning at the pole's head and cold fire round its body.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HelvarBannerRender {
    private static final ResourceLocation CLOTH = GroidCinematics.id("textures/entity/helvar_flag.png"), GLOW = GroidCinematics.id("textures/entity/helvar_flag_glow.png");
    private static final int COLS = 7, ROWS = 14;

    private HelvarBannerRender() {}

    /** 0: none, 1: a bearer, 2: his envoy (the teams the server puts them in: effects are not sent to other clients, team members are). */
    public static int mark(LivingEntity e) {
        var t = e.getTeam();
        if (t == null) return 0;
        return t.getName().equals("groid_kept") ? 2 : t.getName().equals("groid_banner") ? 1 : 0;
    }

    /** Drawn with the world (not through the mob's own renderer, which is any other mod's business): every bearer in sight gets its standard. */
    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        var mc = Minecraft.getInstance();
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || mc.level == null) return;
        var buffers = mc.renderBuffers().bufferSource();
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick();
        boolean any = false;
        for (var en : mc.level.entitiesForRendering()) {
            if (!(en instanceof LivingEntity le) || !le.isAlive()) continue;
            int fx = mark(le);
            if (fx == 0 || le.distanceToSqr(cam) > 80 * 80) continue;
            flag(e.getPoseStack(), buffers, cam, le, fx, pt);
            any = true;
        }
        if (any) {
            buffers.endBatch(RenderType.entityCutoutNoCull(CLOTH));
            buffers.endBatch(RenderType.eyes(GLOW));
        }
    }

    private static void flag(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, LivingEntity en, int fx, float pt) {
        float yaw = Mth.rotLerp(pt, en.yBodyRotO, en.yBodyRot), h = en.getBbHeight();
        double fx0 = -Math.sin(Math.toRadians(yaw)), fz0 = Math.cos(Math.toRadians(yaw));
        float rogue = fx > 1 ? 1.25F : 1F;
        double x = Mth.lerp(pt, en.xOld, en.getX()), y = Mth.lerp(pt, en.yOld, en.getY()), z = Mth.lerp(pt, en.zOld, en.getZ());
        ps.pushPose();
        ps.translate(x - cam.x - fx0 * 0.34 * rogue, y - cam.y, z - cam.z - fz0 * 0.34 * rogue);
        ps.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        float time = (en.tickCount + pt) + en.getId() * 7;
        // it unfurls: a bearer's on its first breaths, an envoy's when it has stood up out of the ground
        float u = fx > 1 ? HelvarFx.smooth(HelvarFx.ramp(en.tickCount + pt, 125, 165)) : HelvarFx.smooth(HelvarFx.ramp(en.tickCount + pt, 0, 30));
        float poleTop = h + (0.4F + 1.55F * u) * rogue, bar = h + (0.5F + 1.05F * u) * rogue, cw = 1.15F * rogue * u, ch = 2.0F * rogue * u;
        int light = LevelRenderer.getLightColor(en.level(), BlockPos.containing(en.getX(), en.getY() + h * 0.7, en.getZ()));
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(CLOTH));
        box(vc, ps, light, -0.04F, 0.35F, -0.04F, 0.04F, poleTop, 0.04F);
        box(vc, ps, light, -0.78F * rogue, bar - 0.05F, -0.035F, 0.78F * rogue, bar + 0.05F, 0.035F);
        box(vc, ps, light, -0.09F, poleTop, -0.09F, 0.09F, poleTop + 0.16F, 0.09F);
        if (u > 0.02F) cloth(vc, ps, light, cw, bar - 0.04F, ch, time);
        buffers.endBatch(RenderType.entityCutoutNoCull(CLOTH));
        if (u > 0.02F) cloth(buffers.getBuffer(RenderType.eyes(GLOW)), ps, 0xF000F0, cw, bar - 0.04F, ch, time);
        buffers.endBatch(RenderType.eyes(GLOW));
        ps.popPose();
    }

    /** The banner as a grid that streams: every row lags the one above, and the foot flutters most. */
    private static void cloth(VertexConsumer vc, PoseStack ps, int light, float w, float top, float h, float t) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        for (int j = 0; j < ROWS; j++) {
            for (int i = 0; i < COLS; i++) {
                float[][] c = new float[4][];
                int[][] ij = {{i, j + 1}, {i + 1, j + 1}, {i + 1, j}, {i, j}};
                for (int q = 0; q < 4; q++) c[q] = point(ij[q][0], ij[q][1], w, top, h, t);
                for (int side = 0; side < 2; side++) {
                    for (int q = 0; q < 4; q++) {
                        int k = side == 0 ? q : 3 - q;
                        vc.vertex(m, c[k][0], c[k][1], c[k][2]).color(255, 255, 255, 255).uv(ij[k][0] / (float) COLS, ij[k][1] / (float) ROWS)
                                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 0, side == 0 ? 1 : -1).endVertex();
                    }
                }
            }
        }
    }

    private static float[] point(int i, int j, float w, float top, float h, float t) {
        float v = j / (float) ROWS, u = i / (float) COLS, hang = v * v * 0.55F + v * 0.1F;
        float z = hang + (float) Math.sin(t * 0.13F + v * 3.1F + u * 1.1F) * 0.13F * (0.2F + v) + (float) Math.sin(t * 0.31F + v * 5F) * 0.03F * v;
        float x = (u - 0.5F) * w + (float) Math.sin(t * 0.09F + v * 2.2F) * 0.05F * v;
        return new float[]{x, top - v * h, z};
    }

    /** A plain dark box (the cloth texture's border pixel, so it needs no texture of its own). */
    private static void box(VertexConsumer vc, PoseStack ps, int light, float x0, float y0, float z0, float x1, float y1, float z1) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        float u = 8F / 64F, v = 40F / 96F;
        float[][] f = {
                {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1}, {x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1},
                {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0}, {x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0},
                {x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0}};
        for (float[] q : f)
            for (int k = 0; k < 4; k++)
                vc.vertex(m, q[k * 3], q[k * 3 + 1], q[k * 3 + 2]).color(150, 160, 170, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, q[12], q[13], q[14]).endVertex();
    }

    /** A flame at the pole's head and cold fire off the body, every tick. */
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        var mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
        for (var en : mc.level.entitiesForRendering()) {
            if (!(en instanceof LivingEntity le) || !le.isAlive()) continue;
            int fx = mark(le);
            if (fx == 0 || le.distanceToSqr(mc.player) > 48 * 48) continue;
            float rogue = fx > 1 ? 1.25F : 1F, k = 1F;
            double yaw = Math.toRadians(le.yBodyRot), bx = le.getX() + Math.sin(yaw) * 0.34 * k, bz = le.getZ() - Math.cos(yaw) * 0.34 * k;
            mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, bx, le.getY() + (le.getBbHeight() + 2.15F * rogue) * k, bz, 0, 0.03, 0);
            var r = le.getRandom();
            mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, le.getX() + (r.nextDouble() - 0.5) * le.getBbWidth() * 1.4, le.getY() + r.nextDouble() * le.getBbHeight(),
                    le.getZ() + (r.nextDouble() - 0.5) * le.getBbWidth() * 1.4, 0, 0.05 + r.nextDouble() * 0.04, 0);
            if (le.tickCount % 3 == 0) mc.level.addParticle(ParticleTypes.SOUL, le.getX() + (r.nextDouble() - 0.5), le.getY() + 0.2, le.getZ() + (r.nextDouble() - 0.5), 0, 0.04, 0);
        }
    }
}
