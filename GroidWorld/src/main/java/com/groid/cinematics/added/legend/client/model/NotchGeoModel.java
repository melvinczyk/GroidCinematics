package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.boss.NotchEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NotchGeoModel extends GeoModel<NotchEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/notch.geo.json");
   private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{new ResourceLocation("groidcinematics", "textures/lb/entity/notch.png"), new ResourceLocation("groidcinematics", "textures/lb/entity/notch_architect.png"), new ResourceLocation("groidcinematics", "textures/lb/entity/notch_creative.png")};
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/notch.animation.json");

   public ResourceLocation getModelResource(NotchEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(NotchEntity entity) {
      return TEXTURES[entity.getPhase().ordinal()];
   }

   public ResourceLocation getAnimationResource(NotchEntity entity) {
      return ANIMATIONS;
   }
}
