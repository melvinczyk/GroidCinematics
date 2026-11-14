package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.ISIceBeamATKEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ISIceBeamATKModel extends GeoModel<ISIceBeamATKEntity> {
   public ResourceLocation getAnimationResource(ISIceBeamATKEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/isicebeamatk.animation.json");
   }

   public ResourceLocation getModelResource(ISIceBeamATKEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/isicebeamatk.geo.json");
   }

   public ResourceLocation getTextureResource(ISIceBeamATKEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
