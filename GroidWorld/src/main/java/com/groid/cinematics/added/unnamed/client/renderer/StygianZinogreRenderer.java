package com.groid.cinematics.added.unnamed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.unnamed.entity.StygianZinogreEntity;
import com.groid.cinematics.added.unnamed.entity.model.StygianZinogreModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StygianZinogreRenderer extends GeoEntityRenderer<StygianZinogreEntity> {
   public StygianZinogreRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new StygianZinogreModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.BeastPose.Layer<>(this));   // GROID 0.250: its pose (movement blend space, action, look), first
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.addRenderLayer(new ZinogreAuraLayer<>(this, null, 0xFF3A4A));   // GROID 0.256: its (dragon) aura, charging and supercharged
      this.shadowRadius = 0.5F * com.groid.cinematics.added.beast.BeastScale.K;
   }

   public RenderType getRenderType(StygianZinogreEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, StygianZinogreEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.45F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: BeastScale
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }
}
