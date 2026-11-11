package com.groid.cinematics.added.mebahel.draugr.entity.draugr_archer;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrArcherEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrArcherVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DraugrArcherModel extends GeoModel<DraugrArcherEntity> {
   public static final Map<DraugrArcherVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(DraugrArcherVariant.class), (map) -> {
      map.put(DraugrArcherVariant.TEMPERATE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_archer/draugr_archer_temperate.png"));
      map.put(DraugrArcherVariant.COLD, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_archer/draugr_archer_cold.png"));
      map.put(DraugrArcherVariant.HOT, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/draugr_archer/draugr_archer_hot.png"));
   });

   public ResourceLocation getModelResource(DraugrArcherEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_archer.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrArcherEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getArcherVariant());
   }

   public ResourceLocation getAnimationResource(DraugrArcherEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr.animation.json");
   }

   public void setCustomAnimations(DraugrArcherEntity entity, long uniqueID, AnimationState<DraugrArcherEntity> customPredicate) {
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
