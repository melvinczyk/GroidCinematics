package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.ManticoreEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ManticoreModel extends GeoModel<ManticoreEntity> {
   public ResourceLocation getModelResource(ManticoreEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/manticore.geo.json");
   }

   public ResourceLocation getTextureResource(ManticoreEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/manticore.png");
   }

   public ResourceLocation getAnimationResource(ManticoreEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/manticore.animation.json");
   }
}
