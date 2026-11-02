package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.client.render.DogRenderTypes;
import com.groid.cinematics.added.devourer.entity.projectile.DogFireballEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public class DogFireballRenderer
extends EntityRenderer<DogFireballEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/devourer/entity/projectile/fireball.png");
    private static final int VOID = 656400;
    private static final int DEEP = 2625600;
    private static final int VIOLET = 7877320;
    private static final int MAGENTA = 15411400;
    private static final int CYAN = 5954815;
    private static final int CORE = 14809343;
    private static final int EMBERS = 7;

    public DogFireballRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(DogFireballEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float time = (float)entity.tickCount + partialTick;
        float pulse = 1.0f + 0.08f * Mth.sin((float)(time * 0.5f));
        float shimmer = 0.5f + 0.5f * Mth.sin((float)(time * 0.35f));
        VertexConsumer body = bufferSource.getBuffer(DogRenderTypes.VOID_BEAM);
        VertexConsumer glow = bufferSource.getBuffer(RenderType.lightning());
        poseStack.pushPose();
        poseStack.scale(pulse, pulse, pulse);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 5.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(time * 3.0f));
        int coreRgb = DogFireballRenderer.blend(5954815, 14809343, shimmer);
        DogFireballRenderer.drawCube(body, poseStack.last().pose(), 1.2f, coreRgb, 255);
        DogFireballRenderer.drawCube(glow, poseStack.last().pose(), 1.7f, coreRgb, 90);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.scale(pulse, pulse, pulse);
        poseStack.mulPose(Axis.YP.rotationDegrees(-time * 3.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(time * 2.0f));
        int shellRgb = DogFireballRenderer.blend(7877320, 15411400, shimmer);
        DogFireballRenderer.drawCube(body, poseStack.last().pose(), 2.0f, shellRgb, 150);
        DogFireballRenderer.drawCube(glow, poseStack.last().pose(), 2.3f, shellRgb, 45);
        poseStack.popPose();
        for (int i = 0; i < 7; ++i) {
            float r1 = DogFireballRenderer.hash(i, 1);
            float r2 = DogFireballRenderer.hash(i, 2);
            float orbit = time * (2.0f + r1 * 2.5f) + (float)i * 51.42857f;
            float tilt = (float)i * 1.3f + time * 0.03f;
            float radius = 2.5f + 0.6f * Mth.sin((float)(time * 0.2f + (float)i));
            float ox = radius * Mth.cos((float)(orbit * ((float)Math.PI / 180)));
            float oy = radius * 0.5f * Mth.sin((float)tilt);
            float oz = radius * Mth.sin((float)(orbit * ((float)Math.PI / 180)));
            poseStack.pushPose();
            poseStack.translate(ox, oy, oz);
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 6.0f + (float)i * 40.0f));
            poseStack.mulPose(Axis.XP.rotationDegrees(time * 4.0f));
            float half = 0.3f + 0.25f * r2;
            if (r1 < 0.3f) {
                DogFireballRenderer.drawCube(body, poseStack.last().pose(), half * 1.1f, 656400, 235);
            } else {
                int rgb = r2 > 0.7f ? 5954815 : (r1 > 0.6f ? 15411400 : 2625600);
                DogFireballRenderer.drawCube(body, poseStack.last().pose(), half, rgb, 230);
                DogFireballRenderer.drawCube(glow, poseStack.last().pose(), half * 1.4f, rgb, 70);
            }
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void drawCube(VertexConsumer c, Matrix4f pose, float half, int rgb, int alpha) {
        float n = -half;
        float p = half;
        DogFireballRenderer.face(c, pose, n, p, n, p, p, n, p, p, p, n, p, p, DogFireballRenderer.shade(rgb, 1.0f), alpha);
        DogFireballRenderer.face(c, pose, n, n, p, p, n, p, p, n, n, n, n, n, DogFireballRenderer.shade(rgb, 0.45f), alpha);
        DogFireballRenderer.face(c, pose, n, n, p, n, p, p, p, p, p, p, n, p, DogFireballRenderer.shade(rgb, 0.8f), alpha);
        DogFireballRenderer.face(c, pose, p, n, n, p, p, n, n, p, n, n, n, n, DogFireballRenderer.shade(rgb, 0.8f), alpha);
        DogFireballRenderer.face(c, pose, n, n, n, n, p, n, n, p, p, n, n, p, DogFireballRenderer.shade(rgb, 0.68f), alpha);
        DogFireballRenderer.face(c, pose, p, n, p, p, p, p, p, p, n, p, n, n, DogFireballRenderer.shade(rgb, 0.68f), alpha);
    }

    private static void face(VertexConsumer c, Matrix4f pose, float ax, float ay, float az, float bx, float by, float bz, float dx, float dy, float dz, float ex, float ey, float ez, int rgb, int alpha) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        c.vertex(pose, ax, ay, az).color(r, g, b, alpha).endVertex();
        c.vertex(pose, bx, by, bz).color(r, g, b, alpha).endVertex();
        c.vertex(pose, dx, dy, dz).color(r, g, b, alpha).endVertex();
        c.vertex(pose, ex, ey, ez).color(r, g, b, alpha).endVertex();
    }

    private static int shade(int rgb, float f) {
        int r = (int)((float)(rgb >> 16 & 0xFF) * f);
        int g = (int)((float)(rgb >> 8 & 0xFF) * f);
        int b = (int)((float)(rgb & 0xFF) * f);
        return r << 16 | g << 8 | b;
    }

    private static int blend(int from, int to, float f) {
        f = Mth.clamp((float)f, (float)0.0f, (float)1.0f);
        int r = (int)Mth.lerp((float)f, (float)(from >> 16 & 0xFF), (float)(to >> 16 & 0xFF));
        int g = (int)Mth.lerp((float)f, (float)(from >> 8 & 0xFF), (float)(to >> 8 & 0xFF));
        int b = (int)Mth.lerp((float)f, (float)(from & 0xFF), (float)(to & 0xFF));
        return r << 16 | g << 8 | b;
    }

    private static float hash(int a, int salt) {
        int h = a * 374761393 + salt * 668265263;
        h = (h ^ h >> 13) * 1274126177;
        h ^= h >> 16;
        return (float)(h & Integer.MAX_VALUE) / 2.1474836E9f;
    }

    public ResourceLocation getTextureLocation(DogFireballEntity entity) {
        return TEXTURE;
    }
}

