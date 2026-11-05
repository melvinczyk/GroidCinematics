package com.groid.cinematics.added.monsterexpansion.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.effect.HeavingGroundEffectEntity;

public class HeavingGroundRenderer extends EntityRenderer<HeavingGroundEffectEntity> {
   public HeavingGroundRenderer(EntityRendererProvider.Context pContext) {
      super(pContext);
   }

   public void render(HeavingGroundEffectEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
      BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
      float ageInTicks = (float)pEntity.tickCount + pPartialTick;
      float singleBlockAnimationDuration = (float)pEntity.animation_duration;
      Vec3 centerPos = pEntity.position();
      float MAX_HEAVE_HEIGHT = 1.0F;
      float RIPPLE_SPEED = 3.0F;

      for(int i = 0; i < pEntity.blocksToHeave.size(); ++i) {
         BlockPos pos = (BlockPos)pEntity.blocksToHeave.get(i);
         BlockState state = (BlockState)pEntity.blockStates.get(i);
         if (!state.isAir()) {
            double distanceFromCenter = Math.sqrt(pos.distSqr(BlockPos.containing(centerPos)));
            float delay = (float)distanceFromCenter * 3.0F;
            float effectiveAge = ageInTicks - delay;
            if (!(effectiveAge < 0.0F) && !(effectiveAge > singleBlockAnimationDuration)) {
               float progress = effectiveAge / singleBlockAnimationDuration;
               float heaveHeight = Mth.sin(progress * 3.1415927F) * 1.0F;
               pPoseStack.pushPose();
               pPoseStack.translate((double)pos.getX() - centerPos.x, (double)pos.getY() - centerPos.y + (double)heaveHeight + 0.009999999776482582D, (double)pos.getZ() - centerPos.z);
               int correctPackedLight = LevelRenderer.getLightColor(pEntity.level(), pos.above((int)Math.ceil((double)heaveHeight)));
               BakedModel bakedModel = blockRenderer.getBlockModel(state);
               RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);
               VertexConsumer vertexConsumer = pBuffer.getBuffer(renderType);
               int biomeColor = Minecraft.getInstance().getBlockColors().getColor(state, pEntity.level(), pos, 0);
               float r = (float)(biomeColor >> 16 & 255) / 255.0F;
               float g = (float)(biomeColor >> 8 & 255) / 255.0F;
               float b = (float)(biomeColor & 255) / 255.0F;
               blockRenderer.getModelRenderer().renderModel(pPoseStack.last(), vertexConsumer, state, bakedModel, r, g, b, correctPackedLight, OverlayTexture.NO_OVERLAY);
               pPoseStack.popPose();
            }
         }
      }

   }

   public ResourceLocation getTextureLocation(HeavingGroundEffectEntity pEntity) {
      return null;
   }
}
