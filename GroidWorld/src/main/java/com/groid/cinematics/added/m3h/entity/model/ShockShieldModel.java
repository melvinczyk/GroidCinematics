package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.ShockShieldEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ShockShieldModel extends GeoModel<ShockShieldEntity> {
   public ResourceLocation getAnimationResource(ShockShieldEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/khezushockshield.animation.json");
   }

   public ResourceLocation getModelResource(ShockShieldEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/khezushockshield.geo.json");
   }

   public ResourceLocation getTextureResource(ShockShieldEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }
}
