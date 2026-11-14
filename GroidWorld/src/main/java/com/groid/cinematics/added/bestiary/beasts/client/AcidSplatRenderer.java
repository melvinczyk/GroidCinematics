/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.AcidSplat;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public class AcidSplatRenderer
extends EntityRenderer<AcidSplat> {
    private static final ResourceLocation[] TEX = new ResourceLocation[6];
    private static final ResourceLocation[] GLOW = new ResourceLocation[6];

    public AcidSplatRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0f;
    }

    public void render(AcidSplat e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        float t = (float)e.tickCount + pt;
        float spread = t < 4.0f ? Mth.sin((float)(t / 4.0f * 1.5707964f)) * 1.15f : (t < 8.0f ? 1.15f - 0.15f * (t - 4.0f) / 4.0f : 1.0f);
        float end = Mth.clamp((float)(((float)e.life() - t) / 20.0f), (float)0.0f, (float)1.0f);
        float s = e.size() * spread * (0.35f + 0.65f * end) / 2.0f;
        if (s <= 0.01f) {
            return;
        }
        int frame = e.tickCount / 3 % TEX.length;
        pose.pushPose();
        pose.translate(0.0, 0.03, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        AcidSplatRenderer.quad(pose.last().pose(), buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)TEX[frame])), s, light, (int)(255.0f * Math.min(1.0f, 0.4f + end)));
        AcidSplatRenderer.quad(pose.last().pose(), buf.getBuffer(RenderType.eyes((ResourceLocation)GLOW[frame])), s, 0xF00000, (int)(150.0f * end));
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    private static void quad(Matrix4f m, VertexConsumer v, float s, int light, int alpha) {
        int c = alpha << 24 | 0xFFFFFF;
        Vtx.of(v).addVertex(m, -s, 0.0f, -s).setColor(c).setUv(0.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 1.0f, 0.0f).end();
        Vtx.of(v).addVertex(m, -s, 0.0f, s).setColor(c).setUv(0.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 1.0f, 0.0f).end();
        Vtx.of(v).addVertex(m, s, 0.0f, s).setColor(c).setUv(1.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 1.0f, 0.0f).end();
        Vtx.of(v).addVertex(m, s, 0.0f, -s).setColor(c).setUv(1.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 1.0f, 0.0f).end();
    }

    public ResourceLocation getTextureLocation(AcidSplat e) {
        return TEX[0];
    }

    static {
        for (int i = 0; i < 6; ++i) {
            AcidSplatRenderer.TEX[i] = new ResourceLocation("bestiary", "textures/entity/acid_blob/splat_" + i + ".png");
            AcidSplatRenderer.GLOW[i] = new ResourceLocation("bestiary", "textures/entity/acid_blob/splat_glow_" + i + ".png");
        }
    }
}

