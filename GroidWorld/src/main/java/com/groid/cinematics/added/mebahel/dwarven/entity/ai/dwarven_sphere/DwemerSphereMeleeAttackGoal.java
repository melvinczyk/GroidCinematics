package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_sphere;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DwemerSphereMeleeAttackGoal extends Goal {
   protected final DwemerSphereEntity mob;
   private final double speed;
   private static final double ORIGINAL_SPEED = 0.3D;
   private final double attackRangeSq;
   private final double hitRangeSq;
   private final double stopMovingRangeSq;
   private static final int RECOVERY_TICKS = 6;
   private static final float TURN_SPEED = 12.0F;
   private int cooldown = 0;
   private int attackTicks = 0;
   private boolean hit1Done = false;
   private boolean hit2Done = false;
   private boolean sound1Done = false;
   private boolean sound2Done = false;
   private DwemerSphereMeleeAttackGoal.AttackVariant currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.NONE;
   private static final int ATTACK1_DURATION = 30;
   private static final int ATTACK2_DURATION = 30;
   private static final int ATTACK_DOUBLE_DURATION = 40;
   private static final int ATTACK1_HIT = 14;
   private static final int ATTACK2_HIT = 13;
   private static final int DOUBLE_HIT_1 = 16;
   private static final int DOUBLE_HIT_2 = 26;
   private static final int SOUND_BEFORE_HIT_TICKS = 4;

   public DwemerSphereMeleeAttackGoal(DwemerSphereEntity mob, double speed, int attackDistance, double attackRange) {
      this.mob = mob;
      this.speed = speed;
      this.attackRangeSq = attackRange * attackRange;
      double hitRange = attackRange + (double)attackDistance;
      this.hitRangeSq = hitRange * hitRange;
      double stopMovingRange = Math.max(1.0D, attackRange - 0.75D);
      this.stopMovingRangeSq = stopMovingRange * stopMovingRange;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.isRangedMode()) {
         return false;
      } else if (this.mob.isTransforming()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target instanceof Player) {
            Player p = (Player)target;
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }
         }

         return target != null && target.isAlive();
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.isRangedMode()) {
         return false;
      } else if (this.mob.isTransforming()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target instanceof Player) {
            Player p = (Player)target;
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }
         }

         return target != null && target.isAlive();
      }
   }

   public void start() {
      this.mob.setAggressive(true);
      this.mob.setSwinging(false);
      this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.cooldown = 0;
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         this.mob.getNavigation().moveTo(target, this.speed);
      }

   }

   public void stop() {
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.restoreMovementSpeed();
      this.stopMovementHard();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
         this.attack(target);
      } else {
         this.stop();
      }
   }

   private void attack(LivingEntity target) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (!this.mob.isSwinging() && this.cooldown > 0) {
         this.cooldown = Math.max(0, this.cooldown - 1);
      }

      if (!this.mob.isSwinging()) {
         this.restoreMovementSpeedIfNeeded();
         if (distSq <= this.stopMovingRangeSq) {
            this.stopMovingInMeleeRange();
         } else {
            this.mob.getNavigation().moveTo(target, this.speed);
         }
      }

      if (this.mob.isSwinging()) {
         this.turnTowardTargetSmooth(target);
         this.freezeMovement();
      }

      if (!this.mob.isSwinging() && this.cooldown == 0 && distSq <= this.attackRangeSq) {
         this.startNewAttack();
      }

      if (this.mob.isSwinging()) {
         ++this.attackTicks;
         switch (this.currentAttack.ordinal()) {
            case 0:
               this.endAttack(target);
               break;
            case 1:
               this.handleAttack1(target);
               break;
            case 2:
               this.handleAttack2(target);
               break;
            case 3:
               this.handleAttackDouble(target);
         }
      }

   }

   private void startNewAttack() {
      this.mob.setSwinging(true);
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.freezeMovement();
      double r = Math.random();
      if (r < 0.34D) {
         this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.ATTACK1;
         this.mob.setAttackName("attack1");
      } else if (r < 0.67D) {
         this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.ATTACK2;
         this.mob.setAttackName("attack2");
      } else {
         this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.ATTACK_DOUBLE;
         this.mob.setAttackName("attack_double");
      }

      this.mob.triggerAnim("attacking", this.mob.getAttackName());
   }

   private void handleAttack1(LivingEntity target) {
      if (!this.sound1Done && this.attackTicks == 10) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 14) {
         this.doHitOnce(target, false);
         this.hit1Done = true;
      }

      if (this.attackTicks >= 30) {
         this.endAttack(target);
      }

   }

   private void handleAttack2(LivingEntity target) {
      if (!this.sound1Done && this.attackTicks == 9) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 13) {
         this.doHitOnce(target, false);
         this.hit1Done = true;
      }

      if (this.attackTicks >= 30) {
         this.endAttack(target);
      }

   }

   private void handleAttackDouble(LivingEntity target) {
      if (!this.sound1Done && this.attackTicks == 12) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 16) {
         this.doHitOnce(target, false);
         this.hit1Done = true;
      }

      if (!this.sound2Done && this.attackTicks == 22) {
         this.playAttackSound();
         this.sound2Done = true;
      }

      if (!this.hit2Done && this.attackTicks == 26) {
         this.doHitOnce(target, true);
         this.hit2Done = true;
      }

      if (this.attackTicks >= 40) {
         this.endAttack(target);
      }

   }

   private void doHitOnce(LivingEntity target, boolean bypassInvulnForThisHit) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (!(distSq > this.hitRangeSq)) {
         if (bypassInvulnForThisHit) {
            target.invulnerableTime = 0;
            target.hurtTime = 0;
         }

         this.mob.doHurtTarget(target);
      }
   }

   private void endAttack(LivingEntity target) {
      this.mob.setSwinging(false);
      this.currentAttack = DwemerSphereMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.restoreMovementSpeed();
      if (target != null && target.isAlive()) {
         double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         if (distSq <= this.stopMovingRangeSq) {
            this.stopMovingInMeleeRange();
         }
      }

      this.cooldown = 6;
      this.mob.rollModeSwitchAfterAttack();
   }

   private void freezeMovement() {
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      this.stopMovementHard();
   }

   private void restoreMovementSpeed() {
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
   }

   private void restoreMovementSpeedIfNeeded() {
      AttributeInstance attr = (AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED));
      if (attr.getBaseValue() == 0.0D) {
         attr.setBaseValue(0.3D);
      }

   }

   private void stopMovingInMeleeRange() {
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.mob.setZza(0.0F);
      this.mob.setXxa(0.0F);
      this.mob.setSpeed(0.0F);
      Vec3 velocity = this.mob.getDeltaMovement();
      this.mob.setDeltaMovement(velocity.x * 0.2D, velocity.y, velocity.z * 0.2D);
      this.mob.hasImpulse = true;
   }

   private void stopMovementHard() {
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      this.mob.setZza(0.0F);
      this.mob.setXxa(0.0F);
      this.mob.setSpeed(0.0F);
      this.mob.setDeltaMovement(0.0D, this.mob.getDeltaMovement().y, 0.0D);
      this.mob.hasImpulse = true;
   }

   private void playAttackSound() {
      switch (this.mob.getAttackName()) {
         case "attack1":
         case "attack2":
            if (this.mob.getRandom().nextBoolean()) {
               this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPHERE_ATTACK_1, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
            } else {
               this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPHERE_ATTACK_2, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
            }
            break;
         case "attack_double":
            this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPHERE_ATTACK_3, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
      }

   }

   private void turnTowardTargetSmooth(LivingEntity target) {
      double dx = target.getX() - this.mob.getX();
      double dz = target.getZ() - this.mob.getZ();
      if (!(dx * dx + dz * dz < 1.0E-6D)) {
         float desiredYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
         float newYaw = Mth.approachDegrees(this.mob.getYRot(), desiredYaw, 12.0F);
         this.mob.setYRot(newYaw);
         float headNew = Mth.approachDegrees(this.mob.getYHeadRot(), desiredYaw, 18.0F);
         this.mob.setYHeadRot(headNew);
      }
   }

   private static enum AttackVariant {
      NONE,
      ATTACK1,
      ATTACK2,
      ATTACK_DOUBLE;
   }
}
