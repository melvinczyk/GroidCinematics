package com.groid.cinematics.added.unnamed.entity.model;

import com.groid.cinematics.added.unnamed.entity.GreatGirrosEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class GreatGirrosModel extends GeoModel<GreatGirrosEntity> {
   public ResourceLocation getAnimationResource(GreatGirrosEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/um/great_girros.animation.json");
   }

   public ResourceLocation getModelResource(GreatGirrosEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/um/great_girros.geo.json");
   }

   public ResourceLocation getTextureResource(GreatGirrosEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/um/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(GreatGirrosEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
