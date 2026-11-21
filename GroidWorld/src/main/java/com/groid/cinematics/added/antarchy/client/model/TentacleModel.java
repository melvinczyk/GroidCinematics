package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.kraken.TentacleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TentacleModel extends GeoModel<TentacleEntity> {
   public ResourceLocation getModelResource(TentacleEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/tentacle.geo.json");
   }

   public ResourceLocation getTextureResource(TentacleEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/tentacle.png");
   }

   public ResourceLocation getAnimationResource(TentacleEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/tenctacle.animation.json");
   }
}
