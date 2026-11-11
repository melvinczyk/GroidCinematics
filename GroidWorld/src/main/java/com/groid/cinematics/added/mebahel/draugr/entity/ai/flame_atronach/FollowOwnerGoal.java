package com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class FollowOwnerGoal extends Goal {
   private final FlameAtronachEntity mob;
   private final double speed;
   private final float startDist;
   private final float stopDist;
   private final float teleportDist;

   public FollowOwnerGoal(FlameAtronachEntity mob, double speed, float startDist, float stopDist, float teleportDist) {
      this.mob = mob;
      this.speed = speed;
      this.startDist = startDist;
      this.stopDist = stopDist;
      this.teleportDist = teleportDist;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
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
            LivingEntity t = this.mob.getTarget();
            if (t != null && t.isAlive() && !t.isRemoved() && t != owner) {
               return false;
            } else {
               double distSq = this.mob.distanceToSqr(owner);
               return distSq > (double)(this.startDist * this.startDist);
            }
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      if (!this.mob.isSummoned()) {
         return false;
      } else if (!this.mob.getHasSpawned()) {
         return false;
      } else {
         LivingEntity owner = this.getOwner();
         if (owner != null && owner.isAlive()) {
            LivingEntity t = this.mob.getTarget();
            if (t != null && t.isAlive() && !t.isRemoved() && t != owner) {
               return false;
            } else {
               double distSq = this.mob.distanceToSqr(owner);
               return distSq > (double)(this.stopDist * this.stopDist);
            }
         } else {
            return false;
         }
      }
   }

   public void start() {
   }

   public void stop() {
      this.mob.getNavigation().stop();
   }

   public void tick() {
      LivingEntity owner = this.getOwner();
      if (owner != null) {
         this.mob.getLookControl().setLookAt(owner, 30.0F, 30.0F);
         double distSq = this.mob.distanceToSqr(owner);
         if (distSq > (double)(this.teleportDist * this.teleportDist)) {
            Vec3 p = owner.position();
            this.mob.moveTo(p.x, p.y, p.z, this.mob.getYRot(), this.mob.getXRot());
            this.mob.getNavigation().stop();
         } else {
            this.mob.getNavigation().moveTo(owner, this.speed);
         }
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
