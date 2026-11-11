package com.groid.cinematics.added.mebahel.draugr.entity.skeleton_warrior;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.SkeletonWarriorVariant;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class SkeletonWarriorModel extends GeoModel<SkeletonWarriorEntity> {
   public static final Map<SkeletonWarriorVariant, ResourceLocation> LOCATION_BY_VARIANT = (Map)Util.make(Maps.newEnumMap(SkeletonWarriorVariant.class), (map) -> {
      map.put(SkeletonWarriorVariant.ONE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/skeleton_warrior/skeleton_warrior.png"));
      map.put(SkeletonWarriorVariant.TWO, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/skeleton_warrior/skeleton_warrior_2.png"));
      map.put(SkeletonWarriorVariant.THREE, new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/skeleton_warrior/skeleton_warrior_3.png"));
   });

   public ResourceLocation getModelResource(SkeletonWarriorEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/skeleton_warrior.geo.json");
   }

   public ResourceLocation getTextureResource(SkeletonWarriorEntity animatable) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get(animatable.getSkeletonWarriorVariant());
   }

   public ResourceLocation getAnimationResource(SkeletonWarriorEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/skeleton_warrior.animation.json");
   }

   public void setCustomAnimations(SkeletonWarriorEntity entity, long uniqueID, AnimationState<SkeletonWarriorEntity> customPredicate) {
      CoreGeoBone head2 = (CoreGeoBone)this.getBone("Head").orElse((Object)null);
      EntityModelData extraData = (EntityModelData)customPredicate.getData(DataTickets.ENTITY_MODEL_DATA);
      float yawAngle = 0.125F * extraData.netHeadYaw() * ((float)Math.PI / 180F);
      float pitchAngle = 0.125F * extraData.headPitch() * ((float)Math.PI / 180F);
      if (Math.abs(yawAngle) > 0.6F) {
         yawAngle = 0.0F;
      }

      if (head2 != null) {
         head2.setRotY(4.0F * yawAngle);
         head2.setRotX(4.0F * pitchAngle);
      }

   }
}
