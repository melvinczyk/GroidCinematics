package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.basilisk.BasiliskEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BasiliskModel extends GeoModel<BasiliskEntity> {
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/basilisk_emissive.png");

   public ResourceLocation getModelResource(BasiliskEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/basilisk.geo.json");
   }

   public ResourceLocation getTextureResource(BasiliskEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/basilisk.png");
   }

   public ResourceLocation getAnimationResource(BasiliskEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/basilisk.animation.json");
   }
}
