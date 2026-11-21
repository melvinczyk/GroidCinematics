package com.groid.cinematics.added.unnamed.entity.model;

import com.groid.cinematics.added.unnamed.entity.RathalosEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class RathalosModel extends GeoModel<RathalosEntity> {
   public ResourceLocation getAnimationResource(RathalosEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/um/rathalos.animation.json");
   }

   public ResourceLocation getModelResource(RathalosEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/um/rathalos.geo.json");
   }

   public ResourceLocation getTextureResource(RathalosEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/um/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(RathalosEntity animatable, long instanceId, AnimationState animationState) {
      // GROID 0.250: its look is BeastPose's last layer (added along the neck, wrapped, eased); set here it replaced the head's own animation

   }
}
