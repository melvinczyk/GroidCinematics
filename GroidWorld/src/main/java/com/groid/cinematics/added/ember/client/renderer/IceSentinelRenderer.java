package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import com.groid.cinematics.added.ember.entity.layer.IceSentinelLayer;
import com.groid.cinematics.added.ember.entity.model.IceSentinelModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class IceSentinelRenderer extends GeoEntityRenderer<IceSentinelEntity> {
   public IceSentinelRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new IceSentinelModel());
      this.shadowRadius = 1.5F;
      this.addRenderLayer(new IceSentinelLayer(this));
      this.addRenderLayer(new IceSentinelShieldLayer(this));
   }

   public RenderType getRenderType(IceSentinelEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, IceSentinelEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(IceSentinelEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
