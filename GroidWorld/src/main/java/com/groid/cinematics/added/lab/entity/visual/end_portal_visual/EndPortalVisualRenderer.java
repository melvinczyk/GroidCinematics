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
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.lab.entity.visual.end_portal_visual;

import com.groid.cinematics.added.lab.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@OnlyIn(value=Dist.CLIENT)
public class EndPortalVisualRenderer
extends EntityRenderer<EndPortalVisualEntity> {
    private static final float[][] SPIRAL_LAYERS = new float[][]{{-0.55f, 0.38f, 0.016f, 4.2f, 0.0017f, 0.72f, 0.06f}, {-0.28f, 0.65f, 0.011f, 3.2f, 0.0013f, 0.68f, 0.35f}, {0.0f, 1.0f, 0.005f, 2.0f, 9.0E-4f, 0.55f, 0.9f}};
    private static final float[][] BG_LAYERS = new float[][]{{-0.88f, 0.76f, 0.002f, 0.55f, 0.12f}};
    private static final float[][] PULSE_RINGS = new float[][]{{0.88f, 0.13f, 0.018f, 0.0f, 0.008f}, {0.52f, 0.09f, 0.011f, 2.09f, 0.01f}};
    private static final float TWO_PI = (float)Math.PI * 2;

    public EndPortalVisualRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(EndPortalVisualEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float[] col;
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        float radius = entity.getRadius();
        float scale = entity.getScaleMultiplier(partialTicks);
        float alpha = entity.getAlphaMultiplier(partialTicks);
        if (alpha <= 0.01f) {
            return;
        }
        float gameTime = (float)entity.tickCount + partialTicks;
        float pr = entity.getColorR();
        float pg = entity.getColorG();
        float pb = entity.getColorB();
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        this.renderGradientBase(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalSky()), radius * 1.02f, alpha);
        for (float[] bg : BG_LAYERS) {
            col = this.portalColor(pr, pg, pb, bg[4]);
            this.renderBgDisc(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, bg, col[0], col[1], col[2], alpha, gameTime);
        }
        this.renderCenterGlow(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, pr, pg, pb, alpha, gameTime);
        for (float[] layer : SPIRAL_LAYERS) {
            col = this.portalColor(pr, pg, pb, layer[6]);
            this.renderSpiralDisc(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, layer, col[0], col[1], col[2], alpha, gameTime);
        }
        for (float[] ring : PULSE_RINGS) {
            this.renderPulseRing(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, ring, pr, pg, pb, alpha, gameTime);
        }
        this.renderEdgeBloom(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, pr, pg, pb, alpha, gameTime);
        poseStack.popPose();
    }

    private void renderGradientBase(PoseStack poseStack, VertexConsumer consumer, float radius, float alpha) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        int centerA = (int)(215.0f * Mth.clamp((float)alpha, (float)0.0f, (float)1.0f));
        int rings = 3;
        int seg = 36;
        float step = (float)Math.PI * 2 / (float)seg;
        int cr = 3;
        int cg = 8;
        int cb = 10;
        for (int ri = 0; ri < rings; ++ri) {
            float outerFrac = 1.0f - (float)ri / (float)rings;
            float innerFrac = 1.0f - (float)(ri + 1) / (float)rings;
            float outerRad = outerFrac * radius;
            float innerRad = innerFrac * radius;
            float tOuter = 1.0f - outerFrac;
            float tInner = 1.0f - innerFrac;
            tOuter = tOuter * tOuter * (3.0f - 2.0f * tOuter);
            tInner = tInner * tInner * (3.0f - 2.0f * tInner);
            int aiOuter = (int)((float)centerA * tOuter);
            int aiInner = (int)((float)centerA * tInner);
            for (int i = 0; i < seg; ++i) {
                float a1 = (float)i * step;
                float a2 = (float)(i + 1) * step;
                float cx1 = Mth.cos((float)a1);
                float sz1 = Mth.sin((float)a1);
                float cx2 = Mth.cos((float)a2);
                float sz2 = Mth.sin((float)a2);
                this.vtx(consumer, m, n, cx1 * outerRad, 0.0f, sz1 * outerRad, 0.5f, 0.5f, cr, cg, cb, aiOuter);
                this.vtx(consumer, m, n, cx1 * innerRad, 0.0f, sz1 * innerRad, 0.5f, 0.5f, cr, cg, cb, aiInner);
                this.vtx(consumer, m, n, cx2 * outerRad, 0.0f, sz2 * outerRad, 0.5f, 0.5f, cr, cg, cb, aiOuter);
                this.vtx(consumer, m, n, cx1 * innerRad, 0.0f, sz1 * innerRad, 0.5f, 0.5f, cr, cg, cb, aiInner);
                this.vtx(consumer, m, n, cx2 * innerRad, 0.0f, sz2 * innerRad, 0.5f, 0.5f, cr, cg, cb, aiInner);
                this.vtx(consumer, m, n, cx2 * outerRad, 0.0f, sz2 * outerRad, 0.5f, 0.5f, cr, cg, cb, aiOuter);
            }
        }
    }

    private void renderCenterGlow(PoseStack poseStack, VertexConsumer consumer, float radius, float pr, float pg, float pb, float alpha, float gameTime) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        float spin = gameTime * 0.003f;
        float inward = gameTime * 6.0E-4f;
        int cr = Math.min(255, (int)(pr * 255.0f * 2.5f));
        int cg = Math.min(255, (int)(pg * 255.0f * 2.5f));
        int cb = Math.min(255, (int)(pb * 255.0f * 2.5f));
        int coreAlpha = (int)(180.0f * Mth.clamp((float)alpha, (float)0.0f, (float)1.0f));
        float glowRadius = radius * 0.45f;
        int seg = 24;
        float uStep = 1.0f / (float)seg;
        float step = (float)Math.PI * 2 / (float)seg;
        float[] ringFracs = new float[]{0.0f, 0.44f, 1.0f};
        float[] alphaFracs = new float[]{0.92f, 0.6f, 0.0f};
        for (int ri = 0; ri < 2; ++ri) {
            float v1;
            float r0 = ringFracs[ri];
            float r1 = ringFracs[ri + 1];
            float rad0 = r0 * glowRadius;
            float rad1 = r1 * glowRadius;
            int aiI = (int)((float)coreAlpha * alphaFracs[ri]);
            int aiO = (int)((float)coreAlpha * alphaFracs[ri + 1]);
            float v0 = (r0 - inward) % 1.0f;
            if (v0 < 0.0f) {
                v0 += 1.0f;
            }
            if ((v1 = (r1 - inward) % 1.0f) < 0.0f) {
                v1 += 1.0f;
            }
            for (int si = 0; si < seg; ++si) {
                float a1 = (float)si / (float)seg;
                float ang1 = a1 * ((float)Math.PI * 2);
                float ang2 = ang1 + step;
                float uBase = (a1 + spin) % 1.0f;
                float uEnd = uBase + uStep;
                float x00 = Mth.cos((float)ang1) * rad0;
                float z00 = Mth.sin((float)ang1) * rad0;
                float x10 = Mth.cos((float)ang1) * rad1;
                float z10 = Mth.sin((float)ang1) * rad1;
                float x01 = Mth.cos((float)ang2) * rad0;
                float z01 = Mth.sin((float)ang2) * rad0;
                float x11 = Mth.cos((float)ang2) * rad1;
                float z11 = Mth.sin((float)ang2) * rad1;
                this.vtx(consumer, m, n, x00, -0.55f, z00, uBase, v0, cr, cg, cb, aiI);
                this.vtx(consumer, m, n, x10, -0.55f, z10, uBase, v1, cr, cg, cb, aiO);
                this.vtx(consumer, m, n, x01, -0.55f, z01, uEnd, v0, cr, cg, cb, aiI);
                this.vtx(consumer, m, n, x10, -0.55f, z10, uBase, v1, cr, cg, cb, aiO);
                this.vtx(consumer, m, n, x11, -0.55f, z11, uEnd, v1, cr, cg, cb, aiO);
                this.vtx(consumer, m, n, x01, -0.55f, z01, uEnd, v0, cr, cg, cb, aiI);
            }
        }
    }

    private void renderBgDisc(PoseStack poseStack, VertexConsumer consumer, float radius, float[] bg, float r, float g, float b, float alpha, float gameTime) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        float depthY = bg[0];
        float rot = gameTime * bg[2];
        float discR = radius * bg[1];
        int ri = Math.min(255, (int)(r * 255.0f * 3.5f));
        int gi = Math.min(255, (int)(g * 255.0f * 3.5f));
        int bi = Math.min(255, (int)(b * 255.0f * 3.5f));
        int ai = (int)(255.0f * Mth.clamp((float)(bg[3] * alpha), (float)0.0f, (float)1.0f));
        int rings = 2;
        int segments = 32;
        float uStep = 1.0f / (float)segments;
        for (int ri2 = 0; ri2 < rings; ++ri2) {
            float r0 = (float)ri2 / (float)rings;
            float r1 = (float)(ri2 + 1) / (float)rings;
            float rad0 = r0 * discR;
            float rad1 = r1 * discR;
            int aiI = (int)((float)ai * (0.08f + 0.92f * r0));
            int aiO = (int)((float)ai * (0.08f + 0.92f * r1));
            for (int si = 0; si < segments; ++si) {
                float a1 = (float)si / (float)segments;
                float ang1 = a1 * ((float)Math.PI * 2);
                float ang2 = ang1 + (float)Math.PI * 2 / (float)segments;
                float u00 = (a1 + rot) % 1.0f;
                float u01 = u00 + uStep;
                float x00 = Mth.cos((float)ang1) * rad0;
                float z00 = Mth.sin((float)ang1) * rad0;
                float x10 = Mth.cos((float)ang1) * rad1;
                float z10 = Mth.sin((float)ang1) * rad1;
                float x01 = Mth.cos((float)ang2) * rad0;
                float z01 = Mth.sin((float)ang2) * rad0;
                float x11 = Mth.cos((float)ang2) * rad1;
                float z11 = Mth.sin((float)ang2) * rad1;
                this.vtx(consumer, m, n, x00, depthY, z00, u00, r0, ri, gi, bi, aiI);
                this.vtx(consumer, m, n, x10, depthY, z10, u00, r1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x01, depthY, z01, u01, r0, ri, gi, bi, aiI);
                this.vtx(consumer, m, n, x10, depthY, z10, u00, r1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x11, depthY, z11, u01, r1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x01, depthY, z01, u01, r0, ri, gi, bi, aiI);
            }
        }
    }

    private void renderSpiralDisc(PoseStack poseStack, VertexConsumer consumer, float radius, float[] layer, float r, float g, float b, float alpha, float gameTime) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        float depthY = layer[0];
        float radScale = layer[1];
        float spiralT = layer[3];
        float discR = radius * radScale;
        float spinAngle = gameTime * layer[2];
        float inwardT = gameTime * layer[4];
        int ri = Math.min(255, (int)(r * 255.0f * 4.0f));
        int gi = Math.min(255, (int)(g * 255.0f * 4.0f));
        int bi = Math.min(255, (int)(b * 255.0f * 4.0f));
        int ai = (int)(255.0f * Mth.clamp((float)(layer[5] * alpha), (float)0.0f, (float)1.0f));
        int segments = Mth.clamp((int)((int)(48.0f * radScale)), (int)20, (int)48);
        float uAngStep = spiralT / (float)segments;
        int rings = 3;
        float ringStart = 0.12f;
        for (int ri2 = 0; ri2 < rings; ++ri2) {
            float v1;
            float r0 = ringStart + (float)ri2 / (float)rings * (1.0f - ringStart);
            float r1 = ringStart + (float)(ri2 + 1) / (float)rings * (1.0f - ringStart);
            float rad0 = r0 * discR;
            float rad1 = r1 * discR;
            float v0 = (r0 - inwardT) % 1.0f;
            if (v0 < 0.0f) {
                v0 += 1.0f;
            }
            if ((v1 = (r1 - inwardT) % 1.0f) < 0.0f) {
                v1 += 1.0f;
            }
            int aiI = (int)((float)ai * (0.05f + 0.95f * r0));
            int aiO = (int)((float)ai * (0.05f + 0.95f * r1));
            for (int si = 0; si < segments; ++si) {
                float a1 = (float)si / (float)segments;
                float ang1 = a1 * ((float)Math.PI * 2);
                float ang2 = ang1 + (float)Math.PI * 2 / (float)segments;
                float uBase0 = (a1 * spiralT + r0 * spiralT * 0.5f + spinAngle) % 1.0f;
                float uBase1 = (a1 * spiralT + r1 * spiralT * 0.5f + spinAngle) % 1.0f;
                float uEnd0 = uBase0 + uAngStep;
                float uEnd1 = uBase1 + uAngStep;
                float x00 = Mth.cos((float)ang1) * rad0;
                float z00 = Mth.sin((float)ang1) * rad0;
                float x10 = Mth.cos((float)ang1) * rad1;
                float z10 = Mth.sin((float)ang1) * rad1;
                float x01 = Mth.cos((float)ang2) * rad0;
                float z01 = Mth.sin((float)ang2) * rad0;
                float x11 = Mth.cos((float)ang2) * rad1;
                float z11 = Mth.sin((float)ang2) * rad1;
                this.vtx(consumer, m, n, x00, depthY, z00, uBase0, v0, ri, gi, bi, aiI);
                this.vtx(consumer, m, n, x10, depthY, z10, uBase1, v1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x01, depthY, z01, uEnd0, v0, ri, gi, bi, aiI);
                this.vtx(consumer, m, n, x10, depthY, z10, uBase1, v1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x11, depthY, z11, uEnd1, v1, ri, gi, bi, aiO);
                this.vtx(consumer, m, n, x01, depthY, z01, uEnd0, v0, ri, gi, bi, aiI);
            }
        }
    }

    private void renderPulseRing(PoseStack poseStack, VertexConsumer consumer, float radius, float[] ring, float pr, float pg, float pb, float alpha, float gameTime) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        float drift = gameTime * ring[4] % ring[0];
        float ringR = radius * (ring[0] - drift);
        if (ringR < radius * 0.05f) {
            return;
        }
        float rawPulse = 0.5f + 0.5f * Mth.sin((float)(gameTime * ring[2] + ring[3]));
        float pulse = rawPulse * rawPulse;
        float spin = gameTime * 0.007f;
        float hw = radius * ring[1] * 0.5f;
        int ri = Math.min(255, (int)(pr * 255.0f * 5.5f * pulse));
        int gi = Math.min(255, (int)(pg * 255.0f * 5.5f * pulse));
        int bi = Math.min(255, (int)(pb * 255.0f * 5.5f * pulse));
        int aiPeak = (int)(255.0f * Mth.clamp((float)(alpha * 0.78f * pulse), (float)0.0f, (float)1.0f));
        int aiFade = (int)((float)aiPeak * 0.03f);
        int segments = 48;
        float step = (float)Math.PI * 2 / (float)segments;
        float uStep = 1.0f / (float)segments;
        for (int i = 0; i < segments; ++i) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float u1 = (a1 / ((float)Math.PI * 2) + spin) % 1.0f;
            float u2 = u1 + uStep;
            float xi1 = Mth.cos((float)a1) * (ringR - hw);
            float zi1 = Mth.sin((float)a1) * (ringR - hw);
            float xm1 = Mth.cos((float)a1) * ringR;
            float zm1 = Mth.sin((float)a1) * ringR;
            float xo1 = Mth.cos((float)a1) * (ringR + hw);
            float zo1 = Mth.sin((float)a1) * (ringR + hw);
            float xi2 = Mth.cos((float)a2) * (ringR - hw);
            float zi2 = Mth.sin((float)a2) * (ringR - hw);
            float xm2 = Mth.cos((float)a2) * ringR;
            float zm2 = Mth.sin((float)a2) * ringR;
            float xo2 = Mth.cos((float)a2) * (ringR + hw);
            float zo2 = Mth.sin((float)a2) * (ringR + hw);
            this.vtx(consumer, m, n, xi1, 0.0f, zi1, u1, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0f, zm1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0f, zi2, u2, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0f, zm1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xm2, 0.0f, zm2, u2, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0f, zi2, u2, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0f, zm1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0f, zo1, u1, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm2, 0.0f, zm2, u2, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0f, zo1, u1, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xo2, 0.0f, zo2, u2, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm2, 0.0f, zm2, u2, 0.5f, ri, gi, bi, aiPeak);
        }
    }

    private void renderEdgeBloom(PoseStack poseStack, VertexConsumer consumer, float radius, float pr, float pg, float pb, float alpha, float gameTime) {
        Matrix4f m = poseStack.last().pose();
        Matrix3f n = poseStack.last().normal();
        float inner = radius * 0.82f;
        float peak = radius * 1.0f;
        float outer = radius * 1.22f;
        float pulse = 0.72f + 0.28f * Mth.sin((float)(gameTime * 0.011f));
        float spin = gameTime * 0.004f;
        int ri = Math.min(255, (int)(pr * 255.0f * 4.5f * pulse));
        int gi = Math.min(255, (int)(pg * 255.0f * 4.5f * pulse));
        int bi = Math.min(255, (int)(pb * 255.0f * 4.5f * pulse));
        int aiPeak = (int)(255.0f * Mth.clamp((float)(alpha * 0.88f * pulse), (float)0.0f, (float)1.0f));
        int aiFade = (int)((float)aiPeak * 0.02f);
        int segments = 48;
        float step = (float)Math.PI * 2 / (float)segments;
        float uStep = 1.0f / (float)segments;
        for (int i = 0; i < segments; ++i) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float u1 = (a1 / ((float)Math.PI * 2) + spin) % 1.0f;
            float u2 = u1 + uStep;
            float xi1 = Mth.cos((float)a1) * inner;
            float zi1 = Mth.sin((float)a1) * inner;
            float xp1 = Mth.cos((float)a1) * peak;
            float zp1 = Mth.sin((float)a1) * peak;
            float xo1 = Mth.cos((float)a1) * outer;
            float zo1 = Mth.sin((float)a1) * outer;
            float xi2 = Mth.cos((float)a2) * inner;
            float zi2 = Mth.sin((float)a2) * inner;
            float xp2 = Mth.cos((float)a2) * peak;
            float zp2 = Mth.sin((float)a2) * peak;
            float xo2 = Mth.cos((float)a2) * outer;
            float zo2 = Mth.sin((float)a2) * outer;
            this.vtx(consumer, m, n, xi1, 0.0f, zi1, u1, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xp1, 0.0f, zp1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0f, zi2, u2, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xp1, 0.0f, zp1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xp2, 0.0f, zp2, u2, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0f, zi2, u2, 0.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xp1, 0.0f, zp1, u1, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0f, zo1, u1, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xp2, 0.0f, zp2, u2, 0.5f, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0f, zo1, u1, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xo2, 0.0f, zo2, u2, 1.0f, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xp2, 0.0f, zp2, u2, 0.5f, ri, gi, bi, aiPeak);
        }
    }

    private float[] portalColor(float pr, float pg, float pb, float t) {
        float deepR = 0.005f + pr * 0.025f;
        float deepG = 0.005f + pg * 0.025f;
        float deepB = 0.005f + pb * 0.025f;
        float midR = 0.04f + pr * 0.2f;
        float midG = 0.04f + pg * 0.2f;
        float midB = 0.04f + pb * 0.2f;
        float surfR = pr * 0.52f;
        float surfG = pg * 0.52f;
        float surfB = pb * 0.52f;
        if (t < 0.5f) {
            float lt = t * 2.0f;
            return new float[]{Mth.lerp((float)lt, (float)deepR, (float)midR), Mth.lerp((float)lt, (float)deepG, (float)midG), Mth.lerp((float)lt, (float)deepB, (float)midB)};
        }
        float lt = (t - 0.5f) * 2.0f;
        return new float[]{Mth.lerp((float)lt, (float)midR, (float)surfR), Mth.lerp((float)lt, (float)midG, (float)surfG), Mth.lerp((float)lt, (float)midB, (float)surfB)};
    }

    private void vtx(VertexConsumer c, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        c.vertex(m, x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(n, 0.0f, 1.0f, 0.0f).endVertex();
    }

    public boolean shouldRender(EndPortalVisualEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    public ResourceLocation getTextureLocation(EndPortalVisualEntity entity) {
        return ResourceLocation.withDefaultNamespace((String)"textures/entity/end_portal.png");
    }
}

