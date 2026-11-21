package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.ai.IExplodingMob;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SpecialSwellGoal<T extends Mob & IExplodingMob> extends Goal {
   private final T mob;
   private LivingEntity target;

   public SpecialSwellGoal(T entity) {
      this.mob = entity;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      return this.mob.getSwellDir() > 0 || target != null && this.mob.distanceToSqr(target) < 9.0D + this.mob.getExtraRange();
   }

   public void start() {
      this.mob.getNavigation().stop();
      this.target = this.mob.getTarget();
   }

   public void stop() {
      this.mob.setSwellDir(-1);
      this.target = null;
   }

   public void tick() {
      if (this.target != null && !(this.mob.distanceToSqr(this.target) > 49.0D) && this.mob.getSensing().hasLineOfSight(this.target)) {
         this.mob.setSwellDir(1);
      } else {
         this.mob.setSwellDir(-1);
      }

   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
