package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Optional;
import com.groid.cinematics.added.ember.entity.ISIceBeamATKEntity;
import com.groid.cinematics.added.ember.entity.layer.ISIceBeamATKLayer;
import com.groid.cinematics.added.ember.entity.model.ISIceBeamATKModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ISIceBeamATKRenderer extends GeoEntityRenderer<ISIceBeamATKEntity> {
   public ISIceBeamATKRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new ISIceBeamATKModel());
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new ISIceBeamATKLayer(this));
   }

   public RenderType getRenderType(ISIceBeamATKEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   protected void applyRotations(ISIceBeamATKEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);
      float pitch = animatable.getBeamPitch();
      poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
   }

   public void preRender(PoseStack poseStack, ISIceBeamATKEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      Optional<GeoBone> beambone = this.getGeoModel().getBone("beambone");
      if (beambone.isPresent()) {
         ((GeoBone)beambone.get()).setScaleZ(entity.getBeamLength());
      }

      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected float getDeathMaxRotation(ISIceBeamATKEntity entityLivingBaseIn) {
      return 0.0F;
   }
}
