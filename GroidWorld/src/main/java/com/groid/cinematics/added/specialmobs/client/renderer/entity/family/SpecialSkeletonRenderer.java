package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobEyesLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

public class SpecialSkeletonRenderer extends SkeletonRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public SpecialSkeletonRenderer(EntityRendererProvider.Context context, ModelLayerLocation layerLocation) {
      super(context);
      this.addLayer(new SpecialMobEyesLayer(this));
      this.addLayer(new SpecialMobOverlayLayer(this, new SkeletonModel(context.bakeLayer(layerLocation))));
   }

   public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(AbstractSkeleton entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
