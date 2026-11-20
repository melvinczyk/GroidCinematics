package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.EmperorScorpionModel;
import com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class EmperorScorpionRenderer extends GeoEntityRenderer<EmperorScorpionEntity> {
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("emperor_scorpion");
   private static final ResourceLocation GLIMMER_HARDEN_TEXTURE = GlimmerEchoRendering.texture("emperor_scorpion_harden");
   private final Map<Integer, EmperorScorpionRenderer.HardenTransitionState> transitions = new HashMap();

   public EmperorScorpionRenderer(EntityRendererProvider.Context context) {
      super(context, new EmperorScorpionModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 3.0F;
      this.addRenderLayer(new EmperorScorpionRenderer.EmperorScorpionHardenLayer(this));
      this.addRenderLayer(new EmperorScorpionRenderer.EmperorScorpionEmissiveLayer(this));
      this.addRenderLayer(new GlimmerEchoRendering.EmissiveLayer(this, GlimmerEchoRendering.emissiveTexture("emperor_scorpion")));
   }

   public ResourceLocation getTextureLocation(EmperorScorpionEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, super.getTextureLocation(animatable));
   }

   public Color getRenderColor(EmperorScorpionEntity animatable, float partialTick, int packedLight) {
      return GlimmerEchoRendering.renderColor(animatable, super.getRenderColor(animatable, partialTick, packedLight));
   }

   public void render(EmperorScorpionEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      this.updateTransition(entity);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
   }

   public RenderType getRenderType(EmperorScorpionEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return GlimmerEchoRendering.renderType(animatable, texture, RenderType.entityCutoutNoCull(texture));
   }

   protected float getDeathMaxRotation(EmperorScorpionEntity animatable) {
      return 0.0F;
   }

   private void updateTransition(EmperorScorpionEntity entity) {
      int phase = entity.getHardenPhaseIndex();
      EmperorScorpionRenderer.HardenTransitionState state = (EmperorScorpionRenderer.HardenTransitionState)this.transitions.computeIfAbsent(entity.getId(), (ignored) -> new EmperorScorpionRenderer.HardenTransitionState(phase, entity.tickCount));
      if (state.currentPhase != phase) {
         state.currentPhase = phase;
         state.transitionStartTick = entity.tickCount;
      } else if (phase == 0 && entity.tickCount - state.transitionStartTick > 12) {
         this.transitions.remove(entity.getId());
      }

   }

   private float getHardenAlpha(EmperorScorpionEntity entity, float partialTick) {
      EmperorScorpionRenderer.HardenTransitionState state = (EmperorScorpionRenderer.HardenTransitionState)this.transitions.get(entity.getId());
      if (state == null) {
         return 0.0F;
      } else {
         float elapsed = (float)(entity.tickCount - state.transitionStartTick) + partialTick;
         float var10000;
         switch (state.currentPhase) {
            case 2:
               var10000 = Math.max(0.0F, Math.min(1.0F, elapsed / 11.0F));
               break;
            case 3:
               var10000 = 1.0F;
               break;
            case 4:
               var10000 = Math.max(0.0F, Math.min(1.0F, 1.0F - elapsed / 20.0F));
               break;
            default:
               var10000 = 0.0F;
         }

         return var10000;
      }
   }

   private static final class EmperorScorpionEmissiveLayer extends GeoRenderLayer<EmperorScorpionEntity> {
      private EmperorScorpionEmissiveLayer(GeoEntityRenderer<EmperorScorpionEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, EmperorScorpionEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (!GlimmerEchoes.isGlimmerEcho(animatable)) {
            RenderType emissiveType = RenderType.eyes(EmperorScorpionModel.EMISSIVE_TEXTURE);
            VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
            this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType, emissiveBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private static final class EmperorScorpionHardenLayer extends GeoRenderLayer<EmperorScorpionEntity> {
      private EmperorScorpionHardenLayer(EmperorScorpionRenderer renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, EmperorScorpionEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         EmperorScorpionRenderer renderer = (EmperorScorpionRenderer)this.getRenderer();
         float alpha = renderer.getHardenAlpha(animatable, partialTick);
         if (!(alpha <= 0.0F)) {
            if (GlimmerEchoes.isGlimmerEcho(animatable)) {
               alpha *= GlimmerEchoRendering.renderColor(animatable, Color.WHITE).getAlphaFloat();
            }

            ResourceLocation hardenTexture = GlimmerEchoRendering.textureLocation(animatable, EmperorScorpionRenderer.GLIMMER_HARDEN_TEXTURE, EmperorScorpionModel.HARDEN_TEXTURE);
            RenderType hardenType = RenderType.entityTranslucent(hardenTexture);
            VertexConsumer hardenBuffer = bufferSource.getBuffer(hardenType);
            this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, hardenType, hardenBuffer, partialTick, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, alpha);
         }
      }
   }

   private static final class HardenTransitionState {
      private int currentPhase;
      private int transitionStartTick;

      private HardenTransitionState(int currentPhase, int transitionStartTick) {
         this.currentPhase = currentPhase;
         this.transitionStartTick = transitionStartTick;
      }
   }
}
