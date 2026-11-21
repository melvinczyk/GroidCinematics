package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.HerculesBeetleModel;
import com.groid.cinematics.added.antarchy.entity.HerculesBeetleEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class HerculesBeetleRenderer extends GeoEntityRenderer<HerculesBeetleEntity> {
   public HerculesBeetleRenderer(EntityRendererProvider.Context context) {
      super(context, new HerculesBeetleModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.addRenderLayer(new HerculesBeetleRenderer.HerculesBeetleEmissiveLayer(this));
      this.addRenderLayer(new GlimmerEchoRendering.EmissiveLayer(this, GlimmerEchoRendering.emissiveTexture("hercules_beetle")));
   }

   public RenderType getRenderType(HerculesBeetleEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return GlimmerEchoRendering.renderType(animatable, texture, super.getRenderType(animatable, texture, bufferSource, partialTick));
   }

   public Color getRenderColor(HerculesBeetleEntity animatable, float partialTick, int packedLight) {
      return GlimmerEchoRendering.renderColor(animatable, super.getRenderColor(animatable, partialTick, packedLight));
   }

   private static final class HerculesBeetleEmissiveLayer extends GeoRenderLayer<HerculesBeetleEntity> {
      private HerculesBeetleEmissiveLayer(GeoEntityRenderer<HerculesBeetleEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, HerculesBeetleEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (!GlimmerEchoes.isGlimmerEcho(animatable)) {
            RenderType emissiveType = RenderType.eyes(HerculesBeetleModel.EMISSIVE_TEXTURE);
            VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
            this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType, emissiveBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }
}
