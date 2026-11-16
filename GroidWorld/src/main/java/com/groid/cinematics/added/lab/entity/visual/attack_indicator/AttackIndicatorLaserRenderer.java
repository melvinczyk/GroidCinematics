/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Matrix4f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.visual.attack_indicator;

import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorLaserEntity;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

@OnlyIn(value=Dist.CLIENT)
public class AttackIndicatorLaserRenderer
extends EntityRenderer<AttackIndicatorLaserEntity> {
    private static final int FULL_BRIGHT = 0xF000F0;

    public AttackIndicatorLaserRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(AttackIndicatorLaserEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        float length = entity.getLength();
        float effectiveLength = entity.getEffectiveLength();
        float width = entity.getWidth();
        float progress = Mth.clamp((float)(((float)entity.tickCount + partialTicks) / (float)entity.getDuration()), (float)0.0f, (float)1.0f);
        float[] rgb = entity.getRGBColor();
        float baseAlpha = entity.getAlpha();
        float flashStart = entity.getFlashStart();
        float chargeAlpha = baseAlpha;
        boolean inFlash = progress >= flashStart;
        float flashR = rgb[0];
        float flashG = rgb[1];
        float flashB = rgb[2];
        float flashAlpha = baseAlpha;
        if (inFlash) {
            float flashProgress = (progress - flashStart) / (1.0f - flashStart);
            float pulse = (float)Math.abs(Math.sin((double)flashProgress * Math.PI * 4.0));
            flashR = Mth.lerp((float)pulse, (float)rgb[0], (float)Math.min(1.0f, rgb[0] + 0.5f));
            flashG = Mth.lerp((float)pulse, (float)rgb[1], (float)Math.min(1.0f, rgb[1] + 0.5f));
            flashB = Mth.lerp((float)pulse, (float)rgb[2], (float)Math.min(1.0f, rgb[2] + 0.5f));
            flashAlpha = Mth.lerp((float)pulse, (float)baseAlpha, (float)1.0f);
        }
        float interpYaw = Mth.lerp((float)partialTicks, (float)entity.yRotO, (float)entity.getYRot());
        float interpPitch = Mth.lerp((float)partialTicks, (float)entity.xRotO, (float)entity.getXRot());
        Quaternionf laserRot = new Quaternionf().rotateY((float)Math.toRadians(-interpYaw)).rotateX((float)Math.toRadians(interpPitch));
        poseStack.pushPose();
        poseStack.mulPose(laserRot);
        if (inFlash) {
            this.renderLine(poseStack, bufferSource, effectiveLength, width, flashR, flashG, flashB, flashAlpha, 0.0f);
        } else {
            this.renderLine(poseStack, bufferSource, effectiveLength, width, rgb[0], rgb[1], rgb[2], chargeAlpha * 0.4f, 0.0f);
            float chargeProgress = Mth.clamp((float)(progress / flashStart), (float)0.0f, (float)1.0f);
            this.renderLine(poseStack, bufferSource, effectiveLength * chargeProgress, width * 0.6f, rgb[0], rgb[1], rgb[2], chargeAlpha, 0.003f);
        }
        poseStack.popPose();
        float tipR = inFlash ? flashR : rgb[0];
        float tipG = inFlash ? flashG : rgb[1];
        float tipB = inFlash ? flashB : rgb[2];
        float tipAlpha = inFlash ? flashAlpha : baseAlpha * 0.6f;
        this.renderEndRing(poseStack, bufferSource, effectiveLength, laserRot, width, tipR, tipG, tipB, tipAlpha);
    }

    private void renderLine(PoseStack poseStack, MultiBufferSource bufferSource, float length, float width, float r, float g, float b, float alpha, float depthBias) {
        if (alpha <= 0.01f || length <= 0.0f) {
            return;
        }
        VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.laserIndicator());
        Matrix4f m = poseStack.last().pose();
        int ri = (int)(r * 255.0f);
        int gi = (int)(g * 255.0f);
        int bi = (int)(b * 255.0f);
        int ai = (int)(Mth.clamp((float)alpha, (float)0.0f, (float)1.0f) * 255.0f);
        float hw = width / 2.0f;
        float b1 = depthBias;
        float b2 = depthBias + 0.001f;
        vc.vertex(m, -hw, b1, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, -hw, b1, length).color(ri, gi, bi, ai).uv(0.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, hw, b1, length).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, -hw, b1, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, hw, b1, length).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, hw, b1, 0.0f).color(ri, gi, bi, ai).uv(1.0f, 0.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, -hw, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, -hw, length).color(ri, gi, bi, ai).uv(0.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, hw, length).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, -hw, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, hw, length).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
        vc.vertex(m, b2, hw, 0.0f).color(ri, gi, bi, ai).uv(1.0f, 0.0f).uv2(0xF000F0).endVertex();
    }

    private void renderEndRing(PoseStack poseStack, MultiBufferSource bufferSource, float tipZ, Quaternionf laserRot, float width, float r, float g, float b, float alpha) {
        float y2o;
        float x2o;
        float y1o;
        float x1o;
        float y2i;
        float x2i;
        float y1i;
        float x1i;
        float a2;
        float a1;
        int i;
        if (alpha <= 0.01f || tipZ <= 0.0f) {
            return;
        }
        float yawRad = new Vector3f((float)0.0f, (float)0.0f, (float)tipZ).rotate((Quaternionfc)laserRot).x;
        Vector3f tip = new Vector3f(0.0f, 0.0f, tipZ).rotate((Quaternionfc)laserRot);
        poseStack.pushPose();
        poseStack.translate(tip.x, tip.y, tip.z);
        poseStack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.laserIndicator());
        Matrix4f m = poseStack.last().pose();
        int ri = (int)(r * 255.0f);
        int gi = (int)(g * 255.0f);
        int bi = (int)(b * 255.0f);
        int ai = (int)(Mth.clamp((float)alpha, (float)0.0f, (float)1.0f) * 255.0f);
        float innerR = width * 2.0f;
        float outerR = width * 3.0f;
        int segments = 32;
        float step = (float)(Math.PI * 2 / (double)segments);
        for (i = 0; i < segments; ++i) {
            a1 = (float)i * step;
            a2 = (float)(i + 1) * step;
            x1i = Mth.cos((float)a1) * innerR;
            y1i = Mth.sin((float)a1) * innerR;
            x2i = Mth.cos((float)a2) * innerR;
            y2i = Mth.sin((float)a2) * innerR;
            x1o = Mth.cos((float)a1) * outerR;
            y1o = Mth.sin((float)a1) * outerR;
            x2o = Mth.cos((float)a2) * outerR;
            y2o = Mth.sin((float)a2) * outerR;
            vc.vertex(m, x1i, y1i, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x1o, y1o, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2o, y2o, 0.0f).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x1i, y1i, 0.0f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2o, y2o, 0.0f).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2i, y2i, 0.0f).color(ri, gi, bi, ai).uv(1.0f, 0.0f).uv2(0xF000F0).endVertex();
        }
        innerR = width * 0.6f;
        outerR = width * 1.0f;
        for (i = 0; i < segments; ++i) {
            a1 = (float)i * step;
            a2 = (float)(i + 1) * step;
            x1i = Mth.cos((float)a1) * innerR;
            y1i = Mth.sin((float)a1) * innerR;
            x2i = Mth.cos((float)a2) * innerR;
            y2i = Mth.sin((float)a2) * innerR;
            x1o = Mth.cos((float)a1) * outerR;
            y1o = Mth.sin((float)a1) * outerR;
            x2o = Mth.cos((float)a2) * outerR;
            y2o = Mth.sin((float)a2) * outerR;
            vc.vertex(m, x1i, y1i, 0.002f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x1o, y1o, 0.002f).color(ri, gi, bi, ai).uv(0.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2o, y2o, 0.002f).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x1i, y1i, 0.002f).color(ri, gi, bi, ai).uv(0.0f, 0.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2o, y2o, 0.002f).color(ri, gi, bi, ai).uv(1.0f, 1.0f).uv2(0xF000F0).endVertex();
            vc.vertex(m, x2i, y2i, 0.002f).color(ri, gi, bi, ai).uv(1.0f, 0.0f).uv2(0xF000F0).endVertex();
        }
        poseStack.popPose();
    }

    public boolean shouldRender(AttackIndicatorLaserEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(AttackIndicatorLaserEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/misc/white.png");
    }
}

