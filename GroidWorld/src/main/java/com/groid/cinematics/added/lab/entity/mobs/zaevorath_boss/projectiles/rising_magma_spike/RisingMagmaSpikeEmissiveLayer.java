/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.cache.object.BakedGeoModel
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.renderer.GeoRenderer
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class RisingMagmaSpikeEmissiveLayer
extends GeoRenderLayer<RisingMagmaSpikeEntity> {
    private static final ResourceLocation FIRE_TEXTURE = new ResourceLocation("traveloptics", "textures/entity/rising_magma_rocks/rising_magma_spike.png");
    private static final ResourceLocation ACID_TEXTURE = new ResourceLocation("traveloptics", "textures/entity/rising_magma_rocks/rising_acid_spike.png");

    public RisingMagmaSpikeEmissiveLayer(GeoRenderer<RisingMagmaSpikeEntity> entityRenderer) {
        super(entityRenderer);
    }

    public void render(PoseStack poseStack, RisingMagmaSpikeEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        RenderType glowRenderType = RenderType.eyes((ResourceLocation)this.getTextureForElement(animatable));
        this.getRenderer().reRender(this.getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowRenderType, bufferSource.getBuffer(glowRenderType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
    }

    private ResourceLocation getTextureForElement(RisingMagmaSpikeEntity entity) {
        return entity.getElement() == 0 ? ACID_TEXTURE : FIRE_TEXTURE;
    }
}

