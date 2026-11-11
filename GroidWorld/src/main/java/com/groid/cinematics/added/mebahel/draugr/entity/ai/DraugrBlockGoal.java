package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DraugrBlockGoal extends Goal {
   private final DraugrEntity mob;
   private final MovementUtil movementUtil;
   private static final int BLOCK_DURATION_TICKS = 120;
   private static final int STRAFE_DISTANCE = 2;
   private int blockTicks = 0;

   public DraugrBlockGoal(DraugrEntity mob) {
      this.mob = mob;
      this.movementUtil = new MovementUtil(this.mob, 4.0D);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   private void log(String msg) {
      System.out.println("[DRAUGR_BLOCK_GOAL] " + msg);
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         return this.mob.isUsingPotion() ? false : this.mob.wantsToBlock();
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         if (this.mob.isUsingPotion()) {
            return false;
         } else {
            return this.blockTicks > 0;
         }
      } else {
         return false;
      }
   }

   public void start() {
      this.blockTicks = 120;
      this.mob.setBlocking(true);
      this.mob.clearBlockRequest();
      this.mob.setSwinging(false);
      this.mob.setAggressive(false);
      this.mob.setAttackName("block_attack");
      this.mob.triggerAnim("attacking", this.mob.getAttackName());
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.log("BLOCK START");
   }

   public void stop() {
      this.mob.setBlocking(false);
      this.mob.clearBlockRequest();
      this.blockTicks = 0;
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.log("BLOCK END");
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         --this.blockTicks;
         if (this.blockTicks <= 0) {
            this.mob.getNavigation().stop();
            this.mob.getMoveControl().strafe(0.0F, 0.0F);
            Vec3 vel = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(vel.x * 0.2D, vel.y, vel.z * 0.2D);
         } else {
            this.movementUtil.maintainRangedPosition(target);
         }
      } else {
         this.blockTicks = 0;
      }
   }
}
