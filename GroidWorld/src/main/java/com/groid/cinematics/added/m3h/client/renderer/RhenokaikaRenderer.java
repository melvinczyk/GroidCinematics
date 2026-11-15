package com.groid.cinematics.added.m3h.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.m3h.entity.RhenokaikaEntity;
import com.groid.cinematics.added.m3h.entity.model.RhenokaikaModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RhenokaikaRenderer extends GeoEntityRenderer<RhenokaikaEntity> {
   public RhenokaikaRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new RhenokaikaModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.BeastPose.Layer<>(this));   // GROID 0.250: its pose (movement blend space, action, look), first
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 2.5F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: its trunk's width (was the whole wingspan and tail)
   }

   public RenderType getRenderType(RhenokaikaEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, RhenokaikaEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: BeastScale
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(RhenokaikaEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
