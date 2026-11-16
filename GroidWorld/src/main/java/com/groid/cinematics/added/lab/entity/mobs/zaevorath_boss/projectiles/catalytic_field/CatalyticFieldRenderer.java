/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_field;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_field.CatalyticFieldEntity;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(value=Dist.CLIENT)
public class CatalyticFieldRenderer
extends EntityRenderer<CatalyticFieldEntity> {
    private static final int SEGMENTS = 64;
    private static final float ANGLE_STEP = 0.09817477f;

    public CatalyticFieldRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(CatalyticFieldEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        if (entity.tickCount >= 20) {
            return;
        }
        float radius = entity.getRadius();
        float windupProgress = ((float)entity.tickCount + partialTicks) / 20.0f;
        windupProgress = Mth.clamp((float)windupProgress, (float)0.0f, (float)1.0f);
        float[] rgb = entity.getElementRGB();
        poseStack.pushPose();
        poseStack.translate(0.0, 0.05, 0.0);
        this.renderCircle(poseStack, bufferSource, radius, rgb[0], rgb[1], rgb[2], 0.2f, packedLight, 0.0f);
        float fillRadius = radius * windupProgress;
        this.renderCircle(poseStack, bufferSource, fillRadius, rgb[0], rgb[1], rgb[2], 0.35f, packedLight, 0.02f);
        poseStack.popPose();
    }

    private void renderCircle(PoseStack poseStack, MultiBufferSource bufferSource, float radius, float r, float g, float b, float alpha, int packedLight, float yOffset) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        int red = (int)(r * 255.0f);
        int green = (int)(g * 255.0f);
        int blue = (int)(b * 255.0f);
        int alphaInt = (int)(alpha * 255.0f);
        for (int i = 0; i < 64; ++i) {
            float angle1 = (float)i * 0.09817477f;
            float angle2 = (float)(i + 1) * 0.09817477f;
            float x1 = Mth.cos((float)angle1) * radius;
            float z1 = Mth.sin((float)angle1) * radius;
            float x2 = Mth.cos((float)angle2) * radius;
            float z2 = Mth.sin((float)angle2) * radius;
            vertexConsumer.vertex(matrix4f, 0.0f, yOffset, 0.0f).color(red, green, blue, alphaInt).uv(0.5f, 0.5f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x1, yOffset, z1).color(red, green, blue, alphaInt).uv(0.0f, 0.0f).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, x2, yOffset, z2).color(red, green, blue, alphaInt).uv(1.0f, 0.0f).uv2(packedLight).endVertex();
        }
    }

    public ResourceLocation getTextureLocation(CatalyticFieldEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/block/white_concrete.png");
    }
}

