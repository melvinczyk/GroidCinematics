package com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class OwnerHurtTargetGoal extends Goal {
   private final FlameAtronachEntity mob;
   private LivingEntity cachedTarget;
   private int lastAttackTime;

   public OwnerHurtTargetGoal(FlameAtronachEntity mob) {
      this.mob = mob;
      this.setFlags(EnumSet.noneOf(Goal.Flag.class));
   }

   private LivingEntity getOwner() {
      return this.mob.getOwnerEntity();
   }

   public boolean canUse() {
      if (!this.mob.isSummoned()) {
         return false;
      } else if (!this.mob.getHasSpawned()) {
         return false;
      } else {
         LivingEntity owner = this.getOwner();
         if (owner != null && owner.isAlive()) {
            LivingEntity target = owner.getLastHurtMob();
            int time = owner.getLastHurtMobTimestamp();
            if (target == null) {
               return false;
            } else if (time == this.lastAttackTime) {
               return false;
            } else if (!target.isAlive()) {
               return false;
            } else if (this.mob.isOwner(target)) {
               return false;
            } else {
               this.cachedTarget = target;
               return true;
            }
         } else {
            return false;
         }
      }
   }

   public void start() {
      this.mob.setTarget(this.cachedTarget);
      LivingEntity owner = this.getOwner();
      if (owner != null) {
         this.lastAttackTime = owner.getLastHurtMobTimestamp();
      }

      this.cachedTarget = null;
   }
}
