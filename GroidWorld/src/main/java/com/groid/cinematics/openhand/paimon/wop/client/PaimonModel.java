// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.wop.PaimonContent;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class PaimonModel extends GeoModel<PaimonEntity> {
   private static final ResourceLocation MODEL = PaimonContent.id("geo/paimon.geo.json");
   private static final ResourceLocation ANIMATIONS = PaimonContent.id("animations/paimon.animation.json");

   private final ResourceLocation texture;
   /** GROID: his second shape (the gem dust incarnate, tools/gen_paimon_assets.py gem), for the True Paimon's. */
   private static final ResourceLocation GEM = PaimonContent.id("textures/entity/paimon_gem.png");

   public PaimonModel() {
      this("paimon");
   }

   public PaimonModel(String texture) {
      this.texture = PaimonContent.id("textures/entity/" + texture + ".png");
   }

   public ResourceLocation getModelResource(PaimonEntity entity) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(PaimonEntity entity) {
      return com.groid.cinematics.openhand.paimon.client.PaimonLook.gem(entity, net.minecraft.client.Minecraft.getInstance().getPartialTick()) ? GEM : this.texture;   // GROID
   }

   public ResourceLocation getAnimationResource(PaimonEntity entity) {
      return ANIMATIONS;
   }

   public RenderType getRenderType(PaimonEntity entity, ResourceLocation texture) {
      return RenderType.entityTranslucent(texture);
   }
}
