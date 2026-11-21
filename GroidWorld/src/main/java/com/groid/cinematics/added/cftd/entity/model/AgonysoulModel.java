package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.AgonysoulEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class AgonysoulModel extends GeoModel<AgonysoulEntity> {
   public ResourceLocation getAnimationResource(AgonysoulEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/agony_soul.animation.json");
   }

   public ResourceLocation getModelResource(AgonysoulEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/agony_soul.geo.json");
   }

   public ResourceLocation getTextureResource(AgonysoulEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(AgonysoulEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("neck2");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
