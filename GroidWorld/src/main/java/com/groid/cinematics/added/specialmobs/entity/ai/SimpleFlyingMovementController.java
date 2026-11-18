package com.groid.cinematics.added.specialmobs.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SimpleFlyingMovementController extends MoveControl {
   private int floatDuration;

   public SimpleFlyingMovementController(Mob entity) {
      super(entity);
   }

   public void tick() {
      if (this.operation == MoveControl.Operation.MOVE_TO && this.floatDuration-- <= 0) {
         this.floatDuration = this.mob.getRandom().nextInt(5) + 2;
         Vec3 moveVec = new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ());
         int distance = Mth.ceil(moveVec.length());
         moveVec = moveVec.normalize();
         if (!this.mob.getRandom().nextBoolean() && !this.canReach(moveVec, distance)) {
            this.operation = MoveControl.Operation.WAIT;
         } else {
            this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(moveVec.scale(this.getScaledMoveSpeed())));
         }
      }

   }

   public double getScaledMoveSpeed() {
      return 0.1D * this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) / Attributes.MOVEMENT_SPEED.getDefaultValue();
   }

   public double getDistanceSqToWantedPosition() {
      return this.mob.distanceToSqr(this.getWantedX(), this.getWantedY(), this.getWantedZ());
   }

   public boolean isWantedPositionStale(LivingEntity target) {
      return !this.hasWanted() || target.distanceToSqr(this.getWantedX(), this.getWantedY() - (double)(target.getBbHeight() / 2.0F), this.getWantedZ()) > 1.0D;
   }

   public boolean canReachWantedPosition() {
      return this.hasWanted() && this.canReachPosition(this.getWantedX(), this.getWantedY(), this.getWantedZ());
   }

   public boolean canReachPosition(LivingEntity target) {
      return this.canReachPosition(target.getX(), target.getY(0.5D), target.getZ());
   }

   public boolean canReachPosition(double x, double y, double z) {
      Vec3 targetVec = new Vec3(x - this.mob.getX(), y - this.mob.getY(), z - this.mob.getZ());
      int distance = Mth.ceil(targetVec.length());
      return this.canReach(targetVec.normalize(), distance);
   }

   private boolean canReach(Vec3 direction, int distance) {
      AABB boundingBox = this.mob.getBoundingBox();

      for(int i = 1; i < distance; ++i) {
         boundingBox = boundingBox.move(direction);
         if (!this.mob.level().noCollision(this.mob, boundingBox)) {
            return false;
         }
      }

      return true;
   }
}
