package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.client.render.DevourerHeadModel;
import com.groid.cinematics.added.devourer.client.render.DogDeathEffects;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DevourerHeadRenderer
extends GeoEntityRenderer<DevourerHeadEntity> {
    public DevourerHeadRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new DevourerHeadModel());
        this.withScale(4.0f);
        this.shadowRadius = 2.75f;
    }

    public RenderType getRenderType(DevourerHeadEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        if (DogDeathEffects.isDying()) {
            return RenderType.entityTranslucent((ResourceLocation)texture);
        }
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }

    public Color getRenderColor(DevourerHeadEntity animatable, float partialTick, int packedLight) {
        if (DogDeathEffects.isDying()) {
            return Color.ofRGBA((float)1.0f, (float)1.0f, (float)1.0f, (float)DogDeathEffects.bodyAlpha());
        }
        return super.getRenderColor(animatable, partialTick, packedLight);
    }

    public void render(DevourerHeadEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (Phase2TransitionEffects.shouldHide(entity)) {
            return;
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    protected void applyRotations(DevourerHeadEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);
        poseStack.mulPose(Axis.XP.rotationDegrees(-animatable.getViewXRot(partialTick)));
    }
}

