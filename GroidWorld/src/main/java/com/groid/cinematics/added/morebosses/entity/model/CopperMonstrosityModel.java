package com.groid.cinematics.added.morebosses.entity.model;

import com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class CopperMonstrosityModel extends GeoModel<CopperMonstrosityEntity> {
   public ResourceLocation getAnimationResource(CopperMonstrosityEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/mb/copper_monstrosity.animation.json");
   }

   public ResourceLocation getModelResource(CopperMonstrosityEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/mb/copper_monstrosity.geo.json");
   }

   public ResourceLocation getTextureResource(CopperMonstrosityEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/mb/entities/" + entity.getTexture() + ".png");
   }

   public void setCustomAnimations(CopperMonstrosityEntity animatable, long instanceId, AnimationState animationState) {
      CoreGeoBone head = this.getAnimationProcessor().getBone("head");
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * ((float)Math.PI / 180F));
         head.setRotY(entityData.netHeadYaw() * ((float)Math.PI / 180F));
      }

   }
}
