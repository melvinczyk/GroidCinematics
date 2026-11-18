package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import net.minecraft.client.model.GhastModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Ghast;

public class SpecialGhastRenderer extends GhastRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public SpecialGhastRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new SpecialMobOverlayLayer(this, new GhastModel(context.bakeLayer(SMModelLayers.GHAST_OUTER_LAYER))));
   }

   public ResourceLocation getTextureLocation(Ghast entity) {
      SpecialMobData<?> data = ((ISpecialMob)entity).getSpecialData();
      return entity.isCharging() && data.getTextureAnimation() != null ? data.getTextureAnimation() : data.getTexture();
   }

   protected void scale(Ghast entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
