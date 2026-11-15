package com.groid.cinematics.added.m3h.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.m3h.entity.BulldromeEntity;
import com.groid.cinematics.added.m3h.entity.model.BulldromeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BulldromeRenderer extends GeoEntityRenderer<BulldromeEntity> {
   public BulldromeRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new BulldromeModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.BeastPose.Layer<>(this));   // GROID 0.250: its pose (movement blend space, action, look), first
      this.shadowRadius = 1.1F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: its trunk's width (was the whole wingspan and tail)
   }

   public RenderType getRenderType(BulldromeEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, BulldromeEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: BeastScale
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(BulldromeEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
