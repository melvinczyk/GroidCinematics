package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_centurion;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DwarvenCenturionModel extends GeoModel<DwemerCenturionEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/dwarven_centurion/dwarven_centurion_new.png");

   public ResourceLocation getModelResource(DwemerCenturionEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_centurion.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerCenturionEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(DwemerCenturionEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwarven_centurion.animation.json");
   }

   public void setCustomAnimations(DwemerCenturionEntity entity, long uniqueID, AnimationState<DwemerCenturionEntity> customPredicate) {
      CoreGeoBone head = (CoreGeoBone)this.getBone("head").orElse((Object)null);
      EntityModelData extraData = (EntityModelData)customPredicate.getData(DataTickets.ENTITY_MODEL_DATA);
      if (head != null) {
         float yawAngle = 0.125F * extraData.netHeadYaw() * ((float)Math.PI / 180F);
         float pitchAngle = 0.125F * extraData.headPitch() * ((float)Math.PI / 180F);
         if (Math.abs(yawAngle) > 0.4F) {
            yawAngle = 0.0F;
         }

         head.setRotY(7.0F * yawAngle);
         head.setRotX(7.0F * pitchAngle);
      }

   }
}
