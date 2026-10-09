package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.lore.helvar.HelvarEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Helvar's banner (the closed eye) on a bearer's back, standing above its head and swaying a little. */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HelvarBannerRender {
    private static final ResourceLocation TEX = GroidCinematics.id("textures/entity/helvar_banner.png");

    private HelvarBannerRender() {}

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> e) {
        LivingEntity en = e.getEntity();
        if (!en.hasEffect(HelvarEffects.BANNER.get())) return;
        float pt = e.getPartialTick(), yaw = Mth.rotLerp(pt, en.yBodyRotO, en.yBodyRot), h = en.getBbHeight(), s = Math.max(1F, h / 1.95F);
        double fx = -Math.sin(Math.toRadians(yaw)), fz = Math.cos(Math.toRadians(yaw));
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(-fx * 0.3 * s, 0, -fz * 0.3 * s);
        ps.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        VertexConsumer vc = e.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(TEX));
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        int light = e.getPackedLight();
        float sway = (float) Math.sin((en.tickCount + pt) * 0.09F + en.getId()) * 0.06F * s;
        float poleX = -0.45F * s, top = h + 1.5F * s, bottom = h - 0.3F;
        quad(vc, m, n, light, poleX - 0.06F, bottom, poleX + 0.06F, top, 19F / 32, 0, 23F / 32, 1F, 0);           // the pole
        float cl = poleX + 0.05F, cr = cl + 0.95F * s, ct = top - 0.1F * s, cb = ct - 1.4F * s;
        quad(vc, m, n, light, cl, cb, cr, ct, 0, 0, 0.5F, 24F / 32, sway);                                           // the cloth
        ps.popPose();
    }

    /** A double-sided quad in the local XY plane; {@code sway} pushes the cloth's free edge sideways in depth. */
    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, int light, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, float sway) {
        for (int side = 0; side < 2; side++) {
            float nz = side == 0 ? 1 : -1;
            float[][] p = {{x0, y0, 0}, {x1, y0, sway}, {x1, y1, sway}, {x0, y1, 0}};
            float[][] uv = {{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
            for (int i = 0; i < 4; i++) {
                int k = side == 0 ? i : 3 - i;
                vc.vertex(m, p[k][0], p[k][1], p[k][2]).color(255, 255, 255, 255).uv(uv[k][0], uv[k][1])
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 0, nz).endVertex();
            }
        }
    }
}
