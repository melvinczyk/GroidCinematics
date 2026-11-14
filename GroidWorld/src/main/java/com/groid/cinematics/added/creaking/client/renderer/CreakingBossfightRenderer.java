package com.groid.cinematics.added.creaking.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.entity.layer.CreakingBossfightLayer;
import com.groid.cinematics.added.creaking.entity.model.CreakingBossfightModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CreakingBossfightRenderer extends GeoEntityRenderer<CreakingBossfightEntity> {
   public CreakingBossfightRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new CreakingBossfightModel());
      this.shadowRadius = 0.7F;
      this.addRenderLayer(new CreakingBossfightLayer(this));
   }

   public RenderType getRenderType(CreakingBossfightEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, CreakingBossfightEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.4F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(CreakingBossfightEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
