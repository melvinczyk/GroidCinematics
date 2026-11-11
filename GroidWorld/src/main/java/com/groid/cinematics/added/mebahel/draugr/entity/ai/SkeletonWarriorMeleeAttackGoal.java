package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SkeletonWarriorMeleeAttackGoal extends Goal {
   protected final SkeletonWarriorEntity mob;
   private final double speed;
   private final int max_cooldown;
   private final int damage_time;
   private final int dash_time;
   private int cooldown;
   private boolean hasDashed = false;
   private boolean hasHit = false;
   private final double originalSpeed = 0.3D;
   private int attackTicks = 0;
   private SkeletonWarriorMeleeAttackGoal.AttackVariant currentAttack = SkeletonWarriorMeleeAttackGoal.AttackVariant.NONE;
   private static final int SIMPLE_DURATION = 30;
   private static final int SIMPLE_HIT_TICK = 12;
   private static final int SIMPLE_DASH_TICK = 8;
   private static final double ATTACK_RANGE = 5.0D;

   public SkeletonWarriorMeleeAttackGoal(SkeletonWarriorEntity mob, double speed, int max_cooldown, int damage_time, int dash_time) {
      this.mob = mob;
      this.speed = speed;
      this.max_cooldown = max_cooldown;
      this.damage_time = damage_time;
      this.dash_time = dash_time;
      this.cooldown = this.max_cooldown + 1;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && this.mob.getHasSpawned();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && this.mob.getHasSpawned();
   }

   public void start() {
      this.mob.setAggressive(true);
      this.resetAttackState();
      this.mob.setBlocking(false);
      this.mob.setUsingPotion(false);
      this.mob.clearBlockRequest();
      this.mob.clearPotionUseRequest();
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         this.mob.getNavigation().moveTo(target, this.speed);
      }

   }

   public void stop() {
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      this.resetAttackState();
      this.mob.setHealTicks(0);
      this.mob.setBlocking(false);
      this.mob.setUsingPotion(false);
      this.mob.clearBlockRequest();
      this.mob.clearPotionUseRequest();
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
   }

   private void resetAttackState() {
      this.hasDashed = false;
      this.hasHit = false;
      this.currentAttack = SkeletonWarriorMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (!this.mob.isUsingPotion() && this.mob.getHealTicks() <= 0) {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            this.mob.getLookControl().setLookAt(target, 15.0F, 15.0F);
            this.attack(target);
         } else {
            this.stop();
         }

      } else {
         this.mob.setSwinging(false);
         this.mob.getNavigation().stop();
         this.resetAttackState();
      }
   }

   protected void attack(LivingEntity target) {
      if (!this.mob.isBlocking() && !this.mob.isUsingPotion()) {
         double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         if (!this.mob.isSwinging() && this.cooldown > 0) {
            this.cooldown = Math.max(this.cooldown - 1, 0);
         }

         if (!this.mob.isSwinging()) {
            AttributeInstance attr = (AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED));
            if (attr.getBaseValue() == 0.0D) {
               attr.setBaseValue(0.3D);
            }

            if (distSq <= 3.0D) {
               this.mob.getNavigation().stop();
            } else {
               this.mob.getNavigation().moveTo(target, this.speed);
            }
         }

         if (this.mob.isSwinging()) {
            Vec3 dir = target.position().subtract(this.mob.position()).normalize();
            float yaw = (float)(Mth.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F;
            this.mob.setYRot(yaw);
            this.mob.setYHeadRot(yaw);
            this.mob.yRotO = yaw;
         }

         if (!this.mob.isSwinging() && distSq <= 6.0D && this.cooldown == 0) {
            this.startNewAttackPattern();
         }

         if (this.mob.isSwinging()) {
            ++this.attackTicks;
            this.handleSimpleAttack(target);
         }

      } else {
         this.mob.setSwinging(false);
         this.resetAttackState();
      }
   }

   private void startNewAttackPattern() {
      this.mob.setSwinging(true);
      this.hasDashed = false;
      this.hasHit = false;
      this.attackTicks = 0;
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      if (Math.random() < 0.5D) {
         this.currentAttack = SkeletonWarriorMeleeAttackGoal.AttackVariant.ATTACK1;
         this.mob.setAttackName("attack");
      } else {
         this.currentAttack = SkeletonWarriorMeleeAttackGoal.AttackVariant.ATTACK2;
         this.mob.setAttackName("attack2");
      }

      this.mob.triggerAnim("attacking", this.mob.getAttackName());
   }

   private void handleSimpleAttack(LivingEntity target) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (!this.hasDashed && this.attackTicks == 8) {
         this.dashToward(target, 0.8D);
         this.hasDashed = true;
      }

      if (!this.hasHit && this.attackTicks == 12) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
         this.hasHit = true;
      }

      if (this.attackTicks >= 30) {
         this.endAttack(target);
      }

   }

   private void endAttack(LivingEntity target) {
      this.mob.setSwinging(false);
      this.resetAttackState();
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      this.cooldown = this.max_cooldown + 2;
   }

   private void playSwingSound() {
      this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.SWING, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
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
      double minDist = 2.0D;
      double maxDist = 10.0D;
      double minPower = basePower * 0.7D;
      double maxPower = basePower * 2.2D;
      double clamped = Mth.clamp((dist - minDist) / (maxDist - minDist), 0.0D, 1.0D);
      double scaledPower = Mth.lerp(clamped, minPower, maxPower);
      Vec3 dash = new Vec3((double)(-Mth.sin(this.mob.getYRot() * ((float)Math.PI / 180F))) * scaledPower, 0.05D, (double)Mth.cos(this.mob.getYRot() * ((float)Math.PI / 180F)) * scaledPower);
      this.mob.push(dash.x, dash.y, dash.z);
      this.mob.hasImpulse = true;
   }

   private static enum AttackVariant {
      NONE,
      ATTACK1,
      ATTACK2;
   }
}
