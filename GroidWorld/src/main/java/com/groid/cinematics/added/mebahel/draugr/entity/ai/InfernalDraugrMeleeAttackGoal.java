package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class InfernalDraugrMeleeAttackGoal extends Goal {
   protected final InfernalDraugrEntity mob;
   private final double speed;
   private final int max_cooldown;
   private final int damage_time;
   private int cooldown;
   private final double originalSpeed = 0.3D;
   private int attackTicks = 0;
   private final MovementUtil movementUtil;
   private static final int STRAFE_DISTANCE = 2;
   private InfernalDraugrMeleeAttackGoal.AttackVariant currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
   private static final int COMBO1_DURATION = 44;
   private static final int COMBO1_HIT_1_TICK = 10;
   private static final int COMBO1_HIT_2_TICK = 31;
   private static final int COMBO2_DURATION = 50;
   private static final int COMBO2_HIT_1_TICK = 11;
   private static final int COMBO2_HIT_2_TICK = 33;
   private static final double ATTACK_RANGE = 5.0D;

   public InfernalDraugrMeleeAttackGoal(InfernalDraugrEntity mob, double speed, int max_cooldown, int damage_time) {
      this.mob = mob;
      this.speed = speed;
      this.max_cooldown = max_cooldown;
      this.damage_time = damage_time;
      this.cooldown = this.max_cooldown + 1;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      this.movementUtil = new MovementUtil(this.mob, 3.0D);
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
      }

      if (!this.mob.isShooting() && !this.mob.isDodging()) {
         return target != null && target.isAlive() && this.mob.getHasSpawned();
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && !this.mob.isShooting() && this.mob.getHasSpawned() && !this.mob.isDodging();
   }

   public void start() {
      this.mob.setAggressive(true);
      this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.mob.setBlocking(false);
      this.mob.setUsingPotion(false);
      this.mob.clearBlockRequest();
      this.mob.clearPotionUseRequest();
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         this.mob.getNavigation().moveTo(target, this.speed);
      }

      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
   }

   public void stop() {
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.mob.setBlocking(false);
      this.mob.setUsingPotion(false);
      this.mob.clearBlockRequest();
      this.mob.clearPotionUseRequest();
      this.mob.setHealTicks(0);
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (!this.mob.isUsingPotion() && this.mob.getHealTicks() <= 0 && !this.mob.isShooting() && !this.mob.isDodging()) {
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
      }
   }

   protected void attack(LivingEntity target) {
      if (!this.mob.isBlocking() && !this.mob.isUsingPotion()) {
         float hpRatio = this.mob.getHealth() / this.mob.getMaxHealth();
         if (this.shouldRequestPotion(hpRatio)) {
            this.mob.requestPotionUse();
            this.mob.setSwinging(false);
            this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
            this.attackTicks = 0;
            ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
         } else {
            double squaredDistance = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
            if (!this.mob.isSwinging() && this.cooldown > 0) {
               this.cooldown = Math.max(this.cooldown - 1, 0);
            }

            if (!this.mob.isSwinging()) {
               AttributeInstance attr = (AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED));
               if (attr.getBaseValue() == 0.0D) {
                  attr.setBaseValue(0.3D);
               }

               if (squaredDistance <= 3.0D) {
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

            if (!this.mob.isSwinging() && squaredDistance <= 6.0D && this.cooldown == 0) {
               this.startNewAttackPattern();
            }

            if (this.mob.isSwinging()) {
               ++this.attackTicks;
               switch (this.currentAttack.ordinal()) {
                  case 0:
                     this.endAttack(target);
                     break;
                  case 1:
                  case 2:
                     this.handleSimpleAttack(target);
                     break;
                  case 3:
                     this.handleCombo1(target);
                     break;
                  case 4:
                     this.handleCombo2(target);
               }
            }

         }
      } else {
         this.mob.setSwinging(false);
      }
   }

   private void startNewAttackPattern() {
      this.mob.setSwinging(true);
      this.attackTicks = 0;
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      double r = Math.random();
      if (r < 0.3D) {
         this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.SIMPLE1;
         this.mob.setAttackName("attack");
      } else if (r < 0.6D) {
         this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.SIMPLE2;
         this.mob.setAttackName("attack2");
      } else if (r < 0.8D) {
         this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.COMBO1;
         this.mob.setAttackName("attack_combo1");
      } else {
         this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.COMBO2;
         this.mob.setAttackName("attack_combo2");
      }

      this.mob.triggerAnim("attacking", this.mob.getAttackName());
      this.cooldown = this.max_cooldown;
   }

   private void handleSimpleAttack(LivingEntity target) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (this.attackTicks == this.damage_time - 4) {
         this.dashToward(target, 0.8D);
      }

      if (this.attackTicks == this.damage_time) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
      }

      if (this.attackTicks >= this.max_cooldown) {
         this.endAttack(target);
      }

   }

   private void handleCombo1(LivingEntity target) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (this.attackTicks == 6 || this.attackTicks == 27) {
         this.dashToward(target, 0.8D);
      }

      if (this.attackTicks == 10) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
      }

      if (this.attackTicks == 31) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
      }

      if (this.attackTicks >= 44) {
         this.endAttack(target);
      }

   }

   private void handleCombo2(LivingEntity target) {
      double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
      if (this.attackTicks == 7 || this.attackTicks == 29) {
         this.dashToward(target, 0.8D);
      }

      if (this.attackTicks == 11) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
      }

      if (this.attackTicks == 33) {
         if (distSq <= 6.0D) {
            this.mob.doHurtTarget(target);
         }

         this.playSwingSound();
      }

      if (this.attackTicks >= 50) {
         this.endAttack(target);
      }

   }

   private void endAttack(LivingEntity target) {
      this.mob.setSwinging(false);
      this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      this.cooldown = this.max_cooldown + 2;
      if (target != null && target.isAlive()) {
         this.tryStartBlockAfterAttack(target);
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
      float minChance = ModCombatBalancingConfig.draugrMinBlockProbability / 100.0F;
      float maxChance = ModCombatBalancingConfig.draugrMaxBlockProbability / 100.0F;
      float chance = minChance + t * (maxChance - minChance);
      float roll = this.mob.getRandom().nextFloat();
      if (roll < chance) {
         this.mob.requestBlock();
         this.mob.setSwinging(false);
         this.currentAttack = InfernalDraugrMeleeAttackGoal.AttackVariant.NONE;
         this.attackTicks = 0;
         ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
         this.cooldown = this.max_cooldown + 5;
      }

   }

   private boolean shouldRequestPotion(float hpRatio) {
      if (!this.mob.hasPotion()) {
         return false;
      } else if (this.mob.wantsToDrinkPotion()) {
         return false;
      } else if (this.mob.getHealTicks() > 0) {
         return false;
      } else {
         int type = this.mob.getPotionType();
         boolean var10000;
         switch (type) {
            case 1:
               var10000 = hpRatio < 0.4F;
               break;
            case 2:
               var10000 = hpRatio < 0.8F;
               break;
            case 3:
               var10000 = this.mob.isOnFire() || hpRatio < 0.7F;
               break;
            default:
               var10000 = false;
         }

         return var10000;
      }
   }

   private void playSwingSound() {
      this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.SWING, this.mob.getSoundSource(), 0.75F + this.mob.getRandom().nextFloat() * 0.2F, 0.8F + this.mob.getRandom().nextFloat() * 0.4F);
   }

   private void dashToward(LivingEntity target, double basePower) {
      if (target != null && target.isAlive()) {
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
   }

   private static enum AttackVariant {
      NONE,
      SIMPLE1,
      SIMPLE2,
      COMBO1,
      COMBO2;
   }
}
