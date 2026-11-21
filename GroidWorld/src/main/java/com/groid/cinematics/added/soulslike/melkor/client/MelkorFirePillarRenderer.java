package com.groid.cinematics.added.soulslike.melkor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorEffectFrames;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorFirePillarModel;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFirePillarEntity;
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

public class MelkorFirePillarRenderer
extends GeoEntityRenderer<MelkorFirePillarEntity> {
    private static final String CRACKS_BONE = "fire_burst_cracks";

    public MelkorFirePillarRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new MelkorFirePillarModel());
        this.shadowRadius = 0.0f;
    }

    public void preRender(PoseStack poseStack, MelkorFirePillarEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (!isReRender) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp((float)partialTick, (float)animatable.yRotO, (float)animatable.getYRot())));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public RenderType getRenderType(MelkorFirePillarEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucentEmissive((ResourceLocation)texture);
    }

    public void renderRecursively(PoseStack poseStack, MelkorFirePillarEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (CRACKS_BONE.equals(bone.getName())) {
            RenderType cracks;
            int frame = MelkorEffectFrames.frameAt(animatable.cracksFrames(), animatable.age());
            renderType = cracks = RenderType.entityTranslucentEmissive((ResourceLocation)MelkorFirePillarModel.frameTexture(frame));
            buffer = bufferSource.getBuffer(cracks);
        }
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, 0xF000F0, OverlayTexture.NO_OVERLAY, red, green, blue, alpha);
    }
}

