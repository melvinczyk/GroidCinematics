package com.groid.cinematics.added.monsterexpansion.entity.client;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.DistortionOrbProjectile;

public class DistortionOrbRenderer extends EntityRenderer<DistortionOrbProjectile> {
   private static final ResourceLocation TEXTURE = MonsterExpansion.id("textures/entity/distortion_orb.png");
   private final DistortionOrbModel<DistortionOrbProjectile> model;

   public DistortionOrbRenderer(EntityRendererProvider.Context pContext) {
      super(pContext);
      this.model = new DistortionOrbModel(pContext.bakeLayer(DistortionOrbModel.LAYER_LOCATION));
   }

   public void render(DistortionOrbProjectile pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
      pPoseStack.pushPose();
      pPoseStack.scale(3.0F, 3.0F, 3.0F);
      VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(pEntity)));
      this.model.setupAnim(pEntity, 0.0F, 0.0F, (float)pEntity.tickCount + pPartialTick, 0.0F, 0.0F);
      this.model.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.75F);
      pPoseStack.popPose();
      super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
   }

   public ResourceLocation getTextureLocation(DistortionOrbProjectile pEntity) {
      return TEXTURE;
   }
}
