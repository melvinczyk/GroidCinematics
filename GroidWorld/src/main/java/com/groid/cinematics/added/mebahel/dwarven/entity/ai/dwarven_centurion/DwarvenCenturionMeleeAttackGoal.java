package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_centurion;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DwarvenCenturionMeleeAttackGoal extends Goal {
   protected final DwemerCenturionEntity mob;
   private final double speed;
   private final int attackDistance;
   private static final double ORIGINAL_SPEED = 0.3D;
   private static final double ATTACK_RANGE = 4.0D;
   private static final double ATTACK_RANGE_SQ = 16.0D;
   private static final double STOP_MOVING_RANGE = 3.0D;
   private static final double STOP_MOVING_RANGE_SQ = 9.0D;
   private final double hitRangeSq;
   private static final int RECOVERY_TICKS = 8;
   private static final float TURN_SPEED = 14.0F;
   private int cooldown = 0;
   private int attackTicks = 0;
   private boolean hit1Done = false;
   private boolean hit2Done = false;
   private boolean hasDashed = false;
   private boolean sound1Done = false;
   private boolean sound2Done = false;
   private DwarvenCenturionMeleeAttackGoal.AttackVariant currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.NONE;
   private static final int ATTACK1_DURATION = 40;
   private static final int ATTACK2_DURATION = 40;
   private static final int ATTACK_DOUBLE_DURATION = 45;
   private static final int ATTACK_DUAL_DURATION = 40;
   private static final int ATTACK1_HIT = 15;
   private static final int ATTACK2_HIT = 18;
   private static final int DOUBLE_HIT_1 = 15;
   private static final int DOUBLE_HIT_2 = 30;
   private static final int DUAL_HIT = 16;
   private static final int DASH_BEFORE_HIT_TICKS = 4;
   private static final int SOUND_BEFORE_HIT_TICKS = 4;
   private static final double BASE_DASH_POWER = 0.75D;

   public DwarvenCenturionMeleeAttackGoal(DwemerCenturionEntity mob, double speed, int attackDistance) {
      this.mob = mob;
      this.speed = speed;
      this.attackDistance = attackDistance;
      double hitRange = 4.0D + (double)attackDistance;
      this.hitRangeSq = hitRange * hitRange;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player p) {
         if (p.isCreative() || p.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && !this.mob.isShooting();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player p) {
         if (p.isCreative() || p.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && !this.mob.isShooting();
   }

   public void start() {
      this.mob.setAggressive(true);
      this.mob.setSwinging(false);
      this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.hasDashed = false;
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
      this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.hasDashed = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.restoreMovementSpeed();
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
         if (distSq <= 9.0D) {
            this.stopMovingInMeleeRange();
         } else {
            this.mob.getNavigation().moveTo(target, this.speed);
         }
      }

      if (this.mob.isSwinging()) {
         this.turnTowardTarget(target);
         this.mob.getNavigation().stop();
      }

      if (!this.mob.isSwinging() && this.cooldown == 0 && distSq <= 16.0D) {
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
               break;
            case 4:
               this.handleAttackDual(target);
         }
      }

   }

   private void startNewAttack() {
      this.mob.setSwinging(true);
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.hasDashed = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.freezeMovement();
      double r = Math.random();
      if (r < 0.25D) {
         this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.ATTACK1;
         this.mob.setAttackName("attack1");
      } else if (r < 0.5D) {
         this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.ATTACK2;
         this.mob.setAttackName("attack2");
      } else if (r < 0.75D) {
         this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.ATTACK_DOUBLE;
         this.mob.setAttackName("attack_double");
      } else {
         this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.ATTACK_DUAL;
         this.mob.setAttackName("attack_dual");
      }

      this.mob.triggerAnim("attacking", this.mob.getAttackName());
   }

   private void handleAttack1(LivingEntity target) {
      if (this.attackTicks == 11 && !this.hasDashed) {
         this.dashToward(target, 0.75D);
         this.hasDashed = true;
      }

      if (!this.sound1Done && this.attackTicks == 11) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 15) {
         this.doHitOnce(target, ModEntityDamageConfig.dwemerCenturionEntityAreaDamage, false);
         this.hit1Done = true;
      }

      if (this.attackTicks >= 40) {
         this.endAttack(target);
      }

   }

   private void handleAttack2(LivingEntity target) {
      if (this.attackTicks == 14 && !this.hasDashed) {
         this.dashToward(target, 0.75D);
         this.hasDashed = true;
      }

      if (!this.sound1Done && this.attackTicks == 14) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 18) {
         this.doHitOnce(target, ModEntityDamageConfig.dwemerCenturionEntityAreaDamage, false);
         this.hit1Done = true;
      }

      if (this.attackTicks >= 40) {
         this.endAttack(target);
      }

   }

   private void handleAttackDouble(LivingEntity target) {
      if (this.attackTicks == 11) {
         this.dashToward(target, 0.75D);
      }

      if (this.attackTicks == 26) {
         this.dashToward(target, 0.75D);
      }

      if (!this.sound1Done && this.attackTicks == 11) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.sound2Done && this.attackTicks == 26) {
         this.playAttackSound();
         this.sound2Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 15) {
         this.doHitOnce(target, ModEntityDamageConfig.dwemerCenturionEntityAreaDamage, false);
         this.hit1Done = true;
      }

      if (!this.hit2Done && this.attackTicks == 30) {
         this.doHitOnce(target, ModEntityDamageConfig.dwemerCenturionEntityAreaDamage, false);
         this.hit2Done = true;
      }

      if (this.attackTicks >= 45) {
         this.endAttack(target);
      }

   }

   private void handleAttackDual(LivingEntity target) {
      if (this.attackTicks == 12 && !this.hasDashed) {
         this.dashToward(target, 0.8624999999999999D);
         this.hasDashed = true;
      }

      if (!this.sound1Done && this.attackTicks == 12) {
         this.playAttackSound();
         this.sound1Done = true;
      }

      if (!this.hit1Done && this.attackTicks == 16) {
         this.doHitOnce(target, ModEntityDamageConfig.dwemerCenturionEntityDualAreaDamage, true);
         this.hit1Done = true;
      }

      if (this.attackTicks >= 40) {
         this.endAttack(target);
      }

   }

   private void doHitOnce(LivingEntity target, float areaDamage, boolean breakShield) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (!(distSq > this.hitRangeSq)) {
         this.mob.doHurtTarget(target);
         this.dealAreaDamage(target, areaDamage);
         if (breakShield) {
            this.breakShield(target);
         }

      }
   }

   private void endAttack(LivingEntity target) {
      this.mob.setSwinging(false);
      this.currentAttack = DwarvenCenturionMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hit1Done = false;
      this.hit2Done = false;
      this.hasDashed = false;
      this.sound1Done = false;
      this.sound2Done = false;
      this.restoreMovementSpeed();
      if (target != null && target.isAlive()) {
         double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         if (distSq <= 9.0D) {
            this.stopMovingInMeleeRange();
         }
      }

      this.cooldown = 8;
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

   private void turnTowardTarget(LivingEntity target) {
      Vec3 dir = target.position().subtract(this.mob.position());
      if (!(dir.lengthSqr() < 1.0E-6D)) {
         dir = dir.normalize();
         float yaw = (float)(Mth.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F;
         this.mob.setYRot(yaw);
         this.mob.setYHeadRot(yaw);
         this.mob.setYBodyRot(yaw);
         this.mob.yRotO = yaw;
         this.mob.yBodyRotO = yaw;
      }
   }

   private void dashToward(LivingEntity target, double basePower) {
      Vec3 rawDir = target.position().subtract(this.mob.position());
      Vec3 flatDir = new Vec3(rawDir.x, 0.0D, rawDir.z);
      if (!(flatDir.lengthSqr() < 1.0E-6D)) {
         Vec3 dir = flatDir.normalize();
         float yaw = (float)(Mth.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F;
         this.mob.setYRot(yaw);
         this.mob.setYHeadRot(yaw);
         this.mob.setYBodyRot(yaw);
         this.mob.yRotO = yaw;
         this.mob.yBodyRotO = yaw;
         double dist = Math.sqrt(flatDir.lengthSqr());
         double minDist = 2.0D;
         double maxDist = 10.0D;
         double minPower = basePower * 0.55D;
         double maxPower = basePower * 1.75D;
         double clamped = Mth.clamp((dist - minDist) / (maxDist - minDist), 0.0D, 1.0D);
         double scaledPower = Mth.lerp(clamped, minPower, maxPower);
         Vec3 dash = dir.scale(scaledPower).add(0.0D, 0.05D, 0.0D);
         this.mob.push(dash.x, dash.y, dash.z);
         this.clampHorizontalVelocity(1.2D);
         this.mob.hasImpulse = true;
      }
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

   private void playAttackSound() {
      switch (this.mob.getAttackName()) {
         case "attack1":
         case "attack2":
         case "attack_dual":
            this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_CENTURION_ATTACK_1, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
            break;
         case "attack_double":
            this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_CENTURION_ATTACK_2, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
      }

   }

   private void breakShield(LivingEntity target) {
      if (target instanceof Player player) {
         if (player.isBlocking()) {
            ItemStack activeItem = player.getUseItem();
            if (activeItem.getItem() instanceof ShieldItem) {
               player.getCooldowns().addCooldown(activeItem.getItem(), 100);
               player.level().broadcastEntityEvent(player, (byte)30);
               player.stopUsingItem();
            }
         }
      }

   }

   private void dealAreaDamage(LivingEntity primaryTarget, float areaDamage) {
      this.mob.level().getEntities(this.mob, primaryTarget.getBoundingBox().inflate(1.0D), (e) -> {
         if (e instanceof LivingEntity entity) {
            if (!(entity instanceof DwemerEntity) && entity != primaryTarget && entity.isAlive() && this.mob.hasLineOfSight(entity)) {
               return true;
            }
         }

         return false;
      }).forEach((entity) -> {
         entity.invulnerableTime = 0;
         entity.hurt(this.mob.damageSources().mobAttack(this.mob), areaDamage);
      });
   }

   private static enum AttackVariant {
      NONE,
      ATTACK1,
      ATTACK2,
      ATTACK_DOUBLE,
      ATTACK_DUAL;
   }
}
