package com.groid.cinematics.added.m3h.client.renderer;

import com.groid.cinematics.added.m3h.M3hBoot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.m3h.entity.BullfangoEntity;
import com.groid.cinematics.added.m3h.entity.model.BullfangoModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BullfangoRenderer extends GeoEntityRenderer<BullfangoEntity> {
   public BullfangoRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new BullfangoModel());
      this.shadowRadius = 0.75F * M3hBoot.SCALE;   // GROID: half the fitted box (M3hEntities)
   }

   public RenderType getRenderType(BullfangoEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, BullfangoEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = M3hBoot.SCALE;   // GROID: bigger
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(BullfangoEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
