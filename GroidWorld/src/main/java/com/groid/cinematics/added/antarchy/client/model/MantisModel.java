package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.MantisEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MantisModel extends GeoModel<MantisEntity> {
   public ResourceLocation getModelResource(MantisEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/mantis.geo.json");
   }

   public ResourceLocation getTextureResource(MantisEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/mantis.png");
   }

   public ResourceLocation getAnimationResource(MantisEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/mantis.animation.json");
   }
}
