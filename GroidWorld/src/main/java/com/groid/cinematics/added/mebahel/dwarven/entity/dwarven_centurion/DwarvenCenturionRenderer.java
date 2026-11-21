package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_centurion;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class DwarvenCenturionRenderer extends GeoEntityRenderer<DwemerCenturionEntity> {
   public DwarvenCenturionRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DwarvenCenturionModel());
      this.shadowRadius = 0.4F;
   }

   public RenderType getRenderType(DwemerCenturionEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public float getMotionAnimThreshold(DwemerCenturionEntity animatable) {
      return 0.008F;
   }
}
