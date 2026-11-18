package com.groid.cinematics.added.specialmobs.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.specialmobs.lib.CrustMath;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public abstract class SpecialMobTintedLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public SpecialMobTintedLayer(RenderLayerParent<T, M> renderer) {
      super(renderer);
   }

   protected abstract int getColor(T var1);

   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!entity.isInvisible()) {
         ResourceLocation overlayTexture = ((ISpecialMob)entity).getSpecialData().getTextureOverlay();
         if (overlayTexture != null) {
            int color = this.getColor(entity);
            renderColoredCutoutModel(this.getParentModel(), overlayTexture, poseStack, buffer, packedLight, entity, CrustMath.getRed(color), CrustMath.getGreen(color), CrustMath.getBlue(color));
         }
      }
   }
}
