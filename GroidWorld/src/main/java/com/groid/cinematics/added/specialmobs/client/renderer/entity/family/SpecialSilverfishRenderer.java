package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.SMModelLayers;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobEyesLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.SilverfishModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Silverfish;

public class SpecialSilverfishRenderer extends SilverfishRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public SpecialSilverfishRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new SpecialMobEyesLayer(this));
      this.addLayer(new SpecialMobOverlayLayer(this, new SilverfishModel(context.bakeLayer(SMModelLayers.SILVERFISH_OUTER_LAYER))));
   }

   public ResourceLocation getTextureLocation(Silverfish entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(Silverfish entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
