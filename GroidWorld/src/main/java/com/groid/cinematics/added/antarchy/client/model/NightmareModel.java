package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class NightmareModel extends GeoModel<NightmareEntity> {
   private static final float LOOK_YAW_LIMIT = 40.0F;
   private static final float LOOK_PITCH_LIMIT = 30.0F;
   private static final float NECK_SHARE = 0.4F;
   private static final ResourceLocation PHASE_ONE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/nightmare/nightmare.png");
   private static final ResourceLocation PHASE_TWO_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/nightmare/nightmare_phase_2.png");
   private static final ResourceLocation PHASE_ONE_EMISSIVE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/nightmare/nightmare_emissive.png");
   private static final ResourceLocation PHASE_TWO_EMISSIVE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/nightmare/nightmare_phase_2_emissive.png");

   public ResourceLocation getModelResource(NightmareEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/nightmare.geo.json");
   }

   public ResourceLocation getTextureResource(NightmareEntity animatable) {
      return textureFor(animatable);
   }

   public ResourceLocation getAnimationResource(NightmareEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/nightmare.animation.json");
   }

   public void setCustomAnimations(NightmareEntity animatable, long instanceId, AnimationState<NightmareEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      if (animatable.getActiveSpecialAnimation() == 0 && !animatable.isDeadOrDying()) {
         EntityModelData data = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         if (data != null) {
            float yaw = Mth.clamp(data.netHeadYaw(), -40.0F, 40.0F) * ((float)Math.PI / 180F);
            float pitch = Mth.clamp(data.headPitch(), -30.0F, 30.0F) * ((float)Math.PI / 180F);
            this.getBone("neck").ifPresent((bone) -> {
               bone.setRotX(bone.getRotX() + pitch * 0.4F);
               bone.setRotY(bone.getRotY() + yaw * 0.4F);
            });
            this.getBone("head").ifPresent((bone) -> {
               bone.setRotX(bone.getRotX() + pitch * 0.6F);
               bone.setRotY(bone.getRotY() + yaw * 0.6F);
            });
         }
      }
   }

   public static ResourceLocation textureFor(NightmareEntity animatable) {
      return animatable.hasPhaseTwoTexture() ? PHASE_TWO_TEXTURE : PHASE_ONE_TEXTURE;
   }

   public static ResourceLocation emissiveTextureFor(NightmareEntity animatable) {
      return animatable.hasPhaseTwoTexture() ? PHASE_TWO_EMISSIVE : PHASE_ONE_EMISSIVE;
   }
}
