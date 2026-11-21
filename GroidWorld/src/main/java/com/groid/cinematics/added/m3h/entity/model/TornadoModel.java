package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.TornadoEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TornadoModel extends GeoModel<TornadoEntity> {
   public ResourceLocation getAnimationResource(TornadoEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/tornado.animation.json");
   }

   public ResourceLocation getModelResource(TornadoEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/tornado.geo.json");
   }

   public ResourceLocation getTextureResource(TornadoEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }
}
