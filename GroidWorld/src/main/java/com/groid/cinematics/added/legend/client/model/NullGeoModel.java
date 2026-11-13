package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.boss.NullEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class NullGeoModel extends GeoModel<NullEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/null.geo.json");
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/lb/entity/null.png");
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/null.animation.json");
   private static final String[] VOID_BONES = new String[]{"halo_gap_2", "halo_gap_7", "halo_orb_0", "halo_orb_1", "halo_orb_2", "halo_orb_3", "halo_orb_4", "halo_orb_5"};
   private static final String ABSENT_BONE = "halo_slash";

   public ResourceLocation getModelResource(NullEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(NullEntity entity) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(NullEntity entity) {
      return ANIMATIONS;
   }

   public void setCustomAnimations(NullEntity animatable, long instanceId, AnimationState<NullEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      int form = animatable.getPhase().ordinal();

      for(String name : VOID_BONES) {
         this.setHidden(name, form < NullEntity.Phase.VOID.ordinal());
      }

      this.setHidden("halo_slash", form < NullEntity.Phase.ABSENT.ordinal());
   }

   private void setHidden(String name, boolean hidden) {
      CoreGeoBone bone = this.getAnimationProcessor().getBone(name);
      if (bone != null) {
         bone.setHidden(hidden);
      }

   }
}
