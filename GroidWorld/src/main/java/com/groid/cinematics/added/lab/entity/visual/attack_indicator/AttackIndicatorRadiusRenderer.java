/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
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
 */
package com.groid.cinematics.added.lab.entity.visual.attack_indicator;

import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

@OnlyIn(value=Dist.CLIENT)
public class AttackIndicatorRadiusRenderer
extends EntityRenderer<AttackIndicatorRadiusEntity> {
    public AttackIndicatorRadiusRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(AttackIndicatorRadiusEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        float radius = entity.getRadius();
        float windupProgress = ((float)entity.tickCount + partialTicks) / (float)entity.getDuration();
        windupProgress = Mth.clamp((float)windupProgress, (float)0.0f, (float)1.0f);
        float[] rgb = entity.getRGBColor();
        float fadeMultiplier = entity.getFadeMultiplier(partialTicks);
        float outerAlpha = entity.getOuterAlpha() * fadeMultiplier;
        float innerAlpha = entity.getInnerAlpha() * fadeMultiplier;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.05, 0.0);
        this.renderCircle(poseStack, bufferSource, radius, rgb[0], rgb[1], rgb[2], outerAlpha, packedLight, 0.0f);
        if (entity.isReverse()) {
            float innerRadius = radius * (1.0f - windupProgress);
            this.renderRing(poseStack, bufferSource, innerRadius, radius, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02f);
        } else {
            float fillRadius = radius * windupProgress;
            this.renderCircle(poseStack, bufferSource, fillRadius, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02f);
        }
        poseStack.popPose();
    }

    private void renderCircle(PoseStack poseStack, MultiBufferSource bufferSource, float radius, float r, float g, float b, float alpha, int packedLight, float yOffset) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        int segments = 64;
        float angleStep = (float)(Math.PI * 2 / (double)segments);
        int red = (int)(r * 255.0f);
        int green = (int)(g * 255.0f);
        int blue = (int)(b * 255.0f);
        int alphaInt = (int)(alpha * 255.0f);
        for (int i = 0; i < segments; ++i) {
            float angle1 = (float)i * angleStep;
            float angle2 = (float)(i + 1) * angleStep;
            float x1 = Mth.cos((float)angle1) * radius;
            float z1 = Mth.sin((float)angle1) * radius;
            float x2 = Mth.cos((float)angle2) * radius;
            float z2 = Mth.sin((float)angle2) * radius;
            vertexConsumer.vertex(matrix4f, 0.0f, yOffset, 0.0f).color(red, green, blue, alphaInt).uv(0.5f, 0.5f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x1, yOffset, z1).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x2, yOffset, z2).color(red, green, blue, alphaInt).uv(1.0f, 0.0f).uv2(packedLight).endVertex();
        }
    }

    private void renderRing(PoseStack poseStack, MultiBufferSource bufferSource, float innerRadius, float outerRadius, float r, float g, float b, float alpha, int packedLight, float yOffset) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        int segments = 64;
        float angleStep = (float)(Math.PI * 2 / (double)segments);
        int red = (int)(r * 255.0f);
        int green = (int)(g * 255.0f);
        int blue = (int)(b * 255.0f);
        int alphaInt = (int)(alpha * 255.0f);
        for (int i = 0; i < segments; ++i) {
            float angle1 = (float)i * angleStep;
            float angle2 = (float)(i + 1) * angleStep;
            float x1Inner = Mth.cos((float)angle1) * innerRadius;
            float z1Inner = Mth.sin((float)angle1) * innerRadius;
            float x2Inner = Mth.cos((float)angle2) * innerRadius;
            float z2Inner = Mth.sin((float)angle2) * innerRadius;
            float x1Outer = Mth.cos((float)angle1) * outerRadius;
            float z1Outer = Mth.sin((float)angle1) * outerRadius;
            float x2Outer = Mth.cos((float)angle2) * outerRadius;
            float z2Outer = Mth.sin((float)angle2) * outerRadius;
            vertexConsumer.vertex(matrix4f, x1Inner, yOffset, z1Inner).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x1Outer, yOffset, z1Outer).color(red, green, blue, alphaInt).uv(0.0f, 1.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x2Outer, yOffset, z2Outer).color(red, green, blue, alphaInt).uv(1.0f, 1.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x1Inner, yOffset, z1Inner).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x2Outer, yOffset, z2Outer).color(red, green, blue, alphaInt).uv(1.0f, 1.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x2Inner, yOffset, z2Inner).color(red, green, blue, alphaInt).uv(1.0f, 0.0f).uv2(packedLight).endVertex();
        }
    }

    public boolean shouldRender(AttackIndicatorRadiusEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(AttackIndicatorRadiusEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/block/white_concrete.png");
    }
}

