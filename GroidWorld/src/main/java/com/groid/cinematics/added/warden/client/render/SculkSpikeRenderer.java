package com.groid.cinematics.added.warden.client.render;

import com.groid.cinematics.added.warden.client.WRModelLayers;
import com.groid.cinematics.added.warden.client.model.SculkSpikeModel;
import com.groid.cinematics.added.warden.entity.SculkSpike;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SculkSpikeRenderer extends EntityRenderer<SculkSpike> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/entity/wr/sculk_spike.png");
   private final SculkSpikeModel model;

   public SculkSpikeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.model = new SculkSpikeModel(context.bakeLayer(WRModelLayers.SCULK_SPIKE));
   }

   public void render(SculkSpike entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      float progress = entity.getAnimationProgress(partialTicks);
      if (progress > 0.0F) {
         poseStack.pushPose();
         poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
         poseStack.scale(-1.0F, -1.0F, 1.0F);
         poseStack.translate(0.0D, -1.501D, 0.0D);
         this.model.setupAnim(entity, progress, 0.0F, 0.0F, entity.getYRot(), 0.0F);
         VertexConsumer consumer = buffer.getBuffer(this.model.renderType(TEXTURE));
         this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
         poseStack.popPose();
      }

      super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
   }

   public ResourceLocation getTextureLocation(SculkSpike entity) {
      return TEXTURE;
   }
}
