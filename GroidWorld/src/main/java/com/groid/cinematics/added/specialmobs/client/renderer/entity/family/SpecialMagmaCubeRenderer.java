package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.LavaSlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MagmaCubeRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.MagmaCube;

public class SpecialMagmaCubeRenderer extends MagmaCubeRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public SpecialMagmaCubeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new SpecialMobOverlayLayer(this, new LavaSlimeModel(context.bakeLayer(SMModelLayers.MAGMA_CUBE_OUTER_LAYER))));
   }

   public ResourceLocation getTextureLocation(MagmaCube entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(MagmaCube entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale * (float)entity.getSize();
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
