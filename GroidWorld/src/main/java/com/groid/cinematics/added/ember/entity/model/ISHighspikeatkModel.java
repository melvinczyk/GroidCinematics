package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.ISHighspikeatkEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ISHighspikeatkModel extends GeoModel<ISHighspikeatkEntity> {
   public ResourceLocation getAnimationResource(ISHighspikeatkEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/ishighicespike.animation.json");
   }

   public ResourceLocation getModelResource(ISHighspikeatkEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/ishighicespike.geo.json");
   }

   public ResourceLocation getTextureResource(ISHighspikeatkEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
