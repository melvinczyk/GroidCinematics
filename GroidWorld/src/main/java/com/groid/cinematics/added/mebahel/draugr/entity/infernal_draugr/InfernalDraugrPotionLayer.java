package com.groid.cinematics.added.mebahel.draugr.entity.infernal_draugr;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.math.Axis;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

@OnlyIn(Dist.CLIENT)
public class InfernalDraugrPotionLayer extends BlockAndItemGeoLayer<InfernalDraugrEntity> {
   public InfernalDraugrPotionLayer(GeoRenderer<InfernalDraugrEntity> renderer) {
      super(renderer);
   }

   protected ItemStack getStackForBone(GeoBone bone, InfernalDraugrEntity animatable) {
      if (!"rightItem".equals(bone.getName())) {
         return ItemStack.EMPTY;
      } else if (!animatable.isUsingPotion()) {
         return ItemStack.EMPTY;
      } else if (animatable.getHealTicks() <= 15) {
         return new ItemStack(Items.GLASS_BOTTLE);
      } else {
         int type = animatable.getPotionType();
         ItemStack var10000;
         switch (type) {
            case 1:
               var10000 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.HEALING);
               break;
            case 2:
               var10000 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.STRENGTH);
               break;
            case 3:
               var10000 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER_BREATHING);
               break;
            case 4:
               var10000 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.SWIFTNESS);
               break;
            case 5:
               var10000 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.INVISIBILITY);
               break;
            default:
               var10000 = ItemStack.EMPTY;
         }

         return var10000;
      }
   }

   protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, InfernalDraugrEntity animatable) {
      return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
   }

   protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, InfernalDraugrEntity animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
      poseStack.pushPose();
      poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
      poseStack.translate(0.0F, -0.05F, 0.0F);
      poseStack.scale(0.75F, 0.75F, 0.75F);
      super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
      poseStack.popPose();
   }
}
