package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DraugrOverlordMeleeAttackGoal extends Goal {
   protected final DraugrOverlordEntity mob;
   private final double speed;
   private int cooldown;
   private boolean hasDashed = false;
   private final double originalSpeed = 0.3D;
   private DraugrOverlordMeleeAttackGoal.AttackType currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
   private DraugrOverlordMeleeAttackGoal.AttackType nextAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
   private static final int ATTACK_RANGE = 12;
   private static final int RUSH_DURATION = 50;
   private static final int DOUBLE_DURATION = 70;
   private static final int TRIPLE_DURATION = 80;
   private static final int RUSH_DASH_TICK = 22;
   private static final int DOUBLE_HIT_T1 = 20;
   private static final int DOUBLE_HIT_T2 = 40;
   private static final int TRIPLE_HIT_T1 = 16;
   private static final int TRIPLE_HIT_T2 = 38;
   private static final int TRIPLE_HIT_T3 = 60;
   private int distanceTickCounter = 0;
   private static final int RUSH_TRIGGER_TICKS = 70;
   private static final double RUSH_MIN_RANGE = 5.0D;
   private static final double RUSH_MAX_RANGE = 16.0D;

   public DraugrOverlordMeleeAttackGoal(DraugrOverlordEntity mob, double speed) {
      this.mob = mob;
      this.speed = speed;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.getSpecial()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         return target != null && target.isAlive() && !this.mob.isSpinning();
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.getSpecial()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         return target != null && target.isAlive() && !this.mob.isSpinning();
      }
   }

   public void start() {
      this.mob.setAggressive(true);
      this.currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
      this.mob.setBlocking(false);
      this.mob.clearBlockRequest();
      this.hasDashed = false;
      this.cooldown = 0;
      this.mob.getNavigation().moveTo(this.mob.getTarget(), this.speed);
   }

   public void stop() {
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      this.mob.setBlocking(false);
      this.mob.clearBlockRequest();
      this.hasDashed = false;
      this.currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
      this.nextAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         this.handleAttack(target);
      } else {
         this.stop();
      }

   }

   private void handleAttack(LivingEntity target) {
      if (this.mob.isBlocking()) {
         this.mob.setSwinging(false);
      } else {
         this.cooldown = Math.max(this.cooldown - 1, 0);
         double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         double dist = Math.sqrt(distSq);
         if (dist > 5.0D && dist < 16.0D) {
            ++this.distanceTickCounter;
            this.mob.level().broadcastEntityEvent(this.mob, (byte)14);
            if (this.distanceTickCounter >= 70 && !this.mob.isSwinging() && this.cooldown == 0) {
               float hpRatio = this.mob.getHealth() / this.mob.getMaxHealth();
               if (hpRatio < 0.5F && this.mob.getRandom().nextFloat() < 0.35F) {
                  this.mob.requestSpin();
                  this.distanceTickCounter = 0;
                  return;
               }

               this.currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.RUSH;
               this.startAttackAnimation();
               this.distanceTickCounter = 0;
               return;
            }
         } else {
            this.distanceTickCounter = 0;
         }

         if (!this.mob.isSwinging()) {
            if (distSq < 10.0D && this.cooldown == 0) {
               if (this.nextAttack != DraugrOverlordMeleeAttackGoal.AttackType.NONE) {
                  this.currentAttack = this.nextAttack;
               } else {
                  this.currentAttack = this.pickRandomAttack();
               }

               this.startAttackAnimation();
            } else {
               this.mob.getNavigation().moveTo(target, this.speed);
            }
         } else {
            switch (this.currentAttack.ordinal()) {
               case 1:
                  this.attackRush(target);
                  break;
               case 2:
               case 3:
                  this.attackDouble(target);
                  break;
               case 4:
                  this.attackTriple(target);
            }
         }

      }
   }

   private void tryStartBlockAfterAttack(LivingEntity target) {
      if (target.getMaxHealth() > 0.0F) {
         float targetHpRatio = target.getHealth() / target.getMaxHealth();
         if (targetHpRatio < 0.3F) {
            return;
         }
      }

      float hpRatio = this.mob.getHealth() / this.mob.getMaxHealth();
      hpRatio = Mth.clamp(hpRatio, 0.3F, 1.0F);
      float t = (1.0F - hpRatio) / 0.7F;
      float minChance = ModCombatBalancingConfig.draugrOverlordMinBlockProbability / 100.0F;
      float maxChance = ModCombatBalancingConfig.draugrOverlordMaxBlockProbability / 100.0F;
      float chance = minChance + t * (maxChance - minChance);
      float roll = this.mob.getRandom().nextFloat();
      if (roll < chance) {
         this.mob.requestBlock();
         this.mob.setSwinging(false);
         this.hasDashed = false;
         this.currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
         ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      }

   }

   private void attackRush(LivingEntity target) {
      int tick = this.mob.incrementAttackTick();
      this.freezeMovement();
      if (tick == 22 && !this.hasDashed) {
         this.dashToward(target, 3.0D);
         int randomType = 1 + this.mob.getRandom().nextInt(2);
         this.playSwingSound(randomType);
         this.hasDashed = true;
      }

      if (tick == 27 && this.mob.distanceToSqr(target) <= 12.0D) {
         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
         this.mob.doHurtTarget(target);
         this.performAoeAttack(target, 2.0D, 0.7F);
      }

      if (tick >= 50) {
         this.endAttack();
      }

   }

   private void attackDouble(LivingEntity target) {
      int tick = this.mob.incrementAttackTick();
      this.freezeMovement();
      if (tick == 16 || tick == 36) {
         this.dashToward(target, 1.4D);
         int randomType = 1 + this.mob.getRandom().nextInt(2);
         this.playSwingSound(randomType);
      }

      if ((tick == 20 || tick == 40) && this.mob.distanceToSqr(target) <= 12.0D) {
         this.mob.doHurtTarget(target);
         this.performAoeAttack(target, 2.0D, 0.7F);
      }

      if (tick >= 70) {
         this.endAttack();
      }

   }

   private void attackTriple(LivingEntity target) {
      int tick = this.mob.incrementAttackTick();
      this.freezeMovement();
      if (tick != 14 && tick != 36) {
         if (tick == 58) {
            int randomType = 1 + this.mob.getRandom().nextInt(2);
            this.playSwingSound(randomType);
         }
      } else {
         this.playSwingSound(3);
      }

      if (tick == 12 || tick == 34 || tick == 56) {
         this.dashToward(target, 1.4D);
      }

      if ((tick == 16 || tick == 38 || tick == 60) && this.mob.distanceToSqr(target) <= 12.0D) {
         this.mob.doHurtTarget(target);
         this.performAoeAttack(target, 2.0D, 0.7F);
      }

      if (tick >= 80) {
         this.endAttack();
      }

   }

   private DraugrOverlordMeleeAttackGoal.AttackType pickRandomAttack() {
      double r = Math.random();
      if (r < 0.3D) {
         return DraugrOverlordMeleeAttackGoal.AttackType.DOUBLE1;
      } else {
         return r < 0.6D ? DraugrOverlordMeleeAttackGoal.AttackType.DOUBLE2 : DraugrOverlordMeleeAttackGoal.AttackType.TRIPLE;
      }
   }

   private void startAttackAnimation() {
      this.mob.resetAttackTick();
      this.mob.setSwinging(true);
      this.hasDashed = false;
      this.freezeMovement();
      this.nextAttack = this.pickRandomAttack();
      if (this.mob.getRandom().nextInt(4) == 0) {
         if (this.mob.getRandom().nextBoolean()) {
            this.mob.playSound(ModSounds.DRAUGR_TAUNT_1, 1.0F, 1.0F);
         } else {
            this.mob.playSound(ModSounds.DRAUGR_TAUNT_2, 1.0F, 1.0F);
         }
      }

      switch (this.currentAttack.ordinal()) {
         case 1:
            this.mob.setAttackName("sl_attack_rush");
            this.mob.triggerAnim("attacking", this.mob.getAttackName());
            break;
         case 2:
            this.mob.setAttackName("sl_attack_double1");
            this.mob.triggerAnim("attacking", this.mob.getAttackName());
            break;
         case 3:
            this.mob.setAttackName("sl_attack_double2");
            this.mob.triggerAnim("attacking", this.mob.getAttackName());
            break;
         case 4:
            this.mob.setAttackName("sl_attack_triple");
            this.mob.triggerAnim("attacking", this.mob.getAttackName());
      }

   }

   private void freezeMovement() {
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      this.mob.getNavigation().stop();
   }

   private void endAttack() {
      this.mob.setSwinging(false);
      this.hasDashed = false;
      this.mob.resetAttackTick();
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      if (this.nextAttack == DraugrOverlordMeleeAttackGoal.AttackType.NONE) {
         this.nextAttack = this.pickRandomAttack();
      }

      assert this.mob.getTarget() != null;

      this.tryStartBlockAfterAttack(this.mob.getTarget());
      this.cooldown = 2 + this.mob.getRandom().nextInt(4);
      this.currentAttack = DraugrOverlordMeleeAttackGoal.AttackType.NONE;
   }

   private void dashToward(LivingEntity target, double basePower) {
      Vec3 dir = target.position().subtract(this.mob.position()).normalize();
      float yaw = (float)(Mth.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F;
      this.mob.setYRot(yaw);
      this.mob.setYHeadRot(yaw);
      this.mob.setYBodyRot(yaw);
      this.mob.yRotO = yaw;
      this.mob.yBodyRotO = yaw;
      double dist = (double)this.mob.distanceTo(target);
      double minDist = 6.0D;
      double maxDist = 14.0D;
      double minPower = basePower * 0.7D;
      double maxPower = basePower * 2.2D;
      double clamped = Mth.clamp((dist - minDist) / (maxDist - minDist), 0.0D, 1.0D);
      double scaledPower = Mth.lerp(clamped, minPower, maxPower);
      Vec3 dash = new Vec3((double)(-Mth.sin(this.mob.getYRot() * ((float)Math.PI / 180F))) * scaledPower, 0.05D, (double)Mth.cos(this.mob.getYRot() * ((float)Math.PI / 180F)) * scaledPower);
      this.mob.push(dash.x, dash.y, dash.z);
      this.mob.hasImpulse = true;
      if (this.mob.level().isClientSide()) {
         this.mob.level().addParticle(ParticleTypes.CRIT, this.mob.getX(), this.mob.getY() + 1.5D, this.mob.getZ(), 0.0D, 0.2D, 0.0D);
      }

   }

   private void performAoeAttack(LivingEntity mainTarget, double radius, float damageMultiplier) {
      Level world = this.mob.level();
      if (!world.isClientSide()) {
         double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float aoeDamage = (float)(baseDamage * (double)damageMultiplier);
         world.getEntities(this.mob, mainTarget.getBoundingBox().inflate(radius), (e) -> {
            if (e instanceof LivingEntity le) {
               if (le.isAlive() && le != this.mob && le != mainTarget && !(e instanceof DraugrEntity)) {
                  return true;
               }
            }

            return false;
         }).forEach((entity) -> {
            LivingEntity nearby = (LivingEntity)entity;
            nearby.hurt(world.damageSources().mobAttack(this.mob), aoeDamage);
            Vec3 push = nearby.position().subtract(this.mob.position()).normalize().scale(0.35D);
            nearby.push(push.x, 0.15D, push.z);
            world.addParticle(ParticleTypes.SWEEP_ATTACK, nearby.getX(), nearby.getY(0.5D), nearby.getZ(), 0.0D, 0.05D, 0.0D);
         });
      }
   }

   private void playSwingSound(int soundType) {
      SoundEvent soundEvent;
      switch (soundType) {
         case 2:
            soundEvent = ModSounds.WEAPON_SWORD_SLASH_RING;
            break;
         case 3:
            soundEvent = ModSounds.WEAPON_SWORD_SLASH;
            break;
         default:
            soundEvent = ModSounds.WEAPON_SWORD_IMPACT;
      }

      float pitch = 0.8F + this.mob.getRandom().nextFloat() * 0.4F;
      float volume = 0.75F + this.mob.getRandom().nextFloat() * 0.2F;
      this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), soundEvent, this.mob.getSoundSource(), volume, pitch);
   }

   private static enum AttackType {
      NONE,
      RUSH,
      DOUBLE1,
      DOUBLE2,
      TRIPLE;
   }
}
