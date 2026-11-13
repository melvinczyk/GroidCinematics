package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.boss.HerobrineEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HerobrineGeoModel extends GeoModel<HerobrineEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/herobrine.geo.json");
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/herobrine.animation.json");

   public ResourceLocation getModelResource(HerobrineEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(HerobrineEntity entity) {
      return entity.getPhaseTexture();
   }

   public ResourceLocation getAnimationResource(HerobrineEntity entity) {
      return ANIMATIONS;
   }
}
