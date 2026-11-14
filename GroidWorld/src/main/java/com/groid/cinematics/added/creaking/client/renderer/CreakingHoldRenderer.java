package com.groid.cinematics.added.creaking.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.layer.CreakingHoldLayer;
import com.groid.cinematics.added.creaking.entity.model.CreakingHoldModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CreakingHoldRenderer extends GeoEntityRenderer<CreakingHoldEntity> {
   public CreakingHoldRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new CreakingHoldModel());
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new CreakingHoldLayer(this));
   }

   public RenderType getRenderType(CreakingHoldEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, CreakingHoldEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.2F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }
}
