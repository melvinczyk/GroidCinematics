package com.groid.cinematics.added.creaking.entity.model;

import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class CreakingHoldModel extends GeoModel<CreakingHoldEntity> {
   public ResourceLocation getAnimationResource(CreakingHoldEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ck/creaking_hold.animation.json");
   }

   public ResourceLocation getModelResource(CreakingHoldEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ck/creaking_hold.geo.json");
   }

   public ResourceLocation getTextureResource(CreakingHoldEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ck/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(CreakingHoldEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
