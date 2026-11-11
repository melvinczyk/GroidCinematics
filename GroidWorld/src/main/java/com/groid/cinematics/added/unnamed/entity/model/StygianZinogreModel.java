package com.groid.cinematics.added.unnamed.entity.model;

import com.groid.cinematics.added.unnamed.entity.StygianZinogreEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class StygianZinogreModel extends GeoModel<StygianZinogreEntity> {
   public ResourceLocation getAnimationResource(StygianZinogreEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/um/zinogre.animation.json");
   }

   public ResourceLocation getModelResource(StygianZinogreEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/um/zinogre.geo.json");
   }

   public ResourceLocation getTextureResource(StygianZinogreEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/um/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(StygianZinogreEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
