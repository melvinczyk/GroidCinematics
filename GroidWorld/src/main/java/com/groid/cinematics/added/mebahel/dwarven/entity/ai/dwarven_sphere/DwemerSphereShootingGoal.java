package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_sphere;

import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModSummonedEntityStatsConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

public class DwemerSphereShootingGoal extends Goal {
   private final DwemerSphereEntity actor;
   private final MovementUtil movementUtil;
   private static final double STRAFE_DISTANCE = 6.0D;
   private static final int ANIM_TICKS = 40;
   private static final int CYCLE_TICKS = 40;
   private static final int SHOOT_TICK_IN_ANIM = 28;
   private static final int SHOOT_CD = 12;
   private static final int DRAW_TICK_IN_ANIM = 12;
   private static final int RELEASE_TICK_IN_ANIM = 28;
   private static final int DRAW_CD = 28;
   private static final int RELEASE_CD = 12;
   private static final double LEFT_OFFSET = -0.55D;
   private static final double FORWARD_OFFSET = 0.25D;
   private static final double Y_OFFSET = 1.55D;
   private static final int EXIT_TO_MELEE_PAUSE_TICKS = 20;
   private boolean pendingExitToMelee = false;
   private int exitToMeleePauseTicks = 0;

   public DwemerSphereShootingGoal(DwemerSphereEntity actor) {
      this.actor = actor;
      this.movementUtil = new MovementUtil(this.actor, 6.0D);
      this.movementUtil.setTolerance(3.0D);
   }

   public boolean canUse() {
      if (!this.actor.isRangedMode()) {
         return false;
      } else {
         LivingEntity livingEntity = this.actor.getTarget();
         if (livingEntity instanceof Player) {
            Player playerEntity = (Player)livingEntity;
            if (playerEntity.isCreative() || playerEntity.isSpectator()) {
               return false;
            }
         }

         return livingEntity != null && livingEntity.isAlive() && !this.actor.isTransforming();
      }
   }

   public boolean canContinueToUse() {
      LivingEntity livingEntity = this.actor.getTarget();
      if (livingEntity instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      if (livingEntity != null && livingEntity.isAlive() && !this.actor.isTransforming()) {
         return this.pendingExitToMelee ? true : this.actor.isRangedMode();
      } else {
         return false;
      }
   }

   public void start() {
      this.pendingExitToMelee = false;
      this.exitToMeleePauseTicks = 0;
      this.beginNewCycle();
   }

   public void stop() {
      this.actor.setCooldown(40.0F);
      this.actor.setShooting(false);
      this.pendingExitToMelee = false;
      this.exitToMeleePauseTicks = 0;
      this.hardStop((LivingEntity)null);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private void beginNewCycle() {
      this.actor.setCooldown(40.0F);
      this.actor.setShooting(true);
      this.actor.bumpAttackBowSeq();
      this.actor.triggerAnim("attacking", "attack_bow");
   }

   private void hardStop(LivingEntity target) {
      this.actor.getNavigation().stop();
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
      Vec3 v = this.actor.getDeltaMovement();
      this.actor.setDeltaMovement(0.0D, v.y, 0.0D);
      this.actor.hasImpulse = true;
      if (target != null) {
         this.actor.getLookControl().setLookAt(target, 30.0F, 30.0F);
      }

   }

   public void tick() {
      LivingEntity target = this.actor.getTarget();
      if (target != null && target.isAlive()) {
         if (this.pendingExitToMelee) {
            if (this.exitToMeleePauseTicks > 0) {
               --this.exitToMeleePauseTicks;
               this.actor.setShooting(false);
               this.hardStop(target);
            } else {
               this.pendingExitToMelee = false;
               this.exitToMeleePauseTicks = 0;
               this.actor.setShooting(false);
            }
         } else {
            this.movementUtil.maintainRangedPosition(target);
            Level world = this.actor.level();
            int cd = (int)this.actor.getCooldown();
            if (cd <= 0) {
               this.actor.rollModeSwitchAfterAttack();
               if (!this.actor.isRangedMode()) {
                  this.actor.setShooting(false);
                  this.actor.setCooldown(40.0F);
                  this.pendingExitToMelee = true;
                  this.exitToMeleePauseTicks = 20;
                  this.hardStop(target);
               } else {
                  this.beginNewCycle();
               }
            } else {
               this.actor.setShooting(true);
               cd = Math.max(cd - 1, 0);
               this.actor.setCooldown((float)cd);
               if (cd == 28) {
                  world.playSound((Player)null, this.actor.getX(), this.actor.getY(), this.actor.getZ(), ModSounds.DWARVEN_SPHERE_BOW_DRAW, this.actor.getSoundSource(), 0.75F + this.actor.getRandom().nextFloat() * 0.2F, 0.8F + this.actor.getRandom().nextFloat() * 0.4F);
               }

               if (cd == 12) {
                  world.playSound((Player)null, this.actor.getX(), this.actor.getY(), this.actor.getZ(), ModSounds.DWARVEN_SPHERE_BOW_RELEASE, this.actor.getSoundSource(), 0.75F + this.actor.getRandom().nextFloat() * 0.2F, 0.8F + this.actor.getRandom().nextFloat() * 0.4F);
               }

               if (cd == 12) {
                  DwarvenArrowEntity arrow = new DwarvenArrowEntity(ModEntities.DWARVEN_ARROW, world, this.actor);
                  arrow.setBonusDamage(this.actor.isSummoned() ? (double)ModSummonedEntityStatsConfig.summonedSphereBonusArrowDamage : (double)ModEntityDamageConfig.dwemerSphereEntityBonusArrowDamage);
                  float yawRad = (float)Math.toRadians((double)this.actor.getVisualRotationYInDegrees());
                  double fx = (double)(-Mth.sin(yawRad));
                  double fz = (double)Mth.cos(yawRad);
                  double lx = -fz;
                  double xProjectile = this.actor.getX() + fx * 0.25D + lx * -0.55D;
                  double yProjectile = this.actor.getY(0.0D) + 1.55D;
                  double zProjectile = this.actor.getZ() + fz * 0.25D + fx * -0.55D;
                  arrow.setPos(xProjectile, yProjectile, zProjectile);
                  double a = target.getEyeY() - (double)1.1F;
                  double e = target.getX() - xProjectile;
                  double f = a - arrow.getY();
                  double g = target.getZ() - zProjectile;
                  double h = Math.sqrt(e * e + g * g) * (double)0.2F;
                  float distance;
                  float speed;
                  if (this.actor.distanceTo(target) > 25.0F) {
                     distance = 0.85F;
                     speed = 2.1F;
                  } else if (this.actor.distanceTo(target) >= 12.0F && this.actor.distanceTo(target) <= 17.0F) {
                     distance = 0.8F;
                     speed = 2.05F;
                  } else {
                     distance = 0.75F;
                     speed = 2.0F;
                  }

                  arrow.shoot(e, f + h * (double)distance, g, speed, 0.0F);
                  world.addFreshEntity(arrow);
               }

            }
         }
      } else {
         this.stop();
      }
   }
}
