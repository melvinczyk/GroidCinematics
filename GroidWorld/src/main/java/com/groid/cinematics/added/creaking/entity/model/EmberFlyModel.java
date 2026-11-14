package com.groid.cinematics.added.creaking.entity.model;

import com.groid.cinematics.added.creaking.entity.EmberFlyEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EmberFlyModel extends GeoModel<EmberFlyEntity> {
   public ResourceLocation getAnimationResource(EmberFlyEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ck/vaska.animation.json");
   }

   public ResourceLocation getModelResource(EmberFlyEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ck/vaska.geo.json");
   }

   public ResourceLocation getTextureResource(EmberFlyEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ck/entities/" + entity.getTexture() + ".png");
   }
}
