package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.client.render.DevourerTailModel;
import com.groid.cinematics.added.devourer.client.render.DogDeathEffects;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import com.groid.cinematics.added.devourer.entity.segment.DevourerTailEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DevourerTailRenderer
extends GeoEntityRenderer<DevourerTailEntity> {
    public DevourerTailRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new DevourerTailModel());
        this.withScale(4.0f);
        this.shadowRadius = 0.0f;
    }

    public void render(DevourerTailEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (Phase2TransitionEffects.shouldHide(entity)) {
            return;
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    protected void applyRotations(DevourerTailEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        float yaw = Mth.rotLerp((float)partialTick, (float)animatable.yRotO, (float)animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick);
        poseStack.mulPose(Axis.XP.rotationDegrees(-animatable.getViewXRot(partialTick)));
    }

    public RenderType getRenderType(DevourerTailEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        if (DogDeathEffects.isDying()) {
            return RenderType.entityTranslucent((ResourceLocation)texture);
        }
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }

    public Color getRenderColor(DevourerTailEntity animatable, float partialTick, int packedLight) {
        if (DogDeathEffects.isDying()) {
            return Color.ofRGBA((float)1.0f, (float)1.0f, (float)1.0f, (float)DogDeathEffects.bodyAlpha());
        }
        return super.getRenderColor(animatable, partialTick, packedLight);
    }

    public int getPackedOverlay(DevourerTailEntity animatable, float u) {
        if (animatable.getHurtFlashTicks() > 0) {
            return OverlayTexture.pack((int)OverlayTexture.u((float)u), (int)OverlayTexture.v((boolean)true));
        }
        return super.getPackedOverlay(animatable, u);
    }

    public boolean shouldShowName(DevourerTailEntity entity) {
        return false;
    }
}

