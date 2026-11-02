package com.groid.cinematics.added.soulslike.melkor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorClockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class MelkorClockGlowLayer
extends GeoRenderLayer<MelkorClockEntity> {
    private static final float GLOW_STRENGTH = 0.25f;

    public MelkorClockGlowLayer(GeoRenderer<MelkorClockEntity> renderer) {
        super(renderer);
    }

    public void render(PoseStack poseStack, MelkorClockEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        RenderType emissive = RenderType.entityTranslucentEmissive((ResourceLocation)this.getTextureResource(animatable));
        this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissive, bufferSource.getBuffer(emissive), partialTick, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 0.25f);
    }
}

