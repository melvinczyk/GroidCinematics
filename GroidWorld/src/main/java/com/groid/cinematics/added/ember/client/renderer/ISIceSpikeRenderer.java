package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.ember.client.model.ModelISIceSpikeProjectile;
import com.groid.cinematics.added.ember.entity.ISIceSpikeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ISIceSpikeRenderer extends EntityRenderer<ISIceSpikeEntity> {
   private static final ResourceLocation texture = new ResourceLocation("groidcinematics:textures/ei/entities/isicespiketexture.png");
   private final ModelISIceSpikeProjectile model;

   public ISIceSpikeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.model = new ModelISIceSpikeProjectile(context.bakeLayer(ModelISIceSpikeProjectile.LAYER_LOCATION));
   }

   public void render(ISIceSpikeEntity entityIn, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
      VertexConsumer vb = bufferIn.getBuffer(RenderType.entityCutout(this.getTextureLocation(entityIn)));
      poseStack.pushPose();
      float yaw = Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot());
      float pitch = Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot());
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 180.0F));
      poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
      this.model.renderToBuffer(poseStack, vb, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      poseStack.popPose();
      super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
   }

   public ResourceLocation getTextureLocation(ISIceSpikeEntity entity) {
      return texture;
   }
}
