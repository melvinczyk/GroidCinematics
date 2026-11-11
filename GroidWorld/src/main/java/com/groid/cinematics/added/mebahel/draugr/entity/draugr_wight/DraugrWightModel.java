package com.groid.cinematics.added.mebahel.draugr.entity.draugr_wight;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrWightEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrWightVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DraugrWightModel extends GeoModel<DraugrWightEntity> {
   public static final Map<DraugrWightVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(DraugrWightVariant.class), (map) -> {
      map.put(DraugrWightVariant.TEMPERATE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_temperate.png"));
      map.put(DraugrWightVariant.COLD, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_cold.png"));
      map.put(DraugrWightVariant.HOT, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_hot.png"));
      map.put(DraugrWightVariant.TEMPERATE_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_temperate_axe.png"));
      map.put(DraugrWightVariant.COLD_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_cold_axe.png"));
      map.put(DraugrWightVariant.HOT_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_wight_hot_axe.png"));
   });

   public ResourceLocation getModelResource(DraugrWightEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_wight.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrWightEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getWightVariant());
   }

   public ResourceLocation getAnimationResource(DraugrWightEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr.animation.json");
   }

   public void setCustomAnimations(DraugrWightEntity entity, long uniqueID, AnimationState<DraugrWightEntity> customPredicate) {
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
