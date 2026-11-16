/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field.CatalyticEruptionFieldEntity;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(value=Dist.CLIENT)
public class CatalyticEruptionFieldRenderer
extends EntityRenderer<CatalyticEruptionFieldEntity> {
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int SEGMENTS = 10;
    private static final float MAX_LINK_DISTANCE = 8.0f;
    private static final float MIN_LINK_DISTANCE = 0.15f;
    private static final float GROUND_OFFSET = 0.06f;
    private static final float CORE_WIDTH = 0.16f;
    private static final float GLOW_WIDTH = 0.55f;
    private static final float SHEET_HEIGHT = 0.75f;
    private static final float GLOW_INTENSITY = 0.3f;
    private static final int SHEET_LAYERS = 5;
    private static final float SHEET_TOP_FADE = 0.0f;

    public CatalyticEruptionFieldRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(CatalyticEruptionFieldEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float dz;
        float dy;
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        if (!entity.hasLink()) {
            return;
        }
        float intensity = entity.getLinkIntensity(partialTicks);
        if (intensity <= 0.01f) {
            return;
        }
        Vec3 linkPos = entity.getLinkPosition();
        float dx = (float)(linkPos.x - entity.getX());
        float length = Mth.sqrt((float)(dx * dx + (dy = (float)(linkPos.y - entity.getY())) * dy + (dz = (float)(linkPos.z - entity.getZ())) * dz));
        if (length < 0.15f || length > 8.0f) {
            return;
        }
        float sideX = -dz / length;
        float sideZ = dx / length;
        float[] rgb = entity.getElementRGBPublic();
        float pulse = entity.getFlashPulse(partialTicks);
        if (pulse > 0.0f) {
            rgb = new float[]{Mth.lerp((float)pulse, (float)rgb[0], (float)Math.min(1.0f, rgb[0] + 0.5f)), Mth.lerp((float)pulse, (float)rgb[1], (float)Math.min(1.0f, rgb[1] + 0.5f)), Mth.lerp((float)pulse, (float)rgb[2], (float)Math.min(1.0f, rgb[2] + 0.5f))};
            intensity = Mth.lerp((float)pulse, (float)intensity, (float)1.0f);
        }
        poseStack.pushPose();
        VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.swordCut());
        Matrix4f matrix = poseStack.last().pose();
        this.drawGroundRibbon(vc, matrix, dx, dy, dz, sideX, sideZ, 0.55f, rgb, intensity * 0.3f);
        this.drawSheet(vc, matrix, dx, dy, dz, rgb, intensity * 0.3f);
        this.drawGroundRibbon(vc, matrix, dx, dy, dz, sideX, sideZ, 0.16f, rgb, intensity);
        poseStack.popPose();
    }

    private void drawGroundRibbon(VertexConsumer vc, Matrix4f matrix, float dx, float dy, float dz, float sideX, float sideZ, float width, float[] rgb, float intensity) {
        int b;
        int g;
        int r = CatalyticEruptionFieldRenderer.toByte(rgb[0] * intensity);
        if (r + (g = CatalyticEruptionFieldRenderer.toByte(rgb[1] * intensity)) + (b = CatalyticEruptionFieldRenderer.toByte(rgb[2] * intensity)) == 0) {
            return;
        }
        float half = width * 0.5f;
        for (int i = 0; i < 10; ++i) {
            float t0 = (float)i / 10.0f;
            float t1 = (float)(i + 1) / 10.0f;
            float x0 = dx * t0;
            float y0 = dy * t0 + 0.06f;
            float z0 = dz * t0;
            float x1 = dx * t1;
            float y1 = dy * t1 + 0.06f;
            float z1 = dz * t1;
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0 - sideX * half, y0, z0 - sideZ * half, 0.0f, 0.0f, r, g, b);
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1 - sideX * half, y1, z1 - sideZ * half, 0.0f, 1.0f, r, g, b);
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1 + sideX * half, y1, z1 + sideZ * half, 1.0f, 1.0f, r, g, b);
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0 - sideX * half, y0, z0 - sideZ * half, 0.0f, 0.0f, r, g, b);
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1 + sideX * half, y1, z1 + sideZ * half, 1.0f, 1.0f, r, g, b);
            CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0 + sideX * half, y0, z0 + sideZ * half, 1.0f, 0.0f, r, g, b);
        }
    }

    private void drawSheet(VertexConsumer vc, Matrix4f matrix, float dx, float dy, float dz, float[] rgb, float intensity) {
        int bb;
        int gb;
        int rb = CatalyticEruptionFieldRenderer.toByte(rgb[0] * intensity);
        if (rb + (gb = CatalyticEruptionFieldRenderer.toByte(rgb[1] * intensity)) + (bb = CatalyticEruptionFieldRenderer.toByte(rgb[2] * intensity)) == 0) {
            return;
        }
        int rt = CatalyticEruptionFieldRenderer.toByte(rgb[0] * intensity * 0.0f);
        int gt = CatalyticEruptionFieldRenderer.toByte(rgb[1] * intensity * 0.0f);
        int bt = CatalyticEruptionFieldRenderer.toByte(rgb[2] * intensity * 0.0f);
        for (int i = 0; i < 10; ++i) {
            float t0 = (float)i / 10.0f;
            float t1 = (float)(i + 1) / 10.0f;
            float x0 = dx * t0;
            float y0 = dy * t0 + 0.06f;
            float z0 = dz * t0;
            float x1 = dx * t1;
            float y1 = dy * t1 + 0.06f;
            float z1 = dz * t1;
            for (int layer = 0; layer < 5; ++layer) {
                float f0 = (float)layer / 5.0f;
                float f1 = (float)(layer + 1) / 5.0f;
                float h0 = 0.75f * f0;
                float h1 = 0.75f * f1;
                int r0 = CatalyticEruptionFieldRenderer.lerpByte(rb, rt, f0);
                int g0 = CatalyticEruptionFieldRenderer.lerpByte(gb, gt, f0);
                int b0 = CatalyticEruptionFieldRenderer.lerpByte(bb, bt, f0);
                int r1 = CatalyticEruptionFieldRenderer.lerpByte(rb, rt, f1);
                int g1 = CatalyticEruptionFieldRenderer.lerpByte(gb, gt, f1);
                int b1 = CatalyticEruptionFieldRenderer.lerpByte(bb, bt, f1);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0, y0 + h0, z0, 0.0f, 0.0f, r0, g0, b0);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1, y1 + h0, z1, 0.0f, 1.0f, r0, g0, b0);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1, y1 + h1, z1, 1.0f, 1.0f, r1, g1, b1);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0, y0 + h0, z0, 0.0f, 0.0f, r0, g0, b0);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x1, y1 + h1, z1, 1.0f, 1.0f, r1, g1, b1);
                CatalyticEruptionFieldRenderer.vertex(vc, matrix, x0, y0 + h1, z0, 1.0f, 0.0f, r1, g1, b1);
            }
        }
    }

    private static int lerpByte(int from, int to, float t) {
        return (int)Mth.lerp((float)t, (float)from, (float)to);
    }

    private static void vertex(VertexConsumer vc, Matrix4f matrix, float x, float y, float z, float u, float v, int r, int g, int b) {
        vc.vertex(matrix, x, y, z).color(r, g, b, 255).uv(u, v).uv2(0xF000F0).endVertex();
    }

    private static int toByte(float value) {
        return (int)(Mth.clamp((float)value, (float)0.0f, (float)1.0f) * 255.0f);
    }

    public boolean shouldRender(CatalyticEruptionFieldEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(CatalyticEruptionFieldEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/misc/white.png");
    }
}

