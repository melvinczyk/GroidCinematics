package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.ShelterdespairEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ShelterdespairModel extends GeoModel<ShelterdespairEntity> {
   public ResourceLocation getAnimationResource(ShelterdespairEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/shelter.animation.json");
   }

   public ResourceLocation getModelResource(ShelterdespairEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/shelter.geo.json");
   }

   public ResourceLocation getTextureResource(ShelterdespairEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
