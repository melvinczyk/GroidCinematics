package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.BlangongaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class BlangongaModel extends GeoModel<BlangongaEntity> {
   public ResourceLocation getAnimationResource(BlangongaEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/blangongaremaster.animation.json");
   }

   public ResourceLocation getModelResource(BlangongaEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/blangongaremaster.geo.json");
   }

   public ResourceLocation getTextureResource(BlangongaEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(BlangongaEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
