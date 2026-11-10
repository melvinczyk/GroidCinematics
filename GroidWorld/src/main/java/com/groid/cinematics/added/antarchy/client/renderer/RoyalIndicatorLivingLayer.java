package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.effect.JudgmentMarkAccess;
import com.groid.cinematics.added.antarchy.effect.RoyalEffectHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

public final class RoyalIndicatorLivingLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public RoyalIndicatorLivingLayer(RenderLayerParent<T, M> renderer) {
      super(renderer);
   }

   public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean var10003;
      boolean var10004;
      label16: {
         var10003 = RoyalEffectHooks.commandedHolder() != null && entity.hasEffect(RoyalEffectHooks.commandedHolder());
         if (entity instanceof JudgmentMarkAccess access) {
            if (access.antarchy$isJudgmentMarked()) {
               var10004 = true;
               break label16;
            }
         }

         var10004 = false;
      }

      RoyalIndicatorRenderer.render(poseStack, buffers, entity, var10003, var10004, ageInTicks);
   }
}
