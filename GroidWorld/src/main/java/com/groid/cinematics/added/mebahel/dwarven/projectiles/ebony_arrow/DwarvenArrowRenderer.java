package com.groid.cinematics.added.mebahel.dwarven.projectiles.ebony_arrow;

import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtils;

@OnlyIn(Dist.CLIENT)
public class DwarvenArrowRenderer extends GeoEntityRenderer<DwarvenArrowEntity> {
   public DwarvenArrowRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DwarvenArrowModel());
   }

   public RenderType getRenderType(DwarvenArrowEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public void preRender(PoseStack poseStack, DwarvenArrowEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      poseStack.scale(1.25F, 1.25F, 1.25F);
      RenderUtils.faceRotation(poseStack, animatable, partialTick);
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }
}
