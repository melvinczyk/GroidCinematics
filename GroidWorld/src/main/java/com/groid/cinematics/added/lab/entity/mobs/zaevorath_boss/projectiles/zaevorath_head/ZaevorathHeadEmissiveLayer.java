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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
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

public class ZaevorathHeadEmissiveLayer
extends GeoRenderLayer<ZaevorathHeadEntity> {
    private static final ResourceLocation NATURE_LAYER = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_nature_layer.png");
    private static final ResourceLocation FIRE_LAYER = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_fire_layer.png");
    private static final ResourceLocation AQUA_LAYER = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_aqua_layer.png");

    public ZaevorathHeadEmissiveLayer(GeoRenderer<ZaevorathHeadEntity> entityRenderer) {
        super(entityRenderer);
    }

    public void render(PoseStack poseStack, ZaevorathHeadEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        ResourceLocation emissiveTexture = this.getEmissiveTextureForElement(animatable);
        RenderType glowRenderType = RenderType.eyes((ResourceLocation)emissiveTexture);
        this.getRenderer().reRender(this.getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowRenderType, bufferSource.getBuffer(glowRenderType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
    }

    private ResourceLocation getEmissiveTextureForElement(ZaevorathHeadEntity entity) {
        int element = entity.getElement();
        return switch (element) {
            case 1 -> FIRE_LAYER;
            case 2 -> AQUA_LAYER;
            default -> NATURE_LAYER;
        };
    }
}

