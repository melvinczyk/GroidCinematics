package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.SpringbugEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SpringbugModel extends GeoModel<SpringbugEntity> {
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/springbug_emissive.png");

   public ResourceLocation getModelResource(SpringbugEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/springbug.geo.json");
   }

   public ResourceLocation getTextureResource(SpringbugEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/springbug.png");
   }

   public ResourceLocation getAnimationResource(SpringbugEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/springbug.animation.json");
   }
}
