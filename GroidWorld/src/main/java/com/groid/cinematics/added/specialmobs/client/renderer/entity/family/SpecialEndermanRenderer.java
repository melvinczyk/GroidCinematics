package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobEyesLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.EnderMan;

public class SpecialEndermanRenderer extends EndermanRenderer {
   private final float baseShadowRadius;

   public SpecialEndermanRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.layers.removeIf((layer) -> layer instanceof EnderEyesLayer);
      this.baseShadowRadius = this.shadowRadius;
      this.addLayer(new SpecialMobEyesLayer(this));
      this.addLayer(new SpecialMobOverlayLayer(this, new EndermanModel(context.bakeLayer(SMModelLayers.ENDERMAN_OUTER_LAYER))));
   }

   public ResourceLocation getTextureLocation(EnderMan entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(EnderMan entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
