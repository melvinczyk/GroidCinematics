package com.groid.cinematics.added.mebahel.draugr.entity.ai.util;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class FleeTargetGoal extends Goal {
   private final Mob entity;
   private final double speed;

   public FleeTargetGoal(Mob entity, double speed) {
      this.entity = entity;
      this.speed = speed;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      LivingEntity target = this.entity.getTarget();
      return target != null;
   }

   public void start() {
      LivingEntity target = this.entity.getTarget();
      if (target != null) {
         Vec3 fleeDirection = this.entity.position().subtract(target.position()).normalize().scale(10.0D);
         Vec3 fleePosition = this.entity.position().add(fleeDirection);
         this.entity.getNavigation().moveTo(fleePosition.x, fleePosition.y, fleePosition.z, this.speed);
      }

   }

   public void tick() {
      LivingEntity target = this.entity.getTarget();
      if (target != null) {
         Vec3 fleeDirection = this.entity.position().subtract(target.position()).normalize().scale(10.0D);
         Vec3 fleePosition = this.entity.position().add(fleeDirection);
         this.entity.getNavigation().moveTo(fleePosition.x, fleePosition.y, fleePosition.z, this.speed);
      }

   }

   public boolean canContinueToUse() {
      LivingEntity target = this.entity.getTarget();
      return target != null;
   }
}
