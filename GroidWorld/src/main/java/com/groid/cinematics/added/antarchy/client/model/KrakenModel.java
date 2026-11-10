package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class KrakenModel extends GeoModel<KrakenEntity> {
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/kraken_emissive.png");

   public ResourceLocation getModelResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/kraken.geo.json");
   }

   public ResourceLocation getTextureResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/kraken.png");
   }

   public ResourceLocation getAnimationResource(KrakenEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/kraken.animation.json");
   }

   // GROID: the reel's aim (docs/ANTARCHY_OVERHAUL.md): the driven arm pitched at the target, as KrakenBrain poses it on the server (file degrees, +x down)
   @Override
   public void setCustomAnimations(KrakenEntity kraken, long instanceId, software.bernie.geckolib.core.animation.AnimationState<KrakenEntity> state) {
      float aim = kraken.reelAim();
      if (aim == 0F || kraken.getAnimationState() != 7) return;
      var shoulder = this.getAnimationProcessor().getBone("r_shoulder");
      if (shoulder != null) shoulder.setRotX(shoulder.getRotX() - aim * net.minecraft.util.Mth.DEG_TO_RAD);
   }
}
