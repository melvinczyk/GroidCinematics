package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.AgonysoulEntity;
import com.groid.cinematics.added.cftd.entity.model.AgonysoulModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AgonysoulRenderer extends GeoEntityRenderer<AgonysoulEntity> {
   public AgonysoulRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new AgonysoulModel());
      this.shadowRadius = 0.5F;
   }

   public RenderType getRenderType(AgonysoulEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, AgonysoulEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 4.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(AgonysoulEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
