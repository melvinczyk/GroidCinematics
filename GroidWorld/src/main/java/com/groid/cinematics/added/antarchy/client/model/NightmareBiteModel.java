package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareBiteEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightmareBiteModel extends GeoModel<NightmareBiteEntity> {
   private static final ResourceLocation PHASE_ONE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/vfx/nightmare_bite.png");
   private static final ResourceLocation PHASE_TWO_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/vfx/nightmare_bite_phase_2.png");

   public ResourceLocation getModelResource(NightmareBiteEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/nightmare_bite.geo.json");
   }

   public ResourceLocation getTextureResource(NightmareBiteEntity animatable) {
      return animatable.isPhaseTwo() ? PHASE_TWO_TEXTURE : PHASE_ONE_TEXTURE;
   }

   public ResourceLocation getAnimationResource(NightmareBiteEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/nightmare_bite.animation.json");
   }
}
