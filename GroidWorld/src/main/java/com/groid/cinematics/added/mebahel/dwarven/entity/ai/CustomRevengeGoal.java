package com.groid.cinematics.added.mebahel.dwarven.entity.ai;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public class CustomRevengeGoal extends HurtByTargetGoal {
   private final Class<?> classToIgnore;

   public CustomRevengeGoal(PathfinderMob mob, Class<?> classToIgnore) {
      super(mob, new Class[0]);
      this.classToIgnore = classToIgnore;
   }

   public boolean canUse() {
      LivingEntity revengeTarget = this.mob.getLastHurtByMob();
      return this.shouldIgnore(revengeTarget) ? false : super.canUse();
   }

   public void start() {
      LivingEntity revengeTarget = this.mob.getLastHurtByMob();
      if (revengeTarget != null && !this.shouldIgnore(revengeTarget)) {
         this.mob.setTarget(revengeTarget);
         super.start();
      }

   }

   private boolean shouldIgnore(LivingEntity target) {
      if (target != null && this.classToIgnore.isInstance(target)) {
         if (target instanceof DwemerEntity) {
            DwemerEntity dwemer = (DwemerEntity)target;
            if (dwemer.isSummoned()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
