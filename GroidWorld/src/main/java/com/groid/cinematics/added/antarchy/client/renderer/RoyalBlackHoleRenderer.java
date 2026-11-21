package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.RoyalBlackHoleModel;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBlackHoleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RoyalBlackHoleRenderer extends GeoEntityRenderer<RoyalBlackHoleEntity> {
   public RoyalBlackHoleRenderer(EntityRendererProvider.Context context) {
      super(context, new RoyalBlackHoleModel());
      this.shadowRadius = 0.0F;
   }

   public void render(RoyalBlackHoleEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 1.5F * entity.visualGrowth();
      if (entity.isGravityInverted()) {
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
      }

      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, 15728880);
      poseStack.popPose();
   }

   public @Nullable RenderType getRenderType(RoyalBlackHoleEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getGeoModel().getTextureResource(animatable));
   }
}
