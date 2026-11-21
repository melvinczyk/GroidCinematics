package com.groid.cinematics.added.monsterexpansion.entity.client;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;

public class SkrytheTailCutLayer<T extends SkrytheEntity, M extends SkrytheModel<T>> extends RenderLayer<T, M> {
   private static final ResourceLocation ENRAGED_EYES = MonsterExpansion.id("textures/entity/skrythe_tailcut_layer.png");

   public SkrytheTailCutLayer(RenderLayerParent<T, M> pRenderer) {
      super(pRenderer);
   }

   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (entity.isTailCut()) {
         VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(ENRAGED_EYES));
         int fullBright = 15728640;
         ((SkrytheModel)this.getParentModel()).renderToBuffer(poseStack, vertexConsumer, fullBright, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      }

   }
}
