package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class InfernalDraugrDodgeFireboltGoal extends Goal {
   private final InfernalDraugrEntity mob;
   private final ProjectileUtil projectileUtil;
   private static final int DODGE_TOTAL_TICKS = 45;
   private static final int JUMP_TICK = 10;
   private static final int FIRE_TICK = 32;
   private static final double BACKSTEP_POWER = 0.7D;
   private static final double JUMP_Y = 0.25D;
   private int ticks;
   private boolean jumped;
   private boolean fired;
   private float damage;

   public InfernalDraugrDodgeFireboltGoal(InfernalDraugrEntity mob, float damage) {
      this.mob = mob;
      this.projectileUtil = new ProjectileUtil();
      this.damage = damage;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.level().isClientSide) {
         return false;
      } else if (!this.mob.isDodging()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         return target != null && target.isAlive();
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.level().isClientSide) {
         return false;
      } else if (!this.mob.isDodging()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            return this.ticks < 45 && this.mob.isAlive();
         } else {
            return false;
         }
      }
   }

   public void start() {
      this.ticks = 0;
      this.jumped = false;
      this.fired = false;
      this.mob.getNavigation().stop();
      this.mob.setDodging(true);
      this.mob.setSwinging(false);
      this.mob.setAggressive(false);
      this.mob.setAttackName("jumpback_shoot");
      this.mob.triggerAnim("attacking", "jumpback_shoot");
      if (this.mob.getRandom().nextBoolean()) {
         this.playShootingSound(ModSounds.DRAUGR_TAUNT_1);
      } else {
         this.playShootingSound(ModSounds.DRAUGR_TAUNT_2);
      }

   }

   public void stop() {
      this.mob.setDodging(false);
      this.ticks = 0;
      this.jumped = false;
      this.fired = false;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         this.mob.getNavigation().stop();
         this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
         ++this.ticks;
         if (!this.jumped && this.ticks >= 10) {
            this.jumped = true;
            this.backstepJumpFrom(target);
         }

         if (!this.fired && this.ticks >= 32) {
            this.fired = true;
            this.projectileUtil.shootFirebolt(target, this.mob, this.damage);
            this.playShootingSound(ModSounds.FIREBOLT_FIRE);
         }

         if (this.ticks >= 45) {
            this.stop();
         }

      } else {
         this.stop();
      }
   }

   private void backstepJumpFrom(LivingEntity target) {
      Vec3 away = this.mob.position().subtract(target.position()).normalize();
      Vec3 vel = new Vec3(away.x * 0.7D, 0.25D, away.z * 0.7D);
      this.mob.setDeltaMovement(vel);
      this.mob.hasImpulse = true;
   }

   private void playShootingSound(SoundEvent sound) {
      this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), sound, this.mob.getSoundSource(), 0.9F, 0.9F + this.mob.getRandom().nextFloat() * 0.2F);
   }
}
