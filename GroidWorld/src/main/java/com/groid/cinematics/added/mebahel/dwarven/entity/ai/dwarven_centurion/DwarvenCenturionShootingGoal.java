package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_centurion;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import com.groid.cinematics.added.mebahel.dwarven.util.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DwarvenCenturionShootingGoal extends Goal {
   private final DwemerCenturionEntity centurion;
   private static final int COOLDOWN_TICKS = 360;
   private static final int SHOOT_START = 60;
   private static final int SHOOT_END = 30;
   private static final int SHOOT_INTERVAL = 2;
   private final ProjectileUtil projectileUtil;
   private Vec3 lockedTargetPos;
   private int shotsFired = 0;
   public float damage;

   public DwarvenCenturionShootingGoal(DwemerCenturionEntity centurion, float damage) {
      this.centurion = centurion;
      this.projectileUtil = new ProjectileUtil();
      this.damage = damage;
   }

   public boolean canUse() {
      LivingEntity target = this.centurion.getTarget();
      if (target != null && target.isAlive()) {
         if (!(target instanceof Player)) {
            return true;
         }

         Player player = (Player)target;
         if (!player.isCreative() && !player.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   public void start() {
      this.centurion.setCooldown(360.0F);
      this.lockedTargetPos = null;
      this.shotsFired = 0;
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.centurion.getTarget();
      return target != null && target.isAlive();
   }

   public void stop() {
      this.centurion.setShooting(false);
      this.centurion.setCooldown(360.0F);
      this.lockedTargetPos = null;
      this.shotsFired = 0;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.centurion.getTarget();
      if (target != null && target.isAlive() && this.centurion.hasLineOfSight(target)) {
         float cooldown = this.centurion.getCooldown();
         this.centurion.setCooldown(Math.max(cooldown - 1.0F, 0.0F));
         if (this.centurion.isShooting()) {
            this.centurion.getNavigation().stop();
         }

         if (cooldown == 60.0F) {
            this.centurion.setShooting(true);
            this.centurion.triggerAnim("attacking", "shooting");
            Vec3 toTarget = target.position().add(0.0D, (double)target.getBbHeight() * 0.75D, 0.0D).subtract(this.centurion.position()).normalize();
            Vec3 leftOffset = toTarget.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize().scale(1.5D);
            this.lockedTargetPos = target.position().add(leftOffset).add(0.0D, (double)target.getBbHeight() * 0.7D, 0.0D);
            this.shotsFired = 0;
            Vec3 diff = this.lockedTargetPos.subtract(this.centurion.position());
            double yaw = Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0D;
            this.centurion.setYRot((float)yaw);
            this.centurion.yRotO = (float)yaw;
            this.centurion.yHeadRot = (float)yaw;
            this.centurion.setYBodyRot((float)yaw);
            this.centurion.level().playSound((Player)null, this.centurion.getX(), this.centurion.getY(), this.centurion.getZ(), ModSounds.DWARVEN_CENTURION_SHOOTING, this.centurion.getSoundSource(), 1.0F, 1.0F);
         }

         if (this.centurion.isShooting() && this.lockedTargetPos != null) {
            Vec3 diff = this.lockedTargetPos.subtract(this.centurion.position());
            double yaw = Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0D;
            this.centurion.setYRot((float)yaw);
            this.centurion.yRotO = (float)yaw;
            this.centurion.yHeadRot = (float)yaw;
            this.centurion.setYBodyRot((float)yaw);
         }

         if (cooldown <= 48.0F && cooldown >= 30.0F && cooldown % 2.0F == 0.0F && this.lockedTargetPos != null) {
            Vec3 start = this.centurion.position().add(0.0D, 4.0D, 0.0D);
            Vec3 dirToTarget = this.lockedTargetPos.add(0.0D, (double)target.getBbHeight() * 0.6D, 0.0D).subtract(start).normalize();
            Vec3 perpendicular = dirToTarget.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize().scale(0.8D);
            float progress = (60.0F - cooldown) / 30.0F;
            float angle = -(progress - 0.5F) * 2.0F;
            Vec3 shootDir = dirToTarget.add(perpendicular.scale((double)angle)).normalize();
            this.projectileUtil.shootSteamProjectile(this.centurion.level(), this.centurion, shootDir, this.damage);
            ++this.shotsFired;
         }

         if (cooldown == 0.0F) {
            this.centurion.setShooting(false);
            this.centurion.setCooldown(360.0F);
            this.shotsFired = 0;
            this.lockedTargetPos = null;
         }

      } else {
         this.stop();
      }
   }
}
