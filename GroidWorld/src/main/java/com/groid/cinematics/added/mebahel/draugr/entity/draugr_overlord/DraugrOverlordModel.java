package com.groid.cinematics.added.mebahel.draugr.entity.draugr_overlord;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrOverlordVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DraugrOverlordModel extends GeoModel<DraugrOverlordEntity> {
   public static final Map<DraugrOverlordVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(DraugrOverlordVariant.class), (map) -> map.put(DraugrOverlordVariant.GREATSWORD, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_overlord.png")));

   public ResourceLocation getModelResource(DraugrOverlordEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_overlord.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrOverlordEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getOverlordVariant());
   }

   public ResourceLocation getAnimationResource(DraugrOverlordEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr_overlord.animation.json");
   }

   public void setCustomAnimations(DraugrOverlordEntity entity, long uniqueID, AnimationState<DraugrOverlordEntity> customPredicate) {
      if (!entity.isBlocking()) {
         CoreGeoBone head = (CoreGeoBone)this.getBone("Head").orElse((Object)null);
         EntityModelData extraData = (EntityModelData)customPredicate.getData(DataTickets.ENTITY_MODEL_DATA);
         float yawAngle = 0.125F * extraData.netHeadYaw() * ((float)Math.PI / 180F);
         float pitchAngle = 0.125F * extraData.headPitch() * ((float)Math.PI / 180F);
         if (Math.abs(yawAngle) > 0.6F) {
            yawAngle = 0.0F;
         }

         if (head != null) {
            head.setRotY(4.0F * yawAngle);
            head.setRotX(4.0F * pitchAngle);
         }
      }

   }
}
