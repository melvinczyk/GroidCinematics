package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.MissileSquidEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MissileSquidModel extends GeoModel<MissileSquidEntity> {
   public ResourceLocation getModelResource(MissileSquidEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/missile_squid.geo.json");
   }

   public ResourceLocation getTextureResource(MissileSquidEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/missile_squid.png");
   }

   public ResourceLocation getAnimationResource(MissileSquidEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/missile_squid.animation.json");
   }
}
