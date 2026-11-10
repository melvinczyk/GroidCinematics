package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.OctopusBombEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class OctopusBombModel extends GeoModel<OctopusBombEntity> {
   public ResourceLocation getModelResource(OctopusBombEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/octopus_bomb.geo.json");
   }

   public ResourceLocation getTextureResource(OctopusBombEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/octopus_bomb.png");
   }

   public ResourceLocation getAnimationResource(OctopusBombEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/octopus_bomb.animation.json");
   }
}
