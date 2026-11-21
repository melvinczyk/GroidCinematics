package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.DeepdarkestspawnEntity;
import com.groid.cinematics.added.cftd.entity.layer.DeepdarkestspawnLayer;
import com.groid.cinematics.added.cftd.entity.model.DeepdarkestspawnModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeepdarkestspawnRenderer extends GeoEntityRenderer<DeepdarkestspawnEntity> {
   public DeepdarkestspawnRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DeepdarkestspawnModel());
      this.shadowRadius = 1.8F;
      this.addRenderLayer(new DeepdarkestspawnLayer(this));
   }

   public RenderType getRenderType(DeepdarkestspawnEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, DeepdarkestspawnEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 3.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(DeepdarkestspawnEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
