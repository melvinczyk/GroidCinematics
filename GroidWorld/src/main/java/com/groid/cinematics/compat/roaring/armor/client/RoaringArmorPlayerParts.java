package com.groid.cinematics.compat.roaring.armor.client;
import com.groid.cinematics.compat.roaring.armor.RoaringArmor;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RoaringArmorPlayerParts {
   private static final Map<PlayerModel<AbstractClientPlayer>, RoaringArmorPlayerParts.VisibilitySnapshot> SNAPSHOTS = new IdentityHashMap();
   private static final Set<PlayerModel<AbstractClientPlayer>> FLOATING_MODELS = Collections.newSetFromMap(new IdentityHashMap());

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void hidePlayerPartsForRoaringKnightArmor(RenderPlayerEvent.Pre event) {
      LivingEntity entity = event.getEntity();
      PlayerModel<AbstractClientPlayer> model = (PlayerModel)event.getRenderer().getModel();
      RoaringStance.Stance var10000;
      if (entity instanceof AbstractClientPlayer player) {
         var10000 = RoaringStance.getTrackedStance(player);
      } else {
         var10000 = RoaringStance.Stance.NONE;
      }

      RoaringStance.Stance trackedStance = var10000;
      boolean helmet = isRoaringKnightArmor(entity.getItemBySlot(EquipmentSlot.HEAD));
      boolean chestplate = isRoaringKnightArmor(entity.getItemBySlot(EquipmentSlot.CHEST));
      boolean leggings = isRoaringKnightArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
      boolean boots = isRoaringKnightArmor(entity.getItemBySlot(EquipmentSlot.FEET));
      boolean fullSetPose = trackedStance != RoaringStance.Stance.NONE;
      if (fullSetPose) {
         float time = (float)entity.tickCount + event.getPartialTick();
         float visualLift = 0.34F + (float)Math.sin((double)(time * 0.16F)) * 0.035F;
         event.getPoseStack().pushPose();
         event.getPoseStack().translate(0.0D, (double)visualLift, 0.0D);
         FLOATING_MODELS.add(model);
      }

      boolean normalizeTrackedCrouch = trackedStance == RoaringStance.Stance.CROUCH;
      if (helmet || chestplate || leggings || boots || normalizeTrackedCrouch) {
         SNAPSHOTS.put(model, new RoaringArmorPlayerParts.VisibilitySnapshot(model));
         if (normalizeTrackedCrouch) {
            normalizeCrouchPivots(model);
         }

         if (helmet) {
            setVisible(false, model.head, model.hat);
         }

         if (chestplate) {
            setVisible(false, model.body, model.jacket, model.rightArm, model.leftArm, model.rightSleeve, model.leftSleeve);
         }

         if (leggings) {
            setVisible(false, model.rightLeg, model.leftLeg, model.rightPants, model.leftPants);
         }

      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void restorePlayerPartsAfterRoaringKnightArmor(RenderPlayerEvent.Post event) {
      PlayerModel<AbstractClientPlayer> model = (PlayerModel)event.getRenderer().getModel();
      RoaringArmorPlayerParts.VisibilitySnapshot snapshot = (RoaringArmorPlayerParts.VisibilitySnapshot)SNAPSHOTS.remove(model);
      if (snapshot != null) {
         snapshot.restore(model);
      }

      if (FLOATING_MODELS.remove(model)) {
         event.getPoseStack().popPose();
      }

   }

   private static boolean isRoaringKnightArmor(ItemStack stack) {
      return RoaringArmor.isRoaringArmor(stack);
   }

   private static void setVisible(boolean visible, ModelPart... parts) {
      for(ModelPart part : parts) {
         part.visible = visible;
      }

   }

   private static void normalizeCrouchPivots(PlayerModel<AbstractClientPlayer> model) {
      model.head.y = 0.0F;
      model.head.z = 0.0F;
      model.hat.y = 0.0F;
      model.hat.z = 0.0F;
      model.body.y = 0.0F;
      model.body.z = 0.0F;
      model.jacket.y = 0.0F;
      model.jacket.z = 0.0F;
      model.rightArm.y = 2.0F;
      model.rightArm.z = 0.0F;
      model.rightSleeve.y = 2.0F;
      model.rightSleeve.z = 0.0F;
      model.leftArm.y = 2.0F;
      model.leftArm.z = 0.0F;
      model.leftSleeve.y = 2.0F;
      model.leftSleeve.z = 0.0F;
      model.rightLeg.y = 12.0F;
      model.rightLeg.z = 0.0F;
      model.rightPants.y = 12.0F;
      model.rightPants.z = 0.0F;
      model.leftLeg.y = 12.0F;
      model.leftLeg.z = 0.0F;
      model.leftPants.y = 12.0F;
      model.leftPants.z = 0.0F;
   }

   private static record VisibilitySnapshot(boolean head, boolean hat, boolean body, boolean jacket, boolean rightArm, boolean leftArm, boolean rightSleeve, boolean leftSleeve, boolean rightLeg, boolean leftLeg, boolean rightPants, boolean leftPants, float headY, float headZ, float hatY, float hatZ, float bodyY, float bodyZ, float jacketY, float jacketZ, float rightArmY, float rightArmZ, float rightSleeveY, float rightSleeveZ, float leftArmY, float leftArmZ, float leftSleeveY, float leftSleeveZ, float rightLegY, float rightLegZ, float rightPantsY, float rightPantsZ, float leftLegY, float leftLegZ, float leftPantsY, float leftPantsZ) {
      private VisibilitySnapshot(PlayerModel<AbstractClientPlayer> model) {
         this(model.head.visible, model.hat.visible, model.body.visible, model.jacket.visible, model.rightArm.visible, model.leftArm.visible, model.rightSleeve.visible, model.leftSleeve.visible, model.rightLeg.visible, model.leftLeg.visible, model.rightPants.visible, model.leftPants.visible, model.head.y, model.head.z, model.hat.y, model.hat.z, model.body.y, model.body.z, model.jacket.y, model.jacket.z, model.rightArm.y, model.rightArm.z, model.rightSleeve.y, model.rightSleeve.z, model.leftArm.y, model.leftArm.z, model.leftSleeve.y, model.leftSleeve.z, model.rightLeg.y, model.rightLeg.z, model.rightPants.y, model.rightPants.z, model.leftLeg.y, model.leftLeg.z, model.leftPants.y, model.leftPants.z);
      }

      private void restore(PlayerModel<AbstractClientPlayer> model) {
         model.head.visible = this.head;
         model.hat.visible = this.hat;
         model.body.visible = this.body;
         model.jacket.visible = this.jacket;
         model.rightArm.visible = this.rightArm;
         model.leftArm.visible = this.leftArm;
         model.rightSleeve.visible = this.rightSleeve;
         model.leftSleeve.visible = this.leftSleeve;
         model.rightLeg.visible = this.rightLeg;
         model.leftLeg.visible = this.leftLeg;
         model.rightPants.visible = this.rightPants;
         model.leftPants.visible = this.leftPants;
         model.head.y = this.headY;
         model.head.z = this.headZ;
         model.hat.y = this.hatY;
         model.hat.z = this.hatZ;
         model.body.y = this.bodyY;
         model.body.z = this.bodyZ;
         model.jacket.y = this.jacketY;
         model.jacket.z = this.jacketZ;
         model.rightArm.y = this.rightArmY;
         model.rightArm.z = this.rightArmZ;
         model.rightSleeve.y = this.rightSleeveY;
         model.rightSleeve.z = this.rightSleeveZ;
         model.leftArm.y = this.leftArmY;
         model.leftArm.z = this.leftArmZ;
         model.leftSleeve.y = this.leftSleeveY;
         model.leftSleeve.z = this.leftSleeveZ;
         model.rightLeg.y = this.rightLegY;
         model.rightLeg.z = this.rightLegZ;
         model.rightPants.y = this.rightPantsY;
         model.rightPants.z = this.rightPantsZ;
         model.leftLeg.y = this.leftLegY;
         model.leftLeg.z = this.leftLegZ;
         model.leftPants.y = this.leftPantsY;
         model.leftPants.z = this.leftPantsZ;
      }
   }
}
