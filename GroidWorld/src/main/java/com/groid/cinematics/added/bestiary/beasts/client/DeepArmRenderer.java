/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.DeepArm;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class DeepArmRenderer
extends EntityRenderer<DeepArm> {
    private static final String NAME = "deep_arm";
    private static final ResourceLocation TEX = BeastModel.texture("deep_arm");
    private static final int SEGS = 10;
    private final BeastModel<DeepArm> model;

    public DeepArmRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new BeastModel<DeepArm>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, DeepArmRenderer::pose);
        this.model.follow = 0.75f;
        this.shadowRadius = 0.0f;
    }

    public ResourceLocation getTextureLocation(DeepArm e) {
        return TEX;
    }

    public void render(DeepArm e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0f - Mth.rotLerp((float)pt, (float)e.yRotO, (float)e.getYRot())));
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        this.model.partialTick = pt;
        this.model.setupAnim(e, 0.0f, 0.0f, e.age(pt), 0.0f, 0.0f);
        Draw.model(this.model, pose, buf.getBuffer(this.model.renderType(TEX)), light, OverlayTexture.NO_OVERLAY, -1);
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    static void pose(BeastModel<?> m, DeepArm e, float age, float pt) {
        float up;
        if (!m.has("a0")) {
            return;
        }
        float t = e.age(pt);
        up = t < 20.0f ? 0.25f * DeepArmRenderer.ease(t / 20.0f) : t < 26.0f ? 0.25f + 0.75f * (1.0f - (float)Math.pow(1.0f - (t - 20.0f) / 6.0f, 3.0)) : 1.0f;
        if (t > 62.0f) {
            up = Math.min(up, 1.0f - DeepArmRenderer.ease((t - 62.0f) / 14.0f));
        }
        if (e.back() >= 0) {
            up = Math.min(up, 1.0f - DeepArmRenderer.ease((t - (float)e.back()) / 12.0f));
        }
        m.bone((String)"a0").y += (1.0f - up) * 170.0f;
        float rear = t < 46.0f ? 0.0f : (t < 53.0f ? DeepArmRenderer.ease((t - 46.0f) / 7.0f) : 0.0f);
        float slam = t < 53.0f ? 0.0f : DeepArmRenderer.ease((t - 54.0f + 1.0f) / 3.0f);
        float burst = t > 20.0f && t < 30.0f ? Mth.sin((float)((t - 20.0f) / 10.0f * (float)Math.PI)) : 0.0f;
        for (int i = 0; i < 10; ++i) {
            ModelPart p = m.bone("a" + i);
            float k = (float)i / 9.0f;
            float live = up * (1.0f - slam);
            float bend = i < 2 ? 0.25f : 1.0f;
            p.xRot += 0.06f * Mth.sin((float)(age * 0.16f - (float)i * 0.55f)) * live + 0.03f * k * live - 0.09f * rear * (0.5f + k) + 0.21f * slam * bend - 0.1f * burst * k;
            p.zRot += 0.04f * Mth.sin((float)(age * 0.11f - (float)i * 0.5f + 1.3f)) * live;
        }
    }
}

