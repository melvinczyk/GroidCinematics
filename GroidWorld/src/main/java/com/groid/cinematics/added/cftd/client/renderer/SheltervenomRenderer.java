package com.groid.cinematics.added.cftd.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.cftd.entity.SheltervenomEntity;
import com.groid.cinematics.added.cftd.entity.layer.SheltervenomLayer;
import com.groid.cinematics.added.cftd.entity.model.SheltervenomModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SheltervenomRenderer extends GeoEntityRenderer<SheltervenomEntity> {
   public SheltervenomRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new SheltervenomModel());
      this.shadowRadius = 0.1F;
      this.addRenderLayer(new SheltervenomLayer(this));
   }

   public RenderType getRenderType(SheltervenomEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, SheltervenomEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }
}
