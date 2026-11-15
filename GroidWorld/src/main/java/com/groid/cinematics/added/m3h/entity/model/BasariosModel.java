package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.BasariosEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class BasariosModel extends GeoModel<BasariosEntity> {
   public ResourceLocation getAnimationResource(BasariosEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/basariosremaster.animation.json");
   }

   public ResourceLocation getModelResource(BasariosEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/basariosremaster.geo.json");
   }

   public ResourceLocation getTextureResource(BasariosEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(BasariosEntity animatable, long instanceId, AnimationState animationState) {
      // GROID 0.250: its look is BeastPose's last layer (added along the neck, wrapped, eased); set here it replaced the head's own animation

   }
}
