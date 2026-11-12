package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.MarbleguardshieldrepairEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MarbleguardshieldrepairModel extends GeoModel<MarbleguardshieldrepairEntity> {
   public ResourceLocation getAnimationResource(MarbleguardshieldrepairEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/shield.animation.json");
   }

   public ResourceLocation getModelResource(MarbleguardshieldrepairEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/shield.geo.json");
   }

   public ResourceLocation getTextureResource(MarbleguardshieldrepairEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
