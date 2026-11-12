package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.SheltervenomEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SheltervenomModel extends GeoModel<SheltervenomEntity> {
   public ResourceLocation getAnimationResource(SheltervenomEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/shelter.animation.json");
   }

   public ResourceLocation getModelResource(SheltervenomEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/shelter.geo.json");
   }

   public ResourceLocation getTextureResource(SheltervenomEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
