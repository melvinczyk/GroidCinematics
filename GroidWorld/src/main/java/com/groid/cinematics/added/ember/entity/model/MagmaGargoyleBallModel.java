package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.MagmaGargoyleBallEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MagmaGargoyleBallModel extends GeoModel<MagmaGargoyleBallEntity> {
   public ResourceLocation getAnimationResource(MagmaGargoyleBallEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/magmagargoyleball.animation.json");
   }

   public ResourceLocation getModelResource(MagmaGargoyleBallEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/magmagargoyleball.geo.json");
   }

   public ResourceLocation getTextureResource(MagmaGargoyleBallEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
