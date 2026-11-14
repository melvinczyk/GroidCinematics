package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.ember.entity.ISMissileProjectileEntity;
import com.groid.cinematics.added.ember.entity.layer.ISMissileProjectileLayer;
import com.groid.cinematics.added.ember.entity.model.ISMissileProjectileModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ISMissileProjectileRenderer extends GeoEntityRenderer<ISMissileProjectileEntity> {
   private static final float MISSILE_PIVOT_X_BLOCKS = 0.03125F;
   private static final float MISSILE_PIVOT_Y_BLOCKS = 0.875F;
   private static final float MISSILE_PIVOT_Z_BLOCKS = 0.0625F;

   public ISMissileProjectileRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new ISMissileProjectileModel());
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new ISMissileProjectileLayer(this));
   }

   public RenderType getRenderType(ISMissileProjectileEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   public void preRender(PoseStack poseStack, ISMissileProjectileEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float scale = 1.0F;
      this.scaleHeight = scale;
      this.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected void applyRotations(ISMissileProjectileEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);
      float visualPitch = animatable.getLerpedVisualPitch(partialTick);
      float visualRoll = animatable.getLerpedVisualRoll(partialTick);
      if (Math.abs(visualPitch) > 0.001F || Math.abs(visualRoll) > 0.001F) {
         poseStack.translate(0.03125F, 0.875F, 0.0625F);
         if (Math.abs(visualPitch) > 0.001F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(visualPitch));
         }

         if (Math.abs(visualRoll) > 0.001F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(visualRoll));
         }

         poseStack.translate(-0.03125F, -0.875F, -0.0625F);
      }

   }

   protected float getDeathMaxRotation(ISMissileProjectileEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
