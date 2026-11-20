package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.NightmareModel;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class NightmareRenderer extends GeoEntityRenderer<NightmareEntity> {
   public NightmareRenderer(EntityRendererProvider.Context context) {
      super(context, new NightmareModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 1.8F;
      this.withScale(1.15F);
      this.addRenderLayer(new NightmareRenderer.NightmareEmissiveLayer(this));
   }

   protected void applyRotations(NightmareEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);
      float bodyPitch = animatable.getBodyPitch(partialTick);
      if (bodyPitch != 0.0F) {
         float pivotY = animatable.getBbHeight() * 0.5F;
         poseStack.translate(0.0F, pivotY, 0.0F);
         poseStack.mulPose(Axis.XP.rotationDegrees(-bodyPitch));
         poseStack.translate(0.0F, -pivotY, 0.0F);
      }

   }

   protected float getDeathMaxRotation(NightmareEntity animatable) {
      return 0.0F;
   }

   private static final class NightmareEmissiveLayer extends GeoRenderLayer<NightmareEntity> {
      private NightmareEmissiveLayer(GeoEntityRenderer<NightmareEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, NightmareEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         RenderType emissiveType = RenderType.eyes(NightmareModel.emissiveTextureFor(animatable));
         VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
         this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType, emissiveBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
