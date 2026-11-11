package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DraugrOverlordBlockGoal extends Goal {
   private final DraugrOverlordEntity mob;
   private final MovementUtil movementUtil;
   private static final int BLOCK_DURATION_TICKS = 120;
   private static final int STRAFE_DISTANCE = 2;
   private static final float SPIN_TRIGGER_CHANCE = 0.04F;
   private int blockTicks = 0;

   public DraugrOverlordBlockGoal(DraugrOverlordEntity mob) {
      this.mob = mob;
      this.movementUtil = new MovementUtil(this.mob, 3.0D);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.getSpecial()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            if (target instanceof Villager) {
               return false;
            } else {
               return this.mob.isUsingPotion() ? false : this.mob.wantsToBlock();
            }
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.getSpecial()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            if (target instanceof Villager) {
               return false;
            } else if (this.mob.isUsingPotion()) {
               return false;
            } else {
               return this.blockTicks > 0 && !this.mob.isSpinning();
            }
         } else {
            return false;
         }
      }
   }

   public void start() {
      this.blockTicks = 120;
      this.mob.setBlocking(true);
      this.mob.clearBlockRequest();
      this.mob.setSwinging(false);
      this.mob.setAggressive(false);
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.mob.triggerAnim("attacking", "block_attack");
   }

   public void stop() {
      this.mob.setBlocking(false);
      this.mob.clearBlockRequest();
      this.blockTicks = 0;
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         --this.blockTicks;
         int elapsed = 120 - this.blockTicks;
         if (elapsed >= 30 && this.blockTicks > 0 && elapsed % 5 == 0) {
            float roll = this.mob.getRandom().nextFloat();
            if (roll < 0.04F) {
               this.mob.requestSpin();
               this.mob.setBlocking(false);
               this.mob.clearBlockRequest();
               this.mob.getNavigation().stop();
               this.mob.getMoveControl().strafe(0.0F, 0.0F);
               this.mob.setDeltaMovement(0.0D, this.mob.getDeltaMovement().y, 0.0D);
               return;
            }
         }

         if (this.blockTicks <= 0) {
            if (!this.mob.wantsSpin()) {
               float roll = this.mob.getRandom().nextFloat();
               if (roll < 0.5F) {
                  this.mob.requestSpin();
               }
            }

            this.mob.setBlocking(false);
            this.mob.clearBlockRequest();
            this.mob.getNavigation().stop();
            this.mob.getMoveControl().strafe(0.0F, 0.0F);
            this.mob.setDeltaMovement(0.0D, this.mob.getDeltaMovement().y, 0.0D);
         } else {
            this.movementUtil.maintainRangedPosition(target);
         }
      } else {
         this.blockTicks = 0;
      }
   }
}
