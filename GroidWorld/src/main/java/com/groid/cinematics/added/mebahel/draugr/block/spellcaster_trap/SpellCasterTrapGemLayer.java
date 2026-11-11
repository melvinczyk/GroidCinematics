package com.groid.cinematics.added.mebahel.draugr.block.spellcaster_trap;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

@OnlyIn(Dist.CLIENT)
public class SpellCasterTrapGemLayer extends BlockAndItemGeoLayer<AbstractSpellCasterTrapBlockEntity> {
   public SpellCasterTrapGemLayer(GeoRenderer<AbstractSpellCasterTrapBlockEntity> renderer) {
      super(renderer);
   }

   protected ItemStack getStackForBone(GeoBone bone, AbstractSpellCasterTrapBlockEntity animatable) {
      if (!"gem_socket".equals(bone.getName())) {
         return ItemStack.EMPTY;
      } else if (animatable.isPlayerOwned() && !animatable.isBroken() && animatable.hasGemInserted()) {
         ItemStack stack = animatable.getDisplayedGemStack();
         return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
      } else {
         return ItemStack.EMPTY;
      }
   }

   protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, AbstractSpellCasterTrapBlockEntity animatable) {
      return ItemDisplayContext.FIXED;
   }

   protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, AbstractSpellCasterTrapBlockEntity animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
      poseStack.pushPose();
      float yawRadians = (float)Math.toRadians((double)animatable.getCrystalYawDegrees());
      float pitchRadians = (float)Math.toRadians((double)animatable.getCrystalPitchDegrees());
      if (yawRadians != 0.0F) {
         poseStack.mulPose((new Quaternionf()).rotateY(yawRadians));
      }

      if (pitchRadians != 0.0F) {
         poseStack.mulPose((new Quaternionf()).rotateX(pitchRadians));
      }

      boolean depleted = animatable.isGemDepleted();
      if (depleted) {
         poseStack.mulPose((new Quaternionf()).rotateX((float)Math.toRadians(90.0D)));
      }

      poseStack.translate(0.0F, 0.0F, depleted ? 0.12F : 0.0F);
      poseStack.scale(0.35F, 0.35F, 0.35F);
      super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
      poseStack.popPose();
   }
}
