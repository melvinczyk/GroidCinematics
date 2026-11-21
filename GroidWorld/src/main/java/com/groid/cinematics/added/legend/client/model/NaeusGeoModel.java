package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.boss.NaeusEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class NaeusGeoModel extends GeoModel<NaeusEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/naeus.geo.json");
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/lb/entity/naeus.png");
   private static final ResourceLocation TEXTURE_DREAD = new ResourceLocation("groidcinematics", "textures/lb/entity/naeus_dread.png");
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/naeus.animation.json");

   public ResourceLocation getModelResource(NaeusEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(NaeusEntity entity) {
      return entity.getPhase() == NaeusEntity.Phase.DREAD ? TEXTURE_DREAD : TEXTURE;
   }

   public ResourceLocation getAnimationResource(NaeusEntity entity) {
      return ANIMATIONS;
   }

   public void setCustomAnimations(NaeusEntity animatable, long instanceId, AnimationState<NaeusEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      CoreGeoBone crown = this.getAnimationProcessor().getBone("crown");
      if (crown != null) {
         crown.setHidden(animatable.getPhase() == NaeusEntity.Phase.DUELIST);
      }

   }
}
