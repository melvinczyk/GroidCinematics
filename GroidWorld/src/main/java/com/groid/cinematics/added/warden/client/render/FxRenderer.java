package com.groid.cinematics.added.warden.client.render;

import com.groid.cinematics.added.warden.entity.FxEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class FxRenderer<T extends FxEntity> extends GeoEntityRenderer<T> {
   private final boolean energy;

   public FxRenderer(EntityRendererProvider.Context context, String name, boolean energy) {
      super(context, new DefaultedEntityGeoModel(new ResourceLocation("groidcinematics", "wr/" + name)));
      this.energy = energy;
      this.shadowRadius = 0.0F;
      if (!energy) {
         this.addRenderLayer(new AutoGlowingGeoLayer(this));
      }

   }

   public RenderType getRenderType(T fx, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return this.energy ? RenderType.entityTranslucentEmissive(texture) : super.getRenderType(fx, texture, bufferSource, partialTick);
   }

   public Color getRenderColor(T fx, float partialTick, int packedLight) {
      return this.energy ? Color.ofRGBA(1.0F, 1.0F, 1.0F, fx.getAlpha(partialTick)) : super.getRenderColor(fx, partialTick, packedLight);
   }

   public void preRender(PoseStack poseStack, T fx, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      if (!isReRender) {
         poseStack.mulPose(Axis.YP.rotationDegrees(-fx.getYRot()));
         float pitch = fx.getFxPitch();
         if (pitch != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
         }

         float xz = fx.getScaleXZ();
         poseStack.scale(xz, fx.getScaleY(), xz);
      }

      super.preRender(poseStack, fx, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   protected int getBlockLightLevel(T fx, BlockPos pos) {
      return 15;
   }
}
