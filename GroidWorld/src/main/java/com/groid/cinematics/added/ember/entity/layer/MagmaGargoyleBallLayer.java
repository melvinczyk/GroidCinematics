package com.groid.cinematics.added.ember.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.ember.entity.MagmaGargoyleBallEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class MagmaGargoyleBallLayer extends GeoRenderLayer<MagmaGargoyleBallEntity> {
   private static final ResourceLocation LAYER = new ResourceLocation("groidcinematics", "textures/ei/entities/magmagargoyleballtextureemiss.png");

   public MagmaGargoyleBallLayer(GeoRenderer<MagmaGargoyleBallEntity> entityRenderer) {
      super(entityRenderer);
   }

   public void render(PoseStack poseStack, MagmaGargoyleBallEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      RenderType glowRenderType = RenderType.eyes(LAYER);
      this.getRenderer().reRender(this.getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowRenderType, bufferSource.getBuffer(glowRenderType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
   }
}
