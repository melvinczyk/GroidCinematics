package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class InjuredmarbleguardModel extends GeoModel<InjuredmarbleguardEntity> {
   public ResourceLocation getAnimationResource(InjuredmarbleguardEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/marble_guard.animation.json");
   }

   public ResourceLocation getModelResource(InjuredmarbleguardEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/marble_guard.geo.json");
   }

   public ResourceLocation getTextureResource(InjuredmarbleguardEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(InjuredmarbleguardEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
