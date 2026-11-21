package com.groid.cinematics.added.mebahel.draugr.projectile;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostSpikeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class FrostSpikeProjectileModel extends GeoModel<FrostSpikeEntity> {
   public ResourceLocation getModelResource(FrostSpikeEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/frost_spike.geo.json");
   }

   public ResourceLocation getTextureResource(FrostSpikeEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/frost_spike.png");
   }

   public ResourceLocation getAnimationResource(FrostSpikeEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/venom_entity.animation.json");
   }
}
