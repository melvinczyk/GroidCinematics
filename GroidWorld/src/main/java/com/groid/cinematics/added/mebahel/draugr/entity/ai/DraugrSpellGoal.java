package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrWightEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DraugrSpellGoal extends Goal {
   private final DraugrWightEntity draugr;
   private final float damage;
   private static final int COOLDOWN_TICKS = 220;
   private static final int SHOOT_START = 60;
   private static final int SHOOT_END = 10;
   private static final int SHOOT_INTERVAL = 5;
   private final ProjectileUtil projectileUtil;

   public DraugrSpellGoal(DraugrWightEntity draugr, float damage) {
      this.draugr = draugr;
      this.damage = damage;
      this.projectileUtil = new ProjectileUtil();
   }

   public boolean canUse() {
      LivingEntity target = this.draugr.getTarget();
      if (target instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && !this.draugr.isBlocking() && !this.draugr.isUsingPotion();
   }

   public void start() {
      this.draugr.setCooldown(220 + this.draugr.getRandom().nextInt(60));
      this.draugr.setShooting(false);
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.draugr.getTarget();
      if (target instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return target != null && target.isAlive() && !this.draugr.isBlocking() && !this.draugr.isUsingPotion();
   }

   public void stop() {
      this.draugr.setShooting(false);
      this.draugr.setCooldown(220 + this.draugr.getRandom().nextInt(60));
      this.draugr.getNavigation().stop();
      this.draugr.getMoveControl().strafe(0.0F, 0.0F);
      Vec3 vel = this.draugr.getDeltaMovement();
      this.draugr.setDeltaMovement(vel.x * 0.2D, vel.y, vel.z * 0.2D);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (!this.draugr.isBlocking() && !this.draugr.isUsingPotion()) {
         LivingEntity target = this.draugr.getTarget();
         if (target != null && target.isAlive() && this.draugr.hasLineOfSight(target)) {
            int cd = this.draugr.getCooldown();
            if (cd > 0) {
               this.draugr.setCooldown(cd - 1);
               --cd;
            }

            if (this.draugr.isShooting()) {
               this.draugr.getNavigation().stop();
               this.moveBackwardFromTarget(target);
            }

            if (cd <= 50 && cd >= 10 && cd % 5 == 0) {
               this.projectileUtil.shootFrostBiteProjectile(target, this.draugr, this.damage, new Vec3(0.3D, 0.3D, -0.6D));
            }

            if (cd == 60) {
               this.draugr.setAttackName("frostbite");
               this.draugr.setShooting(true);
               this.draugr.triggerAnim("attacking", this.draugr.getAttackName());
            }

            if (cd == 50) {
               this.draugr.level().playSound((Player)null, this.draugr.getX(), this.draugr.getY(), this.draugr.getZ(), ModSounds.DRAUGR_FROST_SPELL, this.draugr.getSoundSource(), 0.75F + this.draugr.getRandom().nextFloat() * 0.2F, 0.8F + this.draugr.getRandom().nextFloat() * 0.4F);
            }

            if (cd == 0) {
               this.draugr.setShooting(false);
               this.draugr.setCooldown(220);
            }

         } else {
            this.stop();
         }
      } else {
         this.stop();
      }
   }

   private void moveBackwardFromTarget(LivingEntity target) {
      Vec3 directionToTarget = this.draugr.position().subtract(target.position()).normalize();
      Vec3 backwardMovement = directionToTarget.scale(0.065D);
      this.draugr.setDeltaMovement(backwardMovement.x, this.draugr.getDeltaMovement().y, backwardMovement.z);
      this.draugr.lookAt(target, 30.0F, 30.0F);
   }
}
