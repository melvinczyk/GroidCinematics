package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class KrakenModel extends GeoModel<KrakenEntity> {
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/kraken_emissive.png");

   public ResourceLocation getModelResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/kraken.geo.json");
   }

   public ResourceLocation getTextureResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/kraken.png");
   }

   public ResourceLocation getAnimationResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/kraken.animation.json");
   }
}
