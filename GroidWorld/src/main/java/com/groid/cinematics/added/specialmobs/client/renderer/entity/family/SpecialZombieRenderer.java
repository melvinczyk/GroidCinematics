package com.groid.cinematics.added.specialmobs.client.renderer.entity.family;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobEyesLayer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobOverlayLayer;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public class SpecialZombieRenderer extends ZombieRenderer {
   private final float baseShadowRadius = this.shadowRadius;

   public SpecialZombieRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new SpecialMobEyesLayer(this));
      this.addLayer(new SpecialMobOverlayLayer(this, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR))));
   }

   public ResourceLocation getTextureLocation(Zombie entity) {
      return ((ISpecialMob)entity).getSpecialData().getTexture();
   }

   protected void scale(Zombie entity, PoseStack poseStack, float partialTick) {
      super.scale(entity, poseStack, partialTick);
      float scale = ((ISpecialMob)entity).getSpecialData().getRenderScale();
      this.shadowRadius = this.baseShadowRadius * scale;
      poseStack.scale(scale, scale, scale);
   }

   public float getBaseShadowRadius() {
      return this.baseShadowRadius;
   }
}
