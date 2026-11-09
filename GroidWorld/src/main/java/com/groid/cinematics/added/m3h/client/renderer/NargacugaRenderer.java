package com.groid.cinematics.added.m3h.client.renderer;

import com.groid.cinematics.added.m3h.M3hBoot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.m3h.entity.NargacugaEntity;
import com.groid.cinematics.added.m3h.entity.model.NargacugaModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NargacugaRenderer extends GeoEntityRenderer<NargacugaEntity> {
   public NargacugaRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new NargacugaModel());
      this.shadowRadius = 2.5F * M3hBoot.SCALE;   // GROID: half the fitted box (M3hEntities)
   }

   public RenderType getRenderType(NargacugaEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, NargacugaEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = M3hBoot.SCALE;   // GROID: bigger
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(NargacugaEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
