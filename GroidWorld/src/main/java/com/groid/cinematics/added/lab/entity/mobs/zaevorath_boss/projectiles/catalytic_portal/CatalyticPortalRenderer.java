/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Camera
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_portal;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_portal.CatalyticPortalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CatalyticPortalRenderer
extends EntityRenderer<CatalyticPortalEntity> {
    private static final ResourceLocation PORTAL_TEXTURE = new ResourceLocation("traveloptics", "textures/entity/portal_round_color.png");
    private static final int FRAME_COUNT = 10;
    private static final int TICKS_PER_FRAME = 2;
    public static float PORTAL_SCALE = 2.0f;

    public CatalyticPortalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(CatalyticPortalEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        poseStack.pushPose();
        Camera camera = this.entityRenderDispatcher.camera;
        Vec3 cameraPos = camera.getPosition();
        Vec3 entityPos = entity.position();
        double dx = cameraPos.x - entityPos.x;
        double dz = cameraPos.z - entityPos.z;
        float angleToCamera = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        poseStack.mulPose(Axis.YP.rotationDegrees(-angleToCamera));
        int color = this.getElementColor(entity.getElement());
        this.renderPortal(poseStack, bufferSource, entity.tickCount, partialTicks, color);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    private void renderPortal(PoseStack poseStack, MultiBufferSource buffer, int animationTick, float partialTicks, int color) {
        poseStack.pushPose();
        float baseScale = 0.0625f;
        poseStack.scale(baseScale * PORTAL_SCALE, baseScale * PORTAL_SCALE, baseScale * PORTAL_SCALE);
        PoseStack.Pose pose = poseStack.last();
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        RenderType renderType = RenderType.eyes((ResourceLocation)PORTAL_TEXTURE);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        int anim = animationTick / 2 % 10;
        float uvMin = (float)anim / 10.0f;
        float uvMax = (float)(anim + 1) / 10.0f;
        float yOffset = -16.0f;
        this.vertex(poseMatrix, normalMatrix, consumer, -8.0f, yOffset, 0.0f, uvMin, 0.0f, color);
        this.vertex(poseMatrix, normalMatrix, consumer, 8.0f, yOffset, 0.0f, uvMax, 0.0f, color);
        this.vertex(poseMatrix, normalMatrix, consumer, 8.0f, 32.0f + yOffset, 0.0f, uvMax, 1.0f, color);
        this.vertex(poseMatrix, normalMatrix, consumer, -8.0f, 32.0f + yOffset, 0.0f, uvMin, 1.0f, color);
        poseStack.popPose();
    }

    private void vertex(Matrix4f pMatrix, Matrix3f pNormals, VertexConsumer pVertexBuilder, float pOffsetX, float pOffsetY, float pOffsetZ, float pTextureX, float pTextureY, int color) {
        int r = (color & 0xFF0000) >> 16;
        int g = (color & 0xFF00) >> 8;
        int b = color & 0xFF;
        pVertexBuilder.vertex(pMatrix, pOffsetX, pOffsetY, pOffsetZ).color(r, g, b, 255).uv(pTextureX, pTextureY).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0.0f, 0.0f, 1.0f).endVertex();
    }

    private int getElementColor(int element) {
        return switch (element) {
            case 1 -> 16739098;
            case 2 -> 7787765;
            default -> 9240327;
        };
    }

    public ResourceLocation getTextureLocation(CatalyticPortalEntity entity) {
        return PORTAL_TEXTURE;
    }
}

