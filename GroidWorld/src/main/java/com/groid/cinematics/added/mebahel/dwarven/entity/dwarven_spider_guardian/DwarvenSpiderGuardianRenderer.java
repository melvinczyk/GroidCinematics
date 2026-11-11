package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_spider_guardian;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class DwarvenSpiderGuardianRenderer extends GeoEntityRenderer<DwemerSpiderGuardianEntity> {
   public DwarvenSpiderGuardianRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new DwarvenSpidersGuardianModel());
      this.shadowRadius = 0.32F;
   }

   public RenderType getRenderType(DwemerSpiderGuardianEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public float getMotionAnimThreshold(DwemerSpiderGuardianEntity animatable) {
      return 0.008F;
   }
}
