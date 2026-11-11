package com.groid.cinematics.added.mebahel.draugr.entity.draugr_wight;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrWightEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class DraugrWightRenderer extends GeoEntityRenderer<DraugrWightEntity> {
   public DraugrWightRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DraugrWightModel());
      this.shadowRadius = 0.45F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
      this.addRenderLayer(new DraugrWightPotionLayer(this));
   }

   public RenderType getRenderType(DraugrWightEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public void preRender(PoseStack poseStack, DraugrWightEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float s = animatable.getDraugrScale();
      this.scaleWidth = s;
      this.scaleHeight = s;
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   public float getMotionAnimThreshold(DraugrWightEntity animatable) {
      return 0.008F;
   }
}
