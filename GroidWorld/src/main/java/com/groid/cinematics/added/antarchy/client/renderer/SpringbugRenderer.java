package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.SpringbugModel;
import com.groid.cinematics.added.antarchy.entity.SpringbugEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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

public class SpringbugRenderer extends GeoEntityRenderer<SpringbugEntity> {
   public SpringbugRenderer(EntityRendererProvider.Context context) {
      super(context, new SpringbugModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 6.0F;
      this.addRenderLayer(new SpringbugRenderer.SpringbugEmissiveLayer(this));
   }

   public RenderType getRenderType(SpringbugEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return animatable.isCamouflaged() ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
   }

   public Color getRenderColor(SpringbugEntity animatable, float partialTick, int packedLight) {
      int alpha = Math.max(10, Math.min(255, Math.round(animatable.getVisualAlpha(partialTick) * 255.0F)));
      return Color.ofRGBA(255, 255, 255, alpha);
   }

   public void preRender(PoseStack poseStack, SpringbugEntity animatable, BakedGeoModel model, @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
      this.shadowRadius = animatable.isCamouflaged() ? 1.0F : 6.0F;
      if (animatable.isClingingToCeiling()) {
         poseStack.translate(0.0F, animatable.getBbHeight() + 0.05F, 0.0F);
         poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
      }

   }

   private static final class SpringbugEmissiveLayer extends GeoRenderLayer<SpringbugEntity> {
      private SpringbugEmissiveLayer(GeoEntityRenderer<SpringbugEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, SpringbugEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         RenderType emissiveType = animatable.isCamouflaged() ? RenderType.entityTranslucent(SpringbugModel.EMISSIVE_TEXTURE) : RenderType.eyes(SpringbugModel.EMISSIVE_TEXTURE);
         int alpha = Math.max(10, Math.min(255, Math.round(animatable.getVisualAlpha(partialTick) * 255.0F)));
         VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
         this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType, emissiveBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, (float)alpha / 255.0F);
      }
   }
}
