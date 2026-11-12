package com.groid.cinematics.added.morebosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity;
import com.groid.cinematics.added.morebosses.entity.model.CopperMonstrosityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CopperMonstrosityRenderer extends GeoEntityRenderer<CopperMonstrosityEntity> {
   public CopperMonstrosityRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new CopperMonstrosityModel());
      this.shadowRadius = 4.0F;
   }

   public RenderType getRenderType(CopperMonstrosityEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, CopperMonstrosityEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.5F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(CopperMonstrosityEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
