package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class SpecialLeapAtTargetGoal extends Goal {
   private static final float BASE_Y_VELOCITY = 0.4F;
   private final Mob mob;
   private final int infrequency;
   private final float minDistSq;
   private final float maxDistSq;
   private final float forwardPower;
   private final float upwardPower;
   private float momentum = 0.2F;
   private boolean canUseWhileMounted = false;
   private boolean ignoreFallDamage = false;
   private LivingEntity target;

   public SpecialLeapAtTargetGoal(Mob entity, int infreq, float minDist, float maxDist, float forward, float upward) {
      this.mob = entity;
      this.infrequency = infreq;
      this.minDistSq = minDist * minDist;
      this.maxDistSq = maxDist * maxDist;
      this.forwardPower = forward;
      this.upwardPower = upward;
      this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
   }

   public SpecialLeapAtTargetGoal setMomentum(float value) {
      this.momentum = value;
      return this;
   }

   public SpecialLeapAtTargetGoal canUseWhileMounted() {
      this.canUseWhileMounted = true;
      return this;
   }

   public SpecialLeapAtTargetGoal ignoreFallDamage() {
      this.ignoreFallDamage = true;
      return this;
   }

   public boolean canUse() {
      if (this.mob.onGround() && !this.mob.isPassenger() && (this.canUseWhileMounted || !this.mob.isVehicle())) {
         this.target = this.mob.getTarget();
         if (this.target != null && this.mob.getRandom().nextInt(this.infrequency) == 0) {
            double distanceSq = this.mob.distanceToSqr(this.target);
            return distanceSq >= (double)this.minDistSq && distanceSq <= (double)this.maxDistSq;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void start() {
      Vec3 vLeap = (new Vec3(this.target.getX() - this.mob.getX(), 0.0D, this.target.getZ() - this.mob.getZ())).normalize().scale((double)this.forwardPower).add(this.mob.getDeltaMovement().scale((double)this.momentum));
      this.mob.setDeltaMovement(vLeap.x, (double)(0.4F * this.upwardPower), vLeap.z);
   }

   public boolean canContinueToUse() {
      return !this.mob.onGround() && !this.mob.isPassenger() && !this.mob.isInWaterOrBubble() && !this.mob.isInLava();
   }

   public void tick() {
      if (this.ignoreFallDamage) {
         this.mob.fallDistance = 0.0F;
      }

   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
