package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.AFGmeteorEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AFGmeteorModel extends GeoModel<AFGmeteorEntity> {
   public ResourceLocation getAnimationResource(AFGmeteorEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/fgameteor.animation.json");
   }

   public ResourceLocation getModelResource(AFGmeteorEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/fgameteor.geo.json");
   }

   public ResourceLocation getTextureResource(AFGmeteorEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
