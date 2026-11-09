package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.M3hRootMotion;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ArzurosModel extends GeoModel<ArzurosEntity> {
   public ResourceLocation getAnimationResource(ArzurosEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/arzurosremaster.animation.json");
   }

   public ResourceLocation getModelResource(ArzurosEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/arzurosremaster.geo.json");
   }

   public ResourceLocation getTextureResource(ArzurosEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(ArzurosEntity animatable, long instanceId, AnimationState animationState) {
      M3hRootMotion.cancel(this, animatable, animatable.animationprocedure);   // GROID: the entity walks the root track (M3hRootMotion)
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
