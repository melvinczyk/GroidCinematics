package com.groid.cinematics.added.mebahel.draugr.entity.draugr_scourge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrScourgeEntity;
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
public class DraugrScourgeRenderer extends GeoEntityRenderer<DraugrScourgeEntity> {
   public DraugrScourgeRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DraugrScourgeModel());
      this.shadowRadius = 0.45F;
      this.addRenderLayer(new DraugrScourgePotionLayer(this));
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   public RenderType getRenderType(DraugrScourgeEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public void preRender(PoseStack poseStack, DraugrScourgeEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      float s = animatable.getDraugrScale();
      this.scaleWidth = s;
      this.scaleHeight = s;
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
   }

   public float getMotionAnimThreshold(DraugrScourgeEntity animatable) {
      return 0.008F;
   }
}
