package com.groid.cinematics.added.unnamed.entity.model;

import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class AnjanathModel extends GeoModel<AnjanathEntity> {
   public ResourceLocation getAnimationResource(AnjanathEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/um/anjanath.animation.json");
   }

   public ResourceLocation getModelResource(AnjanathEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/um/anjanath.geo.json");
   }

   public ResourceLocation getTextureResource(AnjanathEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/um/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(AnjanathEntity animatable, long instanceId, AnimationState animationState) {
      // GROID 0.250: its look is BeastPose's last layer (added along the neck, wrapped, eased); set here it replaced the head's own animation

   }
}
