package com.groid.cinematics.added.mebahel.draugr.entity.skeleton_warrior;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorHeadEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class SkeletonWarriorHeadModel extends GeoModel<SkeletonWarriorHeadEntity> {
   public ResourceLocation getModelResource(SkeletonWarriorHeadEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/skeleton_warrior_head.geo.json");
   }

   public ResourceLocation getTextureResource(SkeletonWarriorHeadEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/skeleton_warrior/skeleton_warrior.png");
   }

   public ResourceLocation getAnimationResource(SkeletonWarriorHeadEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/skeleton_warrior_head.animation.json");
   }
}
