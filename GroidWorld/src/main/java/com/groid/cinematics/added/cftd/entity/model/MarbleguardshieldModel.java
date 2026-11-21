package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.MarbleguardshieldEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MarbleguardshieldModel extends GeoModel<MarbleguardshieldEntity> {
   public ResourceLocation getAnimationResource(MarbleguardshieldEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/shield.animation.json");
   }

   public ResourceLocation getModelResource(MarbleguardshieldEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/shield.geo.json");
   }

   public ResourceLocation getTextureResource(MarbleguardshieldEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
