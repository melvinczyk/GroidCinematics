package com.groid.cinematics.added.mebahel.draugr.entity.ai.util;

import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public class CustomRevengeGoal extends HurtByTargetGoal {
   private final Class<?> classToIgnore;

   public CustomRevengeGoal(PathfinderMob mob, Class<?> classToIgnore) {
      super(mob, new Class[0]);
      this.classToIgnore = classToIgnore;
   }

   private boolean shouldIgnore(LivingEntity attacker) {
      if (attacker == null) {
         return true;
      } else if (this.classToIgnore != null && this.classToIgnore.isInstance(attacker)) {
         return true;
      } else {
         Mob var3 = this.mob;
         if (var3 instanceof FlameAtronachEntity) {
            FlameAtronachEntity fa = (FlameAtronachEntity)var3;
            if (fa.isSummoned() && fa.isOwner(attacker)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean canUse() {
      LivingEntity attacker = this.mob.getLastHurtByMob();
      return this.shouldIgnore(attacker) ? false : super.canUse();
   }

   public void start() {
      LivingEntity attacker = this.mob.getLastHurtByMob();
      if (!this.shouldIgnore(attacker)) {
         this.mob.setTarget(attacker);
         super.start();
      }

   }
}
