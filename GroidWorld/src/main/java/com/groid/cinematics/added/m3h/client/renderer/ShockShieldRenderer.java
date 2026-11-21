package com.groid.cinematics.added.m3h.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.m3h.entity.ShockShieldEntity;
import com.groid.cinematics.added.m3h.entity.layer.ShockShieldLayer;
import com.groid.cinematics.added.m3h.entity.model.ShockShieldModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ShockShieldRenderer extends GeoEntityRenderer<ShockShieldEntity> {
   public ShockShieldRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new ShockShieldModel());
      this.shadowRadius = 0.0F;
      this.addRenderLayer(new ShockShieldLayer(this));
   }

   public RenderType getRenderType(ShockShieldEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, ShockShieldEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.5F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(ShockShieldEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
