package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.JawsEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class JawsModel extends GeoModel<JawsEntity> {
   public ResourceLocation getAnimationResource(JawsEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/jaws.animation.json");
   }

   public ResourceLocation getModelResource(JawsEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/jaws.geo.json");
   }

   public ResourceLocation getTextureResource(JawsEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
