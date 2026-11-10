package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.effect.JudgmentMarkAccess;
import com.groid.cinematics.added.antarchy.effect.RoyalEffectHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class RoyalIndicatorGeoLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
   public RoyalIndicatorGeoLayer(GeoRenderer<T> renderer) {
      super(renderer);
   }

   public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      if (animatable instanceof Entity entity) {
         if (entity instanceof LivingEntity living) {
            LivingEntity living;
            boolean var10003;
            boolean var10004;
            label20: {
               var10003 = RoyalEffectHooks.commandedHolder() != null && living.hasEffect(RoyalEffectHooks.commandedHolder());
               if (living instanceof JudgmentMarkAccess access) {
                  if (access.antarchy$isJudgmentMarked()) {
                     var10004 = true;
                     break label20;
                  }
               }

               var10004 = false;
            }

            RoyalIndicatorRenderer.render(poseStack, bufferSource, living, var10003, var10004, (float)living.tickCount + partialTick);
            return;
         }
      }

   }
}
