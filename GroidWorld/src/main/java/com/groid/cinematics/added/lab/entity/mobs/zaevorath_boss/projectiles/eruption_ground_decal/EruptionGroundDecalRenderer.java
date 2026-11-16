/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal.EruptionGroundDecalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class EruptionGroundDecalRenderer
extends EntityRenderer<EruptionGroundDecalEntity> {
    private static final ResourceLocation EMISSIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/eruption_ground_decal/eruption_ground_decal_layer.png");
    private static final float HALF_SIZE = 48.0f;

    public EruptionGroundDecalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(EruptionGroundDecalEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        int windupTime = entity.getWindupTime();
        float outroScale = 1.0f;
        if (entity.tickCount > windupTime) {
            float outroProgress = ((float)(entity.tickCount - windupTime) + partialTicks) / 8.0f;
            outroScale = 1.0f - Math.min(outroProgress, 1.0f);
        }
        if (outroScale <= 0.0f) {
            return;
        }
        poseStack.pushPose();
        poseStack.scale(0.0625f * outroScale, 0.0625f * outroScale, 0.0625f * outroScale);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 0.2);
        PoseStack.Pose pose = poseStack.last();
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        VertexConsumer emissiveConsumer = bufferSource.getBuffer(RenderType.eyes((ResourceLocation)EMISSIVE_TEXTURE));
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, -48.0f, 0.0f, 0.0f, 0.0f, 0xF000F0, 80, 20, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, -48.0f, 0.0f, 1.0f, 0.0f, 0xF000F0, 80, 20, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, 48.0f, 0.0f, 1.0f, 1.0f, 0xF000F0, 80, 20, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, 48.0f, 0.0f, 0.0f, 1.0f, 0xF000F0, 80, 20, 0);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 0.35);
        pose = poseStack.last();
        poseMatrix = pose.pose();
        normalMatrix = pose.normal();
        emissiveConsumer = bufferSource.getBuffer(RenderType.eyes((ResourceLocation)EMISSIVE_TEXTURE));
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, -48.0f, 0.0f, 0.0f, 0.0f, 0xF000F0, 180, 60, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, -48.0f, 0.0f, 1.0f, 0.0f, 0xF000F0, 180, 60, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, 48.0f, 0.0f, 1.0f, 1.0f, 0xF000F0, 180, 60, 0);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, 48.0f, 0.0f, 0.0f, 1.0f, 0xF000F0, 180, 60, 0);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 0.4);
        pose = poseStack.last();
        poseMatrix = pose.pose();
        normalMatrix = pose.normal();
        emissiveConsumer = bufferSource.getBuffer(RenderType.eyes((ResourceLocation)EMISSIVE_TEXTURE));
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, -48.0f, 0.0f, 0.0f, 0.0f, 0xF000F0, 255, 255, 255);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, -48.0f, 0.0f, 1.0f, 0.0f, 0xF000F0, 255, 255, 255);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0f, 48.0f, 0.0f, 1.0f, 1.0f, 0xF000F0, 255, 255, 255);
        this.vertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0f, 48.0f, 0.0f, 0.0f, 1.0f, 0xF000F0, 255, 255, 255);
        poseStack.popPose();
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    private void vertex(Matrix4f pose, Matrix3f normal, VertexConsumer vc, float x, float y, float z, float u, float v, int light, int r, int g, int b) {
        vc.vertex(pose, x, y, z).color(r, g, b, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0.0f, 1.0f, 0.0f).endVertex();
    }

    public ResourceLocation getTextureLocation(EruptionGroundDecalEntity entity) {
        return EMISSIVE_TEXTURE;
    }
}

