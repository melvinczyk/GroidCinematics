/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.client.render.SkarrnModel;
import com.groid.cinematics.added.bestiary.entity.SkarrnCorpseEntity;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class SkarrnCorpseRenderer
extends EntityRenderer<SkarrnCorpseEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("bestiary", "textures/entity/skarrn.png");
    private final SkarrnModel model = new SkarrnModel();

    public SkarrnCorpseRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 1.6f;
    }

    public void render(SkarrnCorpseEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0f - e.getYRot()));
        float h = (float)e.hurtTime() - pt;
        if (h > 0.0f) {
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin((float)(h * 1.4f)) * h * 0.25f));
        }
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        this.model.setBroken(e.broken());
        this.model.poseCorpse();
        this.model.setPass(SkarrnModel.Pass.BODY);
        Draw.model((Model)this.model, pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)TEXTURE)), light, OverlayTexture.NO_OVERLAY, -1);
        this.model.setPass(SkarrnModel.Pass.ANTLERS);
        Draw.model((Model)this.model, pose, buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)TEXTURE)), light, OverlayTexture.NO_OVERLAY, -1);
        this.model.setPass(SkarrnModel.Pass.BODY);
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    public ResourceLocation getTextureLocation(SkarrnCorpseEntity e) {
        return TEXTURE;
    }
}

