/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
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

import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorPathEntity;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
public class AttackIndicatorPathRenderer
extends EntityRenderer<AttackIndicatorPathEntity> {
    public AttackIndicatorPathRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(AttackIndicatorPathEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        float length = entity.getLength();
        float width = entity.getWidth();
        float windupProgress = ((float)entity.tickCount + partialTicks) / (float)entity.getDuration();
        windupProgress = Mth.clamp((float)windupProgress, (float)0.0f, (float)1.0f);
        float[] rgb = entity.getRGBColor();
        float fadeMultiplier = entity.getFadeMultiplier(partialTicks);
        float outerAlpha = entity.getOuterAlpha() * fadeMultiplier;
        float innerAlpha = entity.getInnerAlpha() * fadeMultiplier;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.05, 0.0);
        float rotationYaw = entity.shouldFollowDirection() ? -entityYaw : -entity.getFixedYaw();
        poseStack.mulPose(Axis.YP.rotationDegrees(rotationYaw));
        this.renderRectangle(poseStack, bufferSource, 0.0f, length, width, rgb[0], rgb[1], rgb[2], outerAlpha, packedLight, 0.0f);
        float fillLength = length * windupProgress;
        this.renderRectangle(poseStack, bufferSource, 0.0f, fillLength, width, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02f);
        poseStack.popPose();
    }

    private void renderRectangle(PoseStack poseStack, MultiBufferSource bufferSource, float startZ, float endZ, float width, float r, float g, float b, float alpha, int packedLight, float yOffset) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        int red = (int)(r * 255.0f);
        int green = (int)(g * 255.0f);
        int blue = (int)(b * 255.0f);
        int alphaInt = (int)(alpha * 255.0f);
        float halfWidth = width / 2.0f;
        float x1 = -halfWidth;
        float x2 = halfWidth;
        float z1 = startZ;
        float z2 = endZ;
        vertexConsumer.vertex(matrix4f, x1, yOffset, z1).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
        vertexConsumer.vertex(matrix4f, x1, yOffset, z2).color(red, green, blue, alphaInt).uv(0.0f, 1.0f).uv2(packedLight).endVertex();
        vertexConsumer.vertex(matrix4f, x2, yOffset, z2).color(red, green, blue, alphaInt).uv(1.0f, 1.0f).uv2(packedLight).endVertex();
        vertexConsumer.vertex(matrix4f, x1, yOffset, z1).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
        vertexConsumer.vertex(matrix4f, x2, yOffset, z2).color(red, green, blue, alphaInt).uv(1.0f, 1.0f).uv2(packedLight).endVertex();
        vertexConsumer.vertex(matrix4f, x2, yOffset, z1).color(red, green, blue, alphaInt).uv(1.0f, 0.0f).uv2(packedLight).endVertex();
    }

    public boolean shouldRender(AttackIndicatorPathEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(AttackIndicatorPathEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/block/white_concrete.png");
    }
}

