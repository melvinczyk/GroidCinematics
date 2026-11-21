package com.groid.cinematics.added.specialmobs.client.renderer.entity.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.ArmoredBlazeLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.renderer.entity.BlazeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Blaze;

public class ArmoredBlazeRenderer extends BlazeRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public ArmoredBlazeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new SpecialMobOverlayLayer(this, new BlazeModel(context.bakeLayer(SMModelLayers.BLAZE_OUTER_LAYER))));
      this.addLayer(new ArmoredBlazeLayer(this, new BlazeModel(context.bakeLayer(SMModelLayers.BLAZE_OUTER_ARMOR_LAYER))));
   }

   public ResourceLocation getTextureLocation(Blaze entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(Blaze entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }
}
