package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.ai.SimpleFlyingMovementController;
import com.groid.cinematics.added.specialmobs.entity.ghast._SpecialGhastEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SpecialGhastMeleeAttackGoal extends Goal {
   private final _SpecialGhastEntity ghast;
   private int attackTimer;
   private int pathUpdateCooldown;
   private boolean wasPathingToTarget;

   public SpecialGhastMeleeAttackGoal(_SpecialGhastEntity entity) {
      this.ghast = entity;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      return this.ghast.getTarget() != null;
   }

   public void start() {
      this.attackTimer = 0;
      LivingEntity target = this.ghast.getTarget();
      if (target != null) {
         this.setWantedPosition(target);
         this.wasPathingToTarget = !(this.ghast.getMoveControl() instanceof SimpleFlyingMovementController) || ((SimpleFlyingMovementController)this.ghast.getMoveControl()).canReachWantedPosition();
         this.pathUpdateCooldown = 5;
      }

   }

   public void tick() {
      LivingEntity target = this.ghast.getTarget();
      if (target != null) {
         MoveControl moveControl = this.ghast.getMoveControl();
         if (this.pathUpdateCooldown-- <= 0 || !moveControl.hasWanted()) {
            this.pathUpdateCooldown = this.ghast.getRandom().nextInt(5) + 3;
            SimpleFlyingMovementController flyingControl = moveControl instanceof SimpleFlyingMovementController ? (SimpleFlyingMovementController)moveControl : null;
            if (flyingControl == null || flyingControl.isWantedPositionStale(target)) {
               if (flyingControl != null && !flyingControl.canReachPosition(target)) {
                  if (!this.wasPathingToTarget || !moveControl.hasWanted() || flyingControl.getDistanceSqToWantedPosition() < 2.0D) {
                     this.setWantedPosition();
                     this.wasPathingToTarget = false;
                  }
               } else {
                  this.setWantedPosition(target);
                  this.wasPathingToTarget = true;
               }
            }
         }

         double rangeDiff = target.distanceToSqr(this.ghast) - ((double)(this.ghast.getBbWidth() * this.ghast.getBbWidth() + target.getBbWidth() * target.getBbWidth()) / 4.0D + 5.0D);
         if (this.attackTimer > 0) {
            --this.attackTimer;
         } else if (rangeDiff <= 0.0D) {
            this.attackTimer = 20;
            this.ghast.doHurtTarget(target);
         }

         this.ghast.setCharging(this.attackTimer < 6 && rangeDiff <= 10.0D);
      }
   }

   public void stop() {
      this.ghast.setCharging(false);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private void setWantedPosition(LivingEntity target) {
      this.ghast.getMoveControl().setWantedPosition(target.getX(), target.getY(0.5D), target.getZ(), 1.2D);
   }

   private void setWantedPosition() {
      float diameter = 8.0F;
      this.ghast.getMoveControl().setWantedPosition(this.ghast.getX() + (double)((this.ghast.getRandom().nextFloat() - 0.5F) * 8.0F), this.ghast.getY() + (double)((this.ghast.getRandom().nextFloat() - 0.5F) * 8.0F), this.ghast.getZ() + (double)((this.ghast.getRandom().nextFloat() - 0.5F) * 8.0F), 1.0D);
   }
}
