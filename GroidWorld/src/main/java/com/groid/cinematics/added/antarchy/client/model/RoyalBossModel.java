package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalHead;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class RoyalBossModel extends GeoModel<RoyalBossEntity> {
   private static final String[] BEAM_ANCHORS = new String[]{"beam_anchor_left", "beam_anchor_center", "beam_anchor_right"};

   public ResourceLocation getModelResource(RoyalBossEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/" + animatable.geoNameForRender() + ".geo.json");
   }

   public ResourceLocation getTextureResource(RoyalBossEntity animatable) {
      String name = animatable.geoNameForRender();
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/" + name + "/" + name + ".png");
   }

   public ResourceLocation getAnimationResource(RoyalBossEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/" + animatable.geoNameForRender() + ".animation.json");
   }

   public void setCustomAnimations(RoyalBossEntity animatable, long instanceId, AnimationState<RoyalBossEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);

      for(String anchor : BEAM_ANCHORS) {
         this.getBone(anchor).ifPresent((bone) -> bone.setTrackingMatrices(true));
      }

   }

   public @Nullable Vec3 getTrackedBeamAnchor(RoyalHead.Slot slot) {
      GeoBone bone = (GeoBone)this.getBone(BEAM_ANCHORS[slot.ordinal()]).orElse((Object)null);
      if (bone != null && bone.isTrackingMatrices()) {
         Vector3d position = bone.getWorldPosition();
         return new Vec3(position.x, position.y, position.z);
      } else {
         return null;
      }
   }
}
