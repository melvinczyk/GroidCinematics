package com.groid.cinematics.added.mebahel.draugr.entity.skeleton_warrior;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorHeadEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class SkeletonWarriorHeadRenderer extends GeoEntityRenderer<SkeletonWarriorHeadEntity> {
   public SkeletonWarriorHeadRenderer(EntityRendererProvider.Context renderManager) {
      super(renderManager, new SkeletonWarriorHeadModel());
      this.shadowRadius = 0.45F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   public RenderType getRenderType(SkeletonWarriorHeadEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public float getMotionAnimThreshold(SkeletonWarriorHeadEntity animatable) {
      return 0.008F;
   }
}
