package com.groid.cinematics.added.soulslike.nightlord.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.soulslike.nightlord.client.EffectModel;
import com.groid.cinematics.added.soulslike.nightlord.entity.effect.EffectEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EffectRenderer
extends GeoEntityRenderer<EffectEntity> {
    public EffectRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new EffectModel());
        this.shadowRadius = 0.0f;
    }

    public void preRender(PoseStack poseStack, EffectEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (!isReRender) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp((float)partialTick, (float)animatable.yRotO, (float)animatable.getYRot())));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public RenderType getRenderType(EffectEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucentEmissive((ResourceLocation)texture);
    }

    public void renderRecursively(PoseStack poseStack, EffectEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, 0xF000F0, OverlayTexture.NO_OVERLAY, red, green, blue, alpha);
    }
}

