package com.groid.cinematics.added.mebahel.draugr.entity.draugr_overlord;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class DraugrOverlordRenderer extends GeoEntityRenderer<DraugrOverlordEntity> {
   public DraugrOverlordRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DraugrOverlordModel());
      this.shadowRadius = 0.65F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   public RenderType getRenderType(DraugrOverlordEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public float getMotionAnimThreshold(DraugrOverlordEntity animatable) {
      return 0.008F;
   }
}
