package com.groid.cinematics.added.soulslike.nightlord.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.nightlord.client.NightLordRenderer;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class SharedGlowLayer
extends AutoGlowingGeoLayer<NightLordEntity> {
    private static final ResourceLocation BASE = com.groid.cinematics.added.soulslike.SoulsLikeBoot.res("textures/entity/night_lord.png");

    public SharedGlowLayer(GeoRenderer<NightLordEntity> renderer) {
        super(renderer);
    }

    protected RenderType getRenderType(NightLordEntity animatable) {
        boolean textureSetRunning = animatable.textureSet() != 0;
        return AutoGlowingTexture.getRenderType((ResourceLocation)(textureSetRunning ? BASE : this.getTextureResource(animatable)));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(PoseStack poseStack, NightLordEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        GeoRenderer geoRenderer = this.getRenderer();
        if (geoRenderer instanceof NightLordRenderer) {
            NightLordRenderer nl = (NightLordRenderer)geoRenderer;
            nl.setSharedGlowPass(true);
            try {
                super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
            }
            finally {
                nl.setSharedGlowPass(false);
            }
        } else {
            super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
        }
    }
}

