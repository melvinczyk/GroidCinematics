package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrArcherEntity;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

public class DraugrArcherShootingGoal extends Goal {
   private final DraugrArcherEntity actor;
   private final MovementUtil movementUtil;
   private static final int CYCLE_COOLDOWN = 71;
   private static final int ANIM_TICK = 25;
   private static final int SHOOT_TICK = 9;
   private static final int STRAFE_DISTANCE = 7;
   private static final double PROJECTILE_FORWARD_OFFSET = 1.05D;
   private static final double PROJECTILE_LEFT_OFFSET = 0.35D;
   private static final double PROJECTILE_FORWARD_BONUS = 0.15D;

   public DraugrArcherShootingGoal(DraugrArcherEntity actor) {
      this.actor = actor;
      this.movementUtil = new MovementUtil(this.actor, 7.0D);
      this.movementUtil.setTolerance(3.0D);
   }

   public boolean canUse() {
      LivingEntity t = this.actor.getTarget();
      if (t instanceof Player p) {
         if (p.isCreative() || p.isSpectator()) {
            return false;
         }
      }

      return t != null && t.isAlive();
   }

   public boolean canContinueToUse() {
      LivingEntity t = this.actor.getTarget();
      if (t instanceof Player p) {
         if (p.isCreative() || p.isSpectator()) {
            return false;
         }
      }

      return t != null && t.isAlive();
   }

   public void start() {
      this.actor.setCooldown(71);
      this.actor.setShooting(false);
      this.actor.setLockYawToTarget(true);
      this.actor.getNavigation().stop();
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
   }

   public void stop() {
      this.actor.setCooldown(71);
      this.actor.setShooting(false);
      this.actor.setLockYawToTarget(false);
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
      this.actor.getNavigation().stop();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      this.actor.setLockYawToTarget(true);
      if (!this.actor.isUsingPotion() && this.actor.getHealTicks() <= 0) {
         LivingEntity target = this.actor.getTarget();
         if (target != null && target.isAlive()) {
            if (!this.actor.getSensing().hasLineOfSight(target)) {
               this.actor.setShooting(false);
               this.actor.setCooldown(71);
               this.actor.getNavigation().stop();
               this.actor.getMoveControl().strafe(0.0F, 0.0F);
            } else {
               this.actor.setCooldown(Math.max(this.actor.getCooldown() - 1, 0));
               int cd = this.actor.getCooldown();
               boolean rootNow = cd <= 25 && cd >= 9;
               if (rootNow) {
                  this.actor.setShooting(true);
                  this.actor.getNavigation().stop();
                  this.actor.getMoveControl().strafe(0.0F, 0.0F);
                  this.actor.setDeltaMovement(0.0D, this.actor.getDeltaMovement().y, 0.0D);
                  this.actor.hasImpulse = true;
               } else {
                  this.actor.setShooting(false);
                  this.movementUtil.maintainRangedPosition(target);
               }

               Level world = this.actor.level();
               if (cd == 25) {
                  this.actor.setAttackName("shoot");
                  this.actor.triggerAnim("attacking", this.actor.getAttackName());
               }

               if (cd == 9) {
                  Arrow arrow = new Arrow(world, this.actor);
                  double yawRad = Math.toRadians((double)this.actor.getVisualRotationYInDegrees());
                  double forwardX = -Math.sin(yawRad);
                  double forwardZ = Math.cos(yawRad);
                  double rightZ = -forwardX;
                  double leftX = -forwardZ;
                  double leftZ = -rightZ;
                  double forwardAmount = 1.2D;
                  double xProjectile = this.actor.getX() + forwardX * forwardAmount + leftX * 0.35D;
                  double zProjectile = this.actor.getZ() + forwardZ * forwardAmount + leftZ * 0.35D;
                  double yProjectile = this.actor.getY(0.8D);
                  double a = target.getEyeY() - (double)1.1F;
                  double e = target.getX() - xProjectile;
                  double f = a - yProjectile;
                  double g = target.getZ() - zProjectile;
                  double h = Math.sqrt(e * e + g * g) * (double)0.2F;
                  double dist = (double)this.actor.distanceTo(target);
                  float distance;
                  float speed;
                  if (dist > 25.0D) {
                     distance = 0.85F;
                     speed = 2.1F;
                  } else if (dist >= 12.0D && dist <= 17.0D) {
                     distance = 0.8F;
                     speed = 2.05F;
                  } else {
                     distance = 0.75F;
                     speed = 2.0F;
                  }

                  arrow.shoot(e, f + h * (double)distance, g, speed, 0.0F);
                  arrow.setBaseDamage(arrow.getBaseDamage() + (double)ModEntityDamageConfig.draugrArcherEntityBonusArrowDamage);
                  arrow.setPos(xProjectile, yProjectile, zProjectile);
                  arrow.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false));
                  world.addFreshEntity(arrow);
               }

               if (cd == 0) {
                  this.actor.setCooldown(71);
                  this.actor.setShooting(false);
               }

            }
         } else {
            this.stop();
         }
      } else {
         this.actor.setShooting(false);
         this.actor.getNavigation().stop();
         this.actor.getMoveControl().strafe(0.0F, 0.0F);
      }
   }
}
