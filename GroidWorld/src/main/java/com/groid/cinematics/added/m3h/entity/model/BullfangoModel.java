package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.BullfangoEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BullfangoModel extends GeoModel<BullfangoEntity> {
   public ResourceLocation getAnimationResource(BullfangoEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/bullfangoremaster.animation.json");
   }

   public ResourceLocation getModelResource(BullfangoEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/bullfangoremaster.geo.json");
   }

   public ResourceLocation getTextureResource(BullfangoEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }
}
