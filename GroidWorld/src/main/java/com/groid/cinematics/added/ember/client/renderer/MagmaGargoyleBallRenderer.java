package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.ember.entity.MagmaGargoyleBallEntity;
import com.groid.cinematics.added.ember.entity.layer.MagmaGargoyleBallLayer;
import com.groid.cinematics.added.ember.entity.model.MagmaGargoyleBallModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MagmaGargoyleBallRenderer extends GeoEntityRenderer<MagmaGargoyleBallEntity> {
   public MagmaGargoyleBallRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new MagmaGargoyleBallModel());
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new MagmaGargoyleBallLayer(this));
   }

   public RenderType getRenderType(MagmaGargoyleBallEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, MagmaGargoyleBallEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(MagmaGargoyleBallEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
