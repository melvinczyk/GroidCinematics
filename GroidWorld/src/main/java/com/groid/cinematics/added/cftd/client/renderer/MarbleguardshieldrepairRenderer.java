package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.MarbleguardshieldrepairEntity;
import com.groid.cinematics.added.cftd.entity.model.MarbleguardshieldrepairModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MarbleguardshieldrepairRenderer extends GeoEntityRenderer<MarbleguardshieldrepairEntity> {
   public MarbleguardshieldrepairRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new MarbleguardshieldrepairModel());
      this.shadowRadius = 0.5F;
   }

   public RenderType getRenderType(MarbleguardshieldrepairEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, MarbleguardshieldrepairEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 5.5F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }
}
