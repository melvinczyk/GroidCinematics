package com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class OwnerHurtByTargetGoal extends Goal {
   private final FlameAtronachEntity mob;
   private LivingEntity cachedAttacker;
   private int lastAttackedTime;

   public OwnerHurtByTargetGoal(FlameAtronachEntity mob) {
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
            LivingEntity attacker = owner.getLastHurtByMob();
            int time = owner.getLastHurtByMobTimestamp();
            if (attacker == null) {
               return false;
            } else if (time == this.lastAttackedTime) {
               return false;
            } else if (!attacker.isAlive()) {
               return false;
            } else if (this.mob.isOwner(attacker)) {
               return false;
            } else {
               this.cachedAttacker = attacker;
               return true;
            }
         } else {
            return false;
         }
      }
   }

   public void start() {
      this.mob.setTarget(this.cachedAttacker);
      LivingEntity owner = this.getOwner();
      if (owner != null) {
         this.lastAttackedTime = owner.getLastHurtByMobTimestamp();
      }

      this.cachedAttacker = null;
   }
}
