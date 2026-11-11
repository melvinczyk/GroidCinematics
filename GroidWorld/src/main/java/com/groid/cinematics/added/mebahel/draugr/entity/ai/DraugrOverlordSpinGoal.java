package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DraugrOverlordSpinGoal extends Goal {
   private final DraugrOverlordEntity mob;
   private static final int SPIN_TOTAL_TICKS = 60;
   private static final int SPIN_DASH_TICK = 15;
   private static final double MIN_DASH_DISTANCE = 3.0D;
   private static final double MAX_DASH_DISTANCE = 16.0D;
   private static final double MIN_INITIAL_DASH_POWER = 0.65D;
   private static final double MAX_INITIAL_DASH_POWER = 2.8D;
   private static final double MIN_EXTRA_DASH_POWER = 0.03D;
   private static final double MAX_EXTRA_DASH_POWER = 0.25D;
   private static final int MIN_DASH_END_TICK = 22;
   private static final int MAX_DASH_END_TICK = 35;
   private static final double STOP_EXTRA_DASH_DISTANCE = 2.5D;
   private static final double MAX_HORIZONTAL_VELOCITY = 1.8D;
   private static final int AOE_T1 = 18;
   private static final int AOE_T2 = 22;
   private static final int AOE_T3 = 28;
   private static final int AOE_T4 = 34;
   private static final int AOE_T5 = 38;
   private int spinTicks = 0;
   private final double originalSpeed = 0.3D;
   private boolean hasDashed = false;
   private Vec3 dashDirection = Vec3.ZERO;
   private double currentExtraDashPower = 0.0D;
   private int currentDashEndTick = 22;

   public DraugrOverlordSpinGoal(DraugrOverlordEntity mob) {
      this.mob = mob;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (!this.mob.wantsSpin()) {
         return false;
      } else if (this.mob.isSpinning()) {
         return false;
      } else if (this.mob.getSpecial()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         return target != null && target.isAlive();
      }
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         return this.spinTicks > 0 && this.spinTicks < 60 && this.mob.isSpinning() && !this.mob.getSpecial();
      } else {
         return false;
      }
   }

   public void start() {
      this.spinTicks = 0;
      this.hasDashed = false;
      this.dashDirection = Vec3.ZERO;
      this.currentExtraDashPower = 0.0D;
      this.currentDashEndTick = 22;
      this.mob.setAggressive(true);
      this.mob.setSwinging(false);
      this.mob.setBlocking(false);
      this.mob.clearBlockRequest();
      this.mob.setSpinning(true);
      this.mob.clearSpinRequest();
      this.freezeMovement();
      this.mob.triggerAnim("attacking", "sl_block_spin2");
   }

   public void stop() {
      this.mob.setSpinning(false);
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.mob.setZza(0.0F);
      this.mob.setXxa(0.0F);
      this.mob.setSpeed(0.0F);
      this.mob.setDeltaMovement(0.0D, this.mob.getDeltaMovement().y, 0.0D);
      this.mob.hasImpulse = true;
      this.spinTicks = 0;
      this.hasDashed = false;
      this.dashDirection = Vec3.ZERO;
      this.currentExtraDashPower = 0.0D;
      this.currentDashEndTick = 22;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         ++this.spinTicks;
         if (this.spinTicks < 15) {
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.freezeMovement();
         } else if (this.spinTicks == 15 && !this.hasDashed) {
            this.dashTowardLastKnownPosition(target);
            this.hasDashed = true;
         } else {
            this.mob.getNavigation().stop();
            this.mob.getMoveControl().strafe(0.0F, 0.0F);
            double distanceToTarget = this.getHorizontalDistanceTo(target);
            if (this.hasDashed && this.spinTicks <= this.currentDashEndTick && distanceToTarget > 2.5D && !this.dashDirection.equals(Vec3.ZERO)) {
               Vec3 extra = this.dashDirection.scale(this.currentExtraDashPower);
               this.mob.push(extra.x, 0.0D, extra.z);
               this.clampHorizontalVelocity(1.8D);
               this.mob.hasImpulse = true;
            }
         }

         if (this.spinTicks == 18 || this.spinTicks == 22 || this.spinTicks == 28 || this.spinTicks == 34 || this.spinTicks == 38) {
            this.performSpinAoe(4.0D, 0.8F);
         }

         if (this.spinTicks >= 60) {
            this.stop();
         }

      } else {
         this.stop();
      }
   }

   private void dashTowardLastKnownPosition(LivingEntity target) {
      Vec3 rawDir = target.position().subtract(this.mob.position());
      Vec3 flatDir = new Vec3(rawDir.x, 0.0D, rawDir.z);
      if (flatDir.lengthSqr() < 1.0E-4D) {
         this.dashDirection = Vec3.ZERO;
      } else {
         double distance = flatDir.length();
         this.dashDirection = flatDir.normalize();
         double distanceRatio = Mth.clamp((distance - 3.0D) / 13.0D, 0.0D, 1.0D);
         double initialPower = Mth.lerp(distanceRatio, 0.65D, 2.8D);
         this.currentExtraDashPower = Mth.lerp(distanceRatio, 0.03D, 0.25D);
         this.currentDashEndTick = (int)Mth.lerp(distanceRatio, 22.0D, 35.0D);
         float yaw = (float)(Mth.atan2(this.dashDirection.z, this.dashDirection.x) * (180D / Math.PI)) - 90.0F;
         this.mob.setYRot(yaw);
         this.mob.setYHeadRot(yaw);
         this.mob.setYBodyRot(yaw);
         this.mob.yRotO = yaw;
         this.mob.yBodyRotO = yaw;
         Vec3 dash = this.dashDirection.scale(initialPower).add(0.0D, 0.05D, 0.0D);
         this.mob.push(dash.x, dash.y, dash.z);
         this.clampHorizontalVelocity(1.8D);
         this.mob.hasImpulse = true;
      }
   }

   private void freezeMovement() {
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.mob.setZza(0.0F);
      this.mob.setXxa(0.0F);
      this.mob.setSpeed(0.0F);
      this.mob.setDeltaMovement(0.0D, this.mob.getDeltaMovement().y, 0.0D);
      this.mob.hasImpulse = true;
   }

   private double getHorizontalDistanceTo(LivingEntity target) {
      double dx = target.getX() - this.mob.getX();
      double dz = target.getZ() - this.mob.getZ();
      return Math.sqrt(dx * dx + dz * dz);
   }

   private void clampHorizontalVelocity(double maxHorizontalSpeed) {
      Vec3 velocity = this.mob.getDeltaMovement();
      Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z);
      if (horizontal.lengthSqr() > maxHorizontalSpeed * maxHorizontalSpeed) {
         Vec3 clamped = horizontal.normalize().scale(maxHorizontalSpeed);
         this.mob.setDeltaMovement(clamped.x, velocity.y, clamped.z);
         this.mob.hasImpulse = true;
      }

   }

   private void performSpinAoe(double radius, float damageMultiplier) {
      Level world = this.mob.level();
      if (!world.isClientSide()) {
         double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float aoeDamage = (float)(baseDamage * (double)damageMultiplier);
         world.getEntities(this.mob, this.mob.getBoundingBox().inflate(radius), (e) -> {
            if (e instanceof LivingEntity le) {
               if (le.isAlive() && le != this.mob && !(e instanceof DraugrEntity)) {
                  return true;
               }
            }

            return false;
         }).forEach((entity) -> {
            LivingEntity nearby = (LivingEntity)entity;
            nearby.hurt(world.damageSources().mobAttack(this.mob), aoeDamage);
            Vec3 push = nearby.position().subtract(this.mob.position()).normalize().scale(0.35D);
            nearby.push(push.x, 0.15D, push.z);
            nearby.hasImpulse = true;
            world.addParticle(ParticleTypes.SWEEP_ATTACK, nearby.getX(), nearby.getY(0.5D), nearby.getZ(), 0.0D, 0.05D, 0.0D);
         });
      }
   }
}
