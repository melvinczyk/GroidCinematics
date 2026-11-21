package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.DeepdarkestspwansecondphaseEntity;
import com.groid.cinematics.added.cftd.entity.layer.DeepdarkestspwansecondphaseLayer;
import com.groid.cinematics.added.cftd.entity.model.DeepdarkestspwansecondphaseModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeepdarkestspwansecondphaseRenderer extends GeoEntityRenderer<DeepdarkestspwansecondphaseEntity> {
   public DeepdarkestspwansecondphaseRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DeepdarkestspwansecondphaseModel());
      this.shadowRadius = 1.8F;
      this.addRenderLayer(new DeepdarkestspwansecondphaseLayer(this));
   }

   public RenderType getRenderType(DeepdarkestspwansecondphaseEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, DeepdarkestspwansecondphaseEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 3.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(DeepdarkestspwansecondphaseEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
