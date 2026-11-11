package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_spider_guardian;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

@OnlyIn(Dist.CLIENT)
public class DwarvenSpidersGuardianModel extends GeoModel<DwemerSpiderGuardianEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png");

   public ResourceLocation getModelResource(DwemerSpiderGuardianEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_spider_guardian.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerSpiderGuardianEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(DwemerSpiderGuardianEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwarven_spider_guardian.animation.json");
   }

   public void setCustomAnimations(DwemerSpiderGuardianEntity entity, long uniqueID, AnimationState<DwemerSpiderGuardianEntity> customPredicate) {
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
