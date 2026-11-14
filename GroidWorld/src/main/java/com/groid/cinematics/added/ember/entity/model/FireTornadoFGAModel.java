package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.FireTornadoFGAEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FireTornadoFGAModel extends GeoModel<FireTornadoFGAEntity> {
   public ResourceLocation getAnimationResource(FireTornadoFGAEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/fgafiretornado.animation.json");
   }

   public ResourceLocation getModelResource(FireTornadoFGAEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/fgafiretornado.geo.json");
   }

   public ResourceLocation getTextureResource(FireTornadoFGAEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
