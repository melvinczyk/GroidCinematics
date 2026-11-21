/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.RenderHelper
 *  com.groid.cinematics.added.lab.iron.RenderHelper$CustomerRenderType
 *  com.groid.cinematics.added.lab.iron.SpellRenderingHelper
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_strike;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_strike.CatalyticStrikeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.RenderHelper;
import com.groid.cinematics.added.lab.iron.SpellRenderingHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CatalyticStrikeRenderer
extends EntityRenderer<CatalyticStrikeEntity> {
    public CatalyticStrikeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public boolean shouldRender(CatalyticStrikeEntity pLivingEntity, Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
        return true;
    }

    public void render(CatalyticStrikeEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        float intensity;
        float radius;
        poseStack.pushPose();
        float[] rgb = entity.getElementRGB();
        float maxRadius = 2.5f;
        float minRadius = 0.002f;
        float impactRadius = 3.2f;
        float deltaTicks = (float)entity.tickCount + partialTicks;
        float deltaUV = -deltaTicks % 10.0f;
        float max = Mth.frac((float)(deltaUV * 0.2f - (float)Mth.floor((float)(deltaUV * 0.1f))));
        float min = -1.0f + max;
        float totalDuration = 18.0f;
        float progress = deltaTicks / totalDuration;
        if (progress < 0.75f) {
            float shrinkProgress = progress / 0.75f;
            shrinkProgress *= shrinkProgress;
            radius = Mth.clampedLerp((float)maxRadius, (float)minRadius, (float)shrinkProgress);
            intensity = shrinkProgress;
        } else {
            float expandProgress = (progress - 0.75f) / 0.25f;
            float easedExpand = 1.0f - (1.0f - expandProgress) * (1.0f - expandProgress) * (1.0f - expandProgress);
            radius = Mth.clampedLerp((float)minRadius, (float)impactRadius, (float)easedExpand);
            intensity = expandProgress < 0.7f ? 1.0f : 1.0f - (expandProgress - 0.7f) / 0.3f * 0.5f;
        }
        VertexConsumer inner = bufferSource.getBuffer(RenderHelper.CustomerRenderType.magic((ResourceLocation)SpellRenderingHelper.BEACON));
        float halfRadius = radius * 0.5f;
        float quarterRadius = halfRadius * 0.5f;
        float yMin = entity.onGround() ? 0.0f : Utils.findRelativeGroundLevel((Level)entity.level(), (Vec3)entity.position(), (int)8) - (float)entity.getY();
        for (int i = 0; i < 4; ++i) {
            int r = (int)(Mth.clamp((float)(rgb[0] * 0.8f * intensity), (float)0.0f, (float)1.0f) * 255.0f);
            int g = (int)(Mth.clamp((float)(rgb[1] * 0.8f * intensity), (float)0.0f, (float)1.0f) * 255.0f);
            int b = (int)(Mth.clamp((float)(rgb[2] * 0.8f * intensity), (float)0.0f, (float)1.0f) * 255.0f);
            int a = 255;
            Matrix4f poseMatrix = poseStack.last().pose();
            Matrix3f normalMatrix = poseStack.last().normal();
            inner.vertex(poseMatrix, -halfRadius, yMin, -halfRadius).color(r, g, b, a).uv(0.0f, min).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -halfRadius, yMin, halfRadius).color(r, g, b, a).uv(1.0f, min).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -halfRadius, 250.0f, halfRadius).color(r, g, b, a).uv(1.0f, max).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -halfRadius, 250.0f, -halfRadius).color(r, g, b, a).uv(0.0f, max).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            float coreR = Mth.clamp((float)(rgb[0] * 1.2f * intensity), (float)0.0f, (float)1.0f);
            float coreG = Mth.clamp((float)(rgb[1] * 1.2f * intensity), (float)0.0f, (float)1.0f);
            float coreB = Mth.clamp((float)(rgb[2] * 1.2f * intensity), (float)0.0f, (float)1.0f);
            int color = RenderHelper.colorf((float)coreR, (float)coreG, (float)coreB);
            inner.vertex(poseMatrix, -quarterRadius, yMin, -quarterRadius).color(color).uv(0.0f, min).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -quarterRadius, yMin, quarterRadius).color(color).uv(1.0f, min).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -quarterRadius, 250.0f, quarterRadius).color(color).uv(1.0f, max).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            inner.vertex(poseMatrix, -quarterRadius, 250.0f, -quarterRadius).color(color).uv(0.0f, max).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normalMatrix, 0.0f, 1.0f, 0.0f).endVertex();
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0f));
        }
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    public ResourceLocation getTextureLocation(CatalyticStrikeEntity entity) {
        return SpellRenderingHelper.BEACON;
    }
}

