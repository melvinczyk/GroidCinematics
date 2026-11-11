package com.groid.cinematics.added.mebahel.draugr.entity.draugr;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DraugrModel extends GeoModel<DraugrEntity> {
   public static final Map<DraugrVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(DraugrVariant.class), (map) -> {
      map.put(DraugrVariant.TEMPERATE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_temperate.png"));
      map.put(DraugrVariant.COLD, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_cold.png"));
      map.put(DraugrVariant.HOT, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_hot.png"));
      map.put(DraugrVariant.TEMPERATE_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_temperate_axe.png"));
      map.put(DraugrVariant.COLD_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_cold_axe.png"));
      map.put(DraugrVariant.HOT_AXE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr/draugr_hot_axe.png"));
   });

   public ResourceLocation getModelResource(DraugrEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getVariant());
   }

   public ResourceLocation getAnimationResource(DraugrEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr.animation.json");
   }

   public void setCustomAnimations(DraugrEntity entity, long uniqueID, AnimationState<DraugrEntity> customPredicate) {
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
