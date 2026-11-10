package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.SpitBugEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SpitBugModel extends GeoModel<SpitBugEntity> {
   public ResourceLocation getModelResource(SpitBugEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/spit_bug.geo.json");
   }

   public ResourceLocation getTextureResource(SpitBugEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/spit_bug.png");
   }

   public ResourceLocation getAnimationResource(SpitBugEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/spit_bug.animation.json");
   }
}
