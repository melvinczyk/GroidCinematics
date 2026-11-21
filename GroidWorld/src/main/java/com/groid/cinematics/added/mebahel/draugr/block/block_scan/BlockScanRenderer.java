package com.groid.cinematics.added.mebahel.draugr.block.block_scan;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.BlockScanEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.mojang.math.Axis;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class BlockScanRenderer extends GeoEntityRenderer<BlockScanEntity> {
   public BlockScanRenderer(EntityRendererProvider.Context ctx) {
      super(ctx, new BlockScanModel());
   }

   public void render(BlockScanEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      BlockState blockState = entity.getBlockState();
      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);
      poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
      poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
      poseStack.translate(-0.5D, -0.5D, -0.5D);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(blockState, poseStack, bufferSource, 15728640, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
   }
}
