package com.groid.cinematics.added.mebahel.draugr.entity.flame_atronach;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class FlameAtronachModel extends GeoModel<FlameAtronachEntity> {
   public ResourceLocation getModelResource(FlameAtronachEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/flame_atronach.geo.json");
   }

   public ResourceLocation getTextureResource(FlameAtronachEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/flame_atronach/flame_atronach_texture.png");
   }

   public ResourceLocation getAnimationResource(FlameAtronachEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/flame_atronach.animation.json");
   }

   public void setCustomAnimations(FlameAtronachEntity entity, long uniqueID, AnimationState<FlameAtronachEntity> customPredicate) {
      CoreGeoBone head = (CoreGeoBone)this.getBone("Head").orElse((Object)null);
      EntityModelData extraData = (EntityModelData)customPredicate.getData(DataTickets.ENTITY_MODEL_DATA);
      float yawAngle = 0.125F * extraData.netHeadYaw() * ((float)Math.PI / 180F);
      float pitchAngle = 0.125F * extraData.headPitch() * ((float)Math.PI / 180F);
      if (Math.abs(yawAngle) > 0.6F) {
         yawAngle = 0.0F;
      }

      if (head != null) {
         head.setRotY(7.0F * yawAngle);
         head.setRotX(7.0F * pitchAngle);
      }

   }
}
