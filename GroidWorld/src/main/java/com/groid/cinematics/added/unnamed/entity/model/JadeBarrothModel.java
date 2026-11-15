package com.groid.cinematics.added.unnamed.entity.model;

import com.groid.cinematics.added.unnamed.entity.JadeBarrothEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class JadeBarrothModel extends GeoModel<JadeBarrothEntity> {
   public ResourceLocation getAnimationResource(JadeBarrothEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/um/barroth.animation.json");
   }

   public ResourceLocation getModelResource(JadeBarrothEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/um/barroth.geo.json");
   }

   public ResourceLocation getTextureResource(JadeBarrothEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/um/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(JadeBarrothEntity animatable, long instanceId, AnimationState animationState) {
      // GROID 0.250: its look is BeastPose's last layer (added along the neck, wrapped, eased); set here it replaced the head's own animation

   }
}
