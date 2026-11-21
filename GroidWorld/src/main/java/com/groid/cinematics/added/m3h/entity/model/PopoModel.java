package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.PopoEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PopoModel extends GeoModel<PopoEntity> {
   public ResourceLocation getAnimationResource(PopoEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/poporemaster.animation.json");
   }

   public ResourceLocation getModelResource(PopoEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/poporemaster.geo.json");
   }

   public ResourceLocation getTextureResource(PopoEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }
}
