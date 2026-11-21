package com.groid.cinematics.added.mebahel.draugr.entity.ai.util;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

public class ConditionalWanderAroundFarGoal extends WaterAvoidingRandomStrollGoal {
   public ConditionalWanderAroundFarGoal(PathfinderMob mob, double speed, float probability) {
      super(mob, speed, probability);
   }

   public boolean canUse() {
      return this.mob.getTarget() == null && !this.mob.isAggressive() ? super.canUse() : false;
   }

   public boolean canContinueToUse() {
      return this.mob.getTarget() == null && !this.mob.isAggressive() ? super.canContinueToUse() : false;
   }
}
