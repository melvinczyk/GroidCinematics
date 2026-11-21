package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialCreeperChargeLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobEyesLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class SpecialCreeperRenderer extends CreeperRenderer {
   private final float baseShadowRadius;

   public SpecialCreeperRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.layers.removeIf((layer) -> layer instanceof CreeperPowerLayer);
      this.baseShadowRadius = this.shadowRadius;
      this.addLayer(new SpecialMobEyesLayer(this));
      this.addLayer(new SpecialMobOverlayLayer(this, new CreeperModel(context.bakeLayer(SMModelLayers.CREEPER_OUTER_LAYER))));
      this.addLayer(new SpecialCreeperChargeLayer(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(Creeper entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(Creeper entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
