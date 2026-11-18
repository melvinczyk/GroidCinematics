package com.groid.cinematics.added.specialmobs.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.entity.blaze.ArmoredBlazeEntity;
import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Blaze;

public class ArmoredBlazeLayer extends RenderLayer<Blaze, BlazeModel<Blaze>> {
   private static final ResourceLocation ARMOR_TEXTURE = SpecialMobs.rl("textures/entity/blaze/armored_overlay.png");
   private final BlazeModel<Blaze> layerModel;

   public ArmoredBlazeLayer(RenderLayerParent<Blaze, BlazeModel<Blaze>> renderer, BlazeModel<Blaze> model) {
      super(renderer);
      this.layerModel = model;
   }

   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Blaze entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (entity instanceof ArmoredBlazeEntity armoredBlaze) {
         if (!armoredBlaze.hasArmor()) {
            return;
         }
      }

      coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, ARMOR_TEXTURE, poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTicks, 1.0F, 1.0F, 1.0F);
   }
}
