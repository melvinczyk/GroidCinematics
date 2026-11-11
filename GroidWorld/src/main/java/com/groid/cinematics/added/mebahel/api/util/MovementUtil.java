package com.groid.cinematics.added.mebahel.api.util;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;

public class MovementUtil {
   private final Mob actor;
   private double strafeDistance;
   private double tolerance = 2.0D;
   private double approachSpeed = 1.0D;
   private MovementUtil.Mode mode = MovementUtil.Mode.COMBAT;
   private int approachWantedTicks = 0;
   private int combatWantedTicks = 0;
   private static final int SWITCH_CONFIRM_TICKS = 8;
   private static final double HYST = 1.5D;
   private static final int MODE_SWITCH_PAUSE_TICKS = 1;
   private int modeSwitchPauseTicks = 0;
   private MovementUtil.Mode pendingMode = null;
   public boolean movingToLeft;
   public boolean backward;
   public int combatTicks = -1;
   private Vec3 jumpDirection = Vec3.ZERO;
   public int jumpCooldown = 0;
   public int jumpDuration = 0;
   private Vec3 lastPosition;
   private int stuckTicks = 0;
   private static final int MAX_STUCK_TICKS = 20;
   public int targetSeeingTicker;

   public MovementUtil(Mob actor, double strafeDistance) {
      this.actor = actor;
      this.strafeDistance = strafeDistance;
      this.lastPosition = actor.position();
   }

   public MovementUtil(Mob actor) {
      this.actor = actor;
      this.strafeDistance = 7.0D;
      this.lastPosition = actor.position();
   }

   public void setTolerance(double tolerance) {
      this.tolerance = Math.max(0.0D, tolerance);
   }

   public void setApproachSpeed(double approachSpeed) {
      this.approachSpeed = Math.max(0.05D, approachSpeed);
   }

   public void setStrafeDistance(double strafeDistance) {
      this.strafeDistance = strafeDistance;
   }

   public void maintainRangedPosition(LivingEntity target) {
      if (this.modeSwitchPauseTicks > 0) {
         --this.modeSwitchPauseTicks;
         this.stopTotally(target);
         if (this.modeSwitchPauseTicks == 0 && this.pendingMode != null) {
            this.mode = this.pendingMode;
            this.pendingMode = null;
            this.actor.getNavigation().stop();
            this.actor.getMoveControl().strafe(0.0F, 0.0F);
            this.cancelJumpAndStuckWhileApproaching();
         }

      } else {
         double d = (double)this.actor.distanceTo(target);
         double min = this.strafeDistance - this.tolerance;
         double max = this.strafeDistance + this.tolerance;
         double exitApproach = Math.max(0.0D, max - 1.5D);
         double exitBackoff = min + 1.5D;
         boolean wantsApproach = this.mode == MovementUtil.Mode.APPROACH ? d > exitApproach : d > max;
         if (wantsApproach) {
            ++this.approachWantedTicks;
            this.combatWantedTicks = 0;
         } else {
            ++this.combatWantedTicks;
            this.approachWantedTicks = 0;
         }

         if (this.mode == MovementUtil.Mode.COMBAT && this.approachWantedTicks >= 8) {
            this.requestModeSwitch(MovementUtil.Mode.APPROACH, target);
            this.approachWantedTicks = 0;
         } else if (this.mode == MovementUtil.Mode.APPROACH && this.combatWantedTicks >= 8) {
            this.requestModeSwitch(MovementUtil.Mode.COMBAT, target);
            this.combatWantedTicks = 0;
         } else if (this.mode == MovementUtil.Mode.APPROACH) {
            this.cancelJumpAndStuckWhileApproaching();
            this.actor.getMoveControl().strafe(0.0F, 0.0F);
            this.actor.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.actor.getNavigation().moveTo(target, this.approachSpeed);
         } else {
            this.checkIfStuck(target, this.actor);
            if (!this.handleJumpTick(target, this.actor)) {
               this.actor.getNavigation().stop();
               this.lookAtTargetStrafe(target, this.actor);
               boolean shouldBackoff = d < min || this.backward && d < exitBackoff;
               if (shouldBackoff) {
                  this.backward = true;
                  this.moveBackward(target, this.actor);
               } else {
                  this.backward = false;
                  this.strafeInZone(target, this.actor);
               }

            }
         }
      }
   }

   private void requestModeSwitch(MovementUtil.Mode newMode, LivingEntity target) {
      if (this.pendingMode != newMode) {
         this.pendingMode = newMode;
         this.modeSwitchPauseTicks = 1;
         this.stopTotally(target);
      }
   }

   private void stopTotally(LivingEntity target) {
      this.actor.getNavigation().stop();
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
      Vec3 v = this.actor.getDeltaMovement();
      this.actor.setDeltaMovement(0.0D, v.y, 0.0D);
      this.actor.hasImpulse = true;
      this.jumpDuration = 0;
      this.jumpCooldown = 0;
      this.jumpDirection = Vec3.ZERO;
      this.stuckTicks = 0;
      this.lastPosition = this.actor.position();
      this.actor.getLookControl().setLookAt(target, 30.0F, 30.0F);
   }

   private void cancelJumpAndStuckWhileApproaching() {
      this.jumpDuration = 0;
      this.jumpCooldown = 0;
      this.jumpDirection = Vec3.ZERO;
      this.stuckTicks = 0;
      this.lastPosition = this.actor.position();
   }

   public void lookAtTargetStrafe(LivingEntity target, LivingEntity actor) {
      double dx = target.getX() - actor.getX();
      double dz = target.getZ() - actor.getZ();
      double dy = target.getEyeY() - actor.getEyeY();
      double distance = Math.sqrt(dx * dx + dz * dz);
      float yaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
      float pitch = (float)(-(Mth.atan2(dy, distance) * (180D / Math.PI)));
      actor.setYRot(yaw);
      actor.setYHeadRot(yaw);
      actor.setXRot(pitch);
   }

   private boolean handleJumpTick(LivingEntity target, Mob actor) {
      if (this.jumpDuration > 0) {
         actor.getNavigation().stop();
         actor.getMoveControl().strafe(0.0F, 0.0F);
         --this.jumpDuration;
         this.performJump(this.jumpDirection, actor);
         if (this.jumpDuration == 0) {
            this.jumpCooldown = 18;
         }

         this.lookAtTargetStrafe(target, actor);
         return true;
      } else {
         return false;
      }
   }

   public void performJump(Vec3 direction, LivingEntity actor) {
      actor.setDeltaMovement(direction);
      actor.hasImpulse = true;
   }

   private void strafeInZone(LivingEntity target, Mob actor) {
      if (this.jumpCooldown > 0) {
         --this.jumpCooldown;
      }

      if (this.combatTicks >= 20) {
         if (actor.getRandom().nextFloat() < 0.3F) {
            this.movingToLeft = !this.movingToLeft;
         }

         this.combatTicks = 0;
      }

      this.combatTicks = Math.max(this.combatTicks, 0) + 1;
      float strafeDirection = this.movingToLeft ? 1.0F : -1.0F;
      float forwardDirection = 0.0F;
      Vec3 lateralDirection = new Vec3((double)strafeDirection, 0.0D, 0.0D);
      Vec3 strafeVec = actor.position().add(lateralDirection);
      BlockPos strafeBlockPos = new BlockPos((int)strafeVec.x, (int)actor.getY(), (int)strafeVec.z);
      BlockState strafeBlockState = actor.level().getBlockState(strafeBlockPos);
      BlockState blockAboveStrafeState = actor.level().getBlockState(strafeBlockPos.above());
      BlockState blockBelowStrafeState = actor.level().getBlockState(strafeBlockPos.below());
      if (this.jumpCooldown <= 0) {
         if (!strafeBlockState.isAir() && (blockAboveStrafeState.isAir() || !blockAboveStrafeState.isCollisionShapeFullBlock(actor.level(), strafeBlockPos.above())) && strafeBlockState.isCollisionShapeFullBlock(actor.level(), strafeBlockPos)) {
            this.jumpDirection = (new Vec3((double)strafeDirection, 0.9D, 0.0D)).normalize().scale(0.25D);
            this.jumpDuration = 8;
            this.performJump(this.jumpDirection, actor);
            return;
         }

         if (blockBelowStrafeState.isAir() || !blockBelowStrafeState.isCollisionShapeFullBlock(actor.level(), strafeBlockPos.below())) {
            this.jumpDirection = (new Vec3((double)strafeDirection, 0.04D, 0.0D)).normalize().scale(0.12D);
            this.jumpDuration = 8;
            this.performJump(this.jumpDirection, actor);
            return;
         }
      }

      actor.getMoveControl().strafe(forwardDirection, strafeDirection);
   }

   public void moveBackward(LivingEntity target, Mob actor) {
      Vec3 directionToTarget = (new Vec3(target.getX() - actor.getX(), 0.0D, target.getZ() - actor.getZ())).normalize();
      Vec3 backwardDirection = directionToTarget.scale(-1.0D);
      Vec3 backwardDirection2 = directionToTarget.scale(-2.0D);
      Vec3 lateralDirection = new Vec3(-backwardDirection.z, 0.0D, backwardDirection.x);
      double distanceToTarget = (double)actor.distanceTo(target);
      Vec3 backwardsVec = actor.position().add(backwardDirection);
      Vec3 backwardsVec2 = actor.position().add(backwardDirection2);
      Vec3 leftVec = backwardsVec.add(lateralDirection);
      Vec3 rightVec = backwardsVec.add(lateralDirection.scale(-1.0D));
      Vec3 leftVec2 = backwardsVec2.add(lateralDirection);
      Vec3 rightVec2 = backwardsVec2.add(lateralDirection.scale(-1.0D));
      BlockPos blockBehindPos = new BlockPos((int)backwardsVec.x, (int)actor.getY(), (int)backwardsVec.z);
      BlockPos blockBehindPos2 = new BlockPos((int)backwardsVec2.x, (int)actor.getY(), (int)backwardsVec2.z);
      BlockPos blockLeftPos = new BlockPos((int)leftVec.x, (int)actor.getY(), (int)leftVec.z);
      BlockPos blockRightPos = new BlockPos((int)rightVec.x, (int)actor.getY(), (int)rightVec.z);
      BlockPos blockLeftPos2 = new BlockPos((int)leftVec2.x, (int)actor.getY(), (int)leftVec2.z);
      BlockPos blockRightPos2 = new BlockPos((int)rightVec2.x, (int)actor.getY(), (int)rightVec2.z);
      BlockState blockBehindState = actor.level().getBlockState(blockBehindPos);
      BlockState blockBehindState2 = actor.level().getBlockState(blockBehindPos2);
      BlockState blockLeftState = actor.level().getBlockState(blockLeftPos);
      BlockState blockRightState = actor.level().getBlockState(blockRightPos);
      BlockState blockLeftState2 = actor.level().getBlockState(blockLeftPos2);
      BlockState blockRightState2 = actor.level().getBlockState(blockRightPos2);
      BlockState blockAboveBehindState = actor.level().getBlockState(blockBehindPos.above());
      BlockState blockBelowBehindState = actor.level().getBlockState(blockBehindPos.below());
      BlockState blockBelowBehindState2 = actor.level().getBlockState(blockBehindPos2.below());
      BlockState blockBelowLeftState = actor.level().getBlockState(blockLeftPos.below());
      BlockState blockBelowRightState = actor.level().getBlockState(blockRightPos.below());
      BlockState blockBelowLeftState2 = actor.level().getBlockState(blockLeftPos2.below());
      BlockState blockBelowRightState2 = actor.level().getBlockState(blockRightPos2.below());
      if (blockBehindState.getFluidState().isEmpty() && blockBehindState.getBlock() != Blocks.CACTUS && blockBehindState2.getBlock() != Blocks.CACTUS && blockLeftState.getBlock() != Blocks.CACTUS && blockRightState.getBlock() != Blocks.CACTUS && blockLeftState2.getBlock() != Blocks.CACTUS && blockRightState2.getBlock() != Blocks.CACTUS) {
         if (this.jumpCooldown > 0 && distanceToTarget <= this.strafeDistance) {
            actor.getMoveControl().strafe(-0.8F, 0.0F);
            --this.jumpCooldown;
         } else if (this.jumpCooldown > 0) {
            --this.jumpCooldown;
         } else if (blockBehindState.isAir() && blockBehindState2.isAir() || !blockAboveBehindState.isAir() && blockAboveBehindState.isCollisionShapeFullBlock(actor.level(), blockBehindPos.above()) || !blockBehindState.isCollisionShapeFullBlock(actor.level(), blockBehindPos) && !blockBehindState2.isCollisionShapeFullBlock(actor.level(), blockBehindPos2)) {
            if (!blockBelowBehindState.isAir() && blockBelowBehindState.isCollisionShapeFullBlock(actor.level(), blockBehindPos.below()) && !blockBelowBehindState2.isAir() && blockBelowBehindState2.isCollisionShapeFullBlock(actor.level(), blockBehindPos2.below()) && !blockBelowLeftState.isAir() && blockBelowLeftState.isCollisionShapeFullBlock(actor.level(), blockLeftPos.below()) && !blockBelowRightState.isAir() && blockBelowRightState.isCollisionShapeFullBlock(actor.level(), blockRightPos.below()) && !blockBelowLeftState2.isAir() && blockBelowLeftState2.isCollisionShapeFullBlock(actor.level(), blockLeftPos2.below()) && !blockBelowRightState2.isAir() && blockBelowRightState2.isCollisionShapeFullBlock(actor.level(), blockRightPos2.below())) {
               actor.getMoveControl().strafe(-0.8F, 0.0F);
            } else {
               this.jumpDirection = (new Vec3(backwardDirection.x, 0.0D, backwardDirection.z)).normalize().scale(0.2D);
               this.jumpDuration = 8;
               this.performJump(this.jumpDirection, actor);
            }
         } else {
            this.jumpDirection = (new Vec3(backwardDirection.x, 0.9D, backwardDirection.z)).normalize().scale(0.25D);
            this.jumpDuration = 8;
            this.performJump(this.jumpDirection, actor);
         }
      } else {
         this.strafeInZone(target, actor);
      }
   }

   public void checkIfStuck(LivingEntity target, LivingEntity actor) {
      Vec3 currentPosition = actor.position();
      int currentX = Math.round((float)currentPosition.x);
      int currentY = Math.round((float)currentPosition.y);
      int currentZ = Math.round((float)currentPosition.z);
      int lastX = Math.round((float)this.lastPosition.x);
      int lastY = Math.round((float)this.lastPosition.y);
      int lastZ = Math.round((float)this.lastPosition.z);
      Vec3 directionToTarget = (new Vec3(target.getX() - actor.getX(), 0.0D, target.getZ() - actor.getZ())).normalize();
      Vec3 backwardDirection = directionToTarget.scale(-1.0D);
      if (currentX == lastX && currentY == lastY && currentZ == lastZ) {
         ++this.stuckTicks;
         if (this.stuckTicks >= 20) {
            this.jumpDirection = (new Vec3(backwardDirection.x, 0.6D, backwardDirection.z)).normalize().scale(0.25D);
            this.jumpDuration = 8;
            this.performJump(this.jumpDirection, actor);
            this.stuckTicks = 0;
         }
      } else {
         this.stuckTicks = 0;
      }

      this.lastPosition = currentPosition;
   }

   private static enum Mode {
      APPROACH,
      COMBAT;
   }
}
