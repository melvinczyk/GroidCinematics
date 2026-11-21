package com.groid.cinematics.added.specialmobs.client.renderer.entity.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSkeletonRenderer;
import com.groid.cinematics.added.specialmobs.entity.ai.INinja;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

public class NinjaSkeletonRenderer extends SpecialSkeletonRenderer {
   private final BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();

   public NinjaSkeletonRenderer(EntityRendererProvider.Context context, ModelLayerLocation layerLocation) {
      super(context, layerLocation);
   }

   public void render(AbstractSkeleton entity, float rotation, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      INinja ninja = (INinja)entity;
      BlockState disguiseBlock = ninja.getHiddenDragon();
      if (disguiseBlock == null) {
         super.render(entity, rotation, partialTicks, poseStack, buffer, packedLight);
      } else {
         this.shadowRadius = 0.0F;
         this.renderBlockDisguise(disguiseBlock, entity.blockPosition(), entity.level(), poseStack, buffer, entity.getRandom());
      }

   }

   private void renderBlockDisguise(BlockState block, BlockPos pos, LevelReader displayReader, PoseStack poseStack, MultiBufferSource buffer, RandomSource random) {
      poseStack.pushPose();
      poseStack.translate(-0.5D, 0.0D, -0.5D);
      this.blockRenderer.renderBatched(block, pos, displayReader, poseStack, buffer.getBuffer(RenderType.cutout()), false, random, ModelData.EMPTY, (RenderType)null);
      poseStack.popPose();
   }
}
