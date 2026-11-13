package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.boss.BlackBoneEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class BlackBoneGeoModel extends GeoModel<BlackBoneEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/blackbone.geo.json");
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/lb/entity/blackbone.png");
   private static final ResourceLocation TEXTURE_HELL = new ResourceLocation("groidcinematics", "textures/lb/entity/blackbone_hell.png");
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/blackbone.animation.json");

   public ResourceLocation getModelResource(BlackBoneEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(BlackBoneEntity entity) {
      return entity.getPhase() == BlackBoneEntity.Phase.HELLFIRE ? TEXTURE_HELL : TEXTURE;
   }

   public ResourceLocation getAnimationResource(BlackBoneEntity entity) {
      return ANIMATIONS;
   }

   public void setCustomAnimations(BlackBoneEntity animatable, long instanceId, AnimationState<BlackBoneEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      CoreGeoBone steed = this.getAnimationProcessor().getBone("steed");
      if (steed != null) {
         steed.setHidden(!animatable.isSteedShown());
      }

   }
}
