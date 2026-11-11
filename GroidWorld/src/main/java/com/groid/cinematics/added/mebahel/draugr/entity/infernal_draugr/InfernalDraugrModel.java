package com.groid.cinematics.added.mebahel.draugr.entity.infernal_draugr;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.InfernalDraugrVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class InfernalDraugrModel extends GeoModel<InfernalDraugrEntity> {
   public static final Map<InfernalDraugrVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(InfernalDraugrVariant.class), (map) -> {
      map.put(InfernalDraugrVariant.VARIANT_1, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/infernal_draugr/infernal_draugr_1.png"));
      map.put(InfernalDraugrVariant.VARIANT_2, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/infernal_draugr/infernal_draugr_2.png"));
   });

   public ResourceLocation getModelResource(InfernalDraugrEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/infernal_draugr.geo.json");
   }

   public ResourceLocation getTextureResource(InfernalDraugrEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getWightVariant());
   }

   public ResourceLocation getAnimationResource(InfernalDraugrEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/infernal_draugr.animation.json");
   }

   public void setCustomAnimations(InfernalDraugrEntity entity, long uniqueID, AnimationState<InfernalDraugrEntity> customPredicate) {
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
