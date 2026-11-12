package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import com.groid.cinematics.added.cftd.entity.model.InjuredmarbleguardModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class InjuredmarbleguardRenderer extends GeoEntityRenderer<InjuredmarbleguardEntity> {
   public InjuredmarbleguardRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new InjuredmarbleguardModel());
      this.shadowRadius = 0.5F;
   }

   public RenderType getRenderType(InjuredmarbleguardEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, InjuredmarbleguardEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 2.4F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(InjuredmarbleguardEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
