package com.groid.cinematics.added.mebahel.draugr.entity.draugr_scourge;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrScourgeEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrScourgeVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DraugrScourgeModel extends GeoModel<DraugrScourgeEntity> {
   public static final Map<DraugrScourgeVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(DraugrScourgeVariant.class), (map) -> {
      map.put(DraugrScourgeVariant.TEMPERATE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_scourge/draugr_scourge_temperate.png"));
      map.put(DraugrScourgeVariant.COLD, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_scourge/draugr_scourge_cold.png"));
      map.put(DraugrScourgeVariant.HOT, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_scourge/draugr_scourge_hot.png"));
   });

   public ResourceLocation getModelResource(DraugrScourgeEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_scourge.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrScourgeEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getScourgeVariant());
   }

   public ResourceLocation getAnimationResource(DraugrScourgeEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr.animation.json");
   }

   public void setCustomAnimations(DraugrScourgeEntity entity, long uniqueID, AnimationState<DraugrScourgeEntity> customPredicate) {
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
