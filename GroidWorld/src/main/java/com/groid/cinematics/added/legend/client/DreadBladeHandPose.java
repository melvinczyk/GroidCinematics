package com.groid.cinematics.added.legend.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class DreadBladeHandPose implements IClientItemExtensions {
   public static final DreadBladeHandPose INSTANCE = new DreadBladeHandPose();

   private DreadBladeHandPose() {
   }

   public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
      InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      if (player.isUsingItem() && player.getUsedItemHand() == hand && player.getUseItemRemainingTicks() > 0) {
         int side = arm == HumanoidArm.RIGHT ? 1 : -1;
         float t = (float)player.getTicksUsingItem() + partialTick;
         float raise = Mth.clamp(t / 2.5F, 0.0F, 1.0F);
         float e = 1.0F - (1.0F - raise) * (1.0F - raise) * (1.0F - raise);
         float shiver = t <= 10.0F ? Mth.sin(t * 2.6F) * 1.2F * e : 0.0F;
         poseStack.translate((float)side * (0.56F - 0.3F * e), -0.52F + equipProcess * -0.6F + 0.2F * e, -0.72F + 0.08F * e);
         poseStack.mulPose(Axis.ZP.rotationDegrees((float)side * (64.0F * e + shiver)));
         poseStack.mulPose(Axis.YP.rotationDegrees((float)side * -14.0F * e));
         poseStack.mulPose(Axis.XP.rotationDegrees(-8.0F * e));
         return true;
      } else {
         return false;
      }
   }
}
