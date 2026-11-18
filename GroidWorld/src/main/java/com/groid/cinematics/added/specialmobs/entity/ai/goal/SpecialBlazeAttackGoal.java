package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.blaze._SpecialBlazeEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SpecialBlazeAttackGoal extends Goal {
   private final _SpecialBlazeEntity blaze;
   private int attackStep;
   private int attackTime;
   private int lastSeen;

   public SpecialBlazeAttackGoal(_SpecialBlazeEntity entity) {
      this.blaze = entity;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.blaze.getTarget();
      return target != null && target.isAlive() && this.blaze.canAttack(target);
   }

   public void start() {
      this.attackStep = 0;
   }

   public void stop() {
      com.groid.cinematics.added.specialmobs.lib.Access.setCharged(this.blaze, false);
      this.lastSeen = 0;
   }

   public void tick() {
      --this.attackTime;
      LivingEntity target = this.blaze.getTarget();
      if (target != null) {
         SpecialMobData<_SpecialBlazeEntity> data = this.blaze.getSpecialData();
         boolean canSee = this.blaze.getSensing().hasLineOfSight(target);
         if (canSee) {
            this.lastSeen = 0;
         } else {
            ++this.lastSeen;
         }

         double distanceSqr = this.blaze.distanceToSqr(target);
         float rangeSq = data.getRangedAttackMaxRange() * data.getRangedAttackMaxRange();
         if (distanceSqr < this.getAttackReachSqr(target)) {
            if (canSee && this.attackTime <= 0) {
               this.attackTime = 20;
               this.blaze.doHurtTarget(target);
            }

            this.blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
         } else if (distanceSqr < (double)rangeSq && canSee) {
            if (this.attackTime <= 0) {
               ++this.attackStep;
               if (this.attackStep == 1) {
                  this.attackTime = data.getRangedAttackCooldown();
                  com.groid.cinematics.added.specialmobs.lib.Access.setCharged(this.blaze, true);
               } else if (this.attackStep <= 1 + this.blaze.fireballBurstCount) {
                  this.attackTime = this.blaze.fireballBurstDelay;
               } else {
                  this.attackTime = data.getRangedAttackMaxCooldown() - data.getRangedAttackCooldown();
                  this.attackStep = 0;
                  com.groid.cinematics.added.specialmobs.lib.Access.setCharged(this.blaze, false);
               }

               if (this.attackStep > 1) {
                  this.blaze.performRangedAttack(target, (float)this.attackStep);
               }
            }

            this.blaze.getLookControl().setLookAt(target, 10.0F, 10.0F);
         } else if (this.lastSeen < 5) {
            this.blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
         }

         super.tick();
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   protected double getAttackReachSqr(LivingEntity target) {
      return (double)(this.blaze.getBbWidth() * this.blaze.getBbWidth() * 4.0F + target.getBbWidth() + 2.0F);
   }
}
