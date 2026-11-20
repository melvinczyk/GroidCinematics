package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.StratosharkModel;
import com.groid.cinematics.added.antarchy.entity.stratoshark.StratosharkEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class StratosharkRenderer extends GeoEntityRenderer<StratosharkEntity> {

   public StratosharkRenderer(EntityRendererProvider.Context context) {
      super(context, new StratosharkModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 0.6F;
      this.addRenderLayer(new StratosharkRenderer.StratosharkEmissiveLayer(this));
   }

   public RenderType getRenderType(StratosharkEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityCutoutNoCull(texture);
   }

   private static final class StratosharkEmissiveLayer extends GeoRenderLayer<StratosharkEntity> {
      private StratosharkEmissiveLayer(GeoEntityRenderer<StratosharkEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, StratosharkEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         RenderType emissiveType = RenderType.eyes(StratosharkModel.EMISSIVE_TEXTURE);
         VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
         this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType, emissiveBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
