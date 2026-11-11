package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider;

import java.util.EnumSet;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DwarvenSpiderGuardianMeleeAttackGoal extends Goal {
   protected final DwemerSpiderGuardianEntity mob;
   private final double speed;
   private final int attackDistance;
   private static final int RECOVERY_TICKS = 6;
   private static final double ATTACK_RANGE_SQ = 8.0D;
   private static final float TURN_SPEED = 10.0F;
   private long lastUpdateTime;
   private int cooldown = 0;
   private int attackTicks = 0;
   private boolean hitADone = false;
   private boolean hitBDone = false;
   private boolean soundDone = false;
   private DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.NONE;
   private static final int ATTACK_DURATION = 15;
   private static final int ATTACK1_DURATION = 30;
   private static final int ATTACK_DOUBLE_DURATION = 40;
   private static final int ATTACK_DELAY_DURATION = 46;
   private static final int ATTACK_HIT = 8;
   private static final int ATTACK1_HIT = 14;
   private static final int DOUBLE_HIT_1 = 14;
   private static final int DOUBLE_HIT_2 = 26;
   private static final int ATTACK_DELAY_HIT = 32;
   private static final int SOUND_ATTACK1_TICK = 4;
   private static final int SOUND_DOUBLE_TICK = 4;
   private static final int SOUND_DELAY_TICK = 8;

   public DwarvenSpiderGuardianMeleeAttackGoal(DwemerSpiderGuardianEntity mob, double speed, int attackDistance) {
      this.mob = mob;
      this.speed = speed;
      this.attackDistance = attackDistance;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      long t = this.mob.level().getGameTime();
      if (t - this.lastUpdateTime < 20L) {
         return false;
      } else {
         this.lastUpdateTime = t;
         LivingEntity target = this.mob.getTarget();
         if (target instanceof Player) {
            Player p = (Player)target;
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }
         }

         if (target != null && target.isAlive()) {
            Path path = this.mob.getNavigation().createPath(target, 0);
            if (path != null) {
               return true;
            } else {
               return this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ()) <= 8.0D && !this.mob.isShooting();
            }
         } else {
            return false;
         }
      }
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
      this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hitADone = false;
      this.hitBDone = false;
      this.soundDone = false;
      this.cooldown = 0;
   }

   public void stop() {
      this.mob.setAggressive(false);
      this.mob.setSwinging(false);
      this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hitADone = false;
      this.hitBDone = false;
      this.soundDone = false;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
         if (!this.mob.isSwinging() && this.cooldown > 0) {
            this.cooldown = Math.max(0, this.cooldown - 1);
         }

         double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         if (!this.mob.isSwinging()) {
            Path path = this.mob.getNavigation().createPath(target, this.attackDistance);
            if (path != null) {
               this.mob.getNavigation().moveTo(path, this.speed);
            }
         } else {
            this.mob.getNavigation().stop();
         }

         if (!this.mob.isSwinging() && this.cooldown == 0 && distSq <= 8.0D) {
            this.startNewAttack();
         }

         if (this.mob.isSwinging()) {
            this.turnTowardTargetSmooth(target);
            ++this.attackTicks;
            this.handleAttackSoundTimeline();
            switch (this.currentAttack.ordinal()) {
               case 0:
                  this.endAttack();
                  break;
               case 1:
                  this.handleAttackSingleHit(target, distSq, 14, 30);
                  break;
               case 2:
                  this.handleAttackDoubleHit(target, distSq);
                  break;
               case 3:
                  this.handleAttackSingleHit(target, distSq, 32, 46);
            }
         }

      } else {
         this.stop();
      }
   }

   private void startNewAttack() {
      this.mob.setSwinging(true);
      this.attackTicks = 0;
      this.hitADone = false;
      this.hitBDone = false;
      this.soundDone = false;
      double r = Math.random();
      if (r < 0.33D) {
         this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.ATTACK1;
         this.mob.setAttackName("attack1");
      } else if (r < 0.66D) {
         this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.ATTACK_DOUBLE;
         this.mob.setAttackName("attack_double");
      } else {
         this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.ATTACK_DELAY;
         this.mob.setAttackName("attack_delay");
      }

      this.mob.triggerAnim("attacking", this.mob.getAttackName());
   }

   private void handleAttackSoundTimeline() {
      if (!this.soundDone) {
         byte var10000;
         switch (this.currentAttack.ordinal()) {
            case 1:
               var10000 = 4;
               break;
            case 2:
               var10000 = 4;
               break;
            case 3:
               var10000 = 8;
               break;
            default:
               var10000 = -1;
         }

         int soundTick = var10000;
         if (soundTick > 0 && this.attackTicks == soundTick) {
            switch (this.currentAttack.ordinal()) {
               case 1:
                  this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPIDER_ATTACK_2, this.mob.getSoundSource(), 0.85F, 0.9F + this.mob.getRandom().nextFloat() * 0.2F);
                  break;
               case 2:
                  this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPIDER_ATTACK_DOUBLE_1, this.mob.getSoundSource(), 0.9F, 0.9F + this.mob.getRandom().nextFloat() * 0.2F);
                  break;
               case 3:
                  this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.DWARVEN_SPIDER_ATTACK_DELAY_1, this.mob.getSoundSource(), 0.85F, 0.9F + this.mob.getRandom().nextFloat() * 0.2F);
            }

            this.soundDone = true;
         }

      }
   }

   private void handleAttackSingleHit(LivingEntity target, double distSq, int hitTick, int durationTicks) {
      if (!this.hitADone && this.attackTicks == hitTick) {
         this.doHitOnce(target, distSq);
         this.hitADone = true;
      }

      if (this.attackTicks >= durationTicks) {
         this.endAttack();
      }

   }

   private void handleAttackDoubleHit(LivingEntity target, double distSq) {
      if (!this.hitADone && this.attackTicks == 14) {
         this.doHitOnce(target, distSq);
         this.hitADone = true;
      }

      if (!this.hitBDone && this.attackTicks == 26) {
         this.doHitOnce(target, distSq);
         this.hitBDone = true;
      }

      if (this.attackTicks >= 40) {
         this.endAttack();
      }

   }

   private void doHitOnce(LivingEntity target, double distSq) {
      if (distSq <= 9.0D) {
         this.mob.doHurtTarget(target);
      }

   }

   private void endAttack() {
      this.mob.setSwinging(false);
      this.currentAttack = DwarvenSpiderGuardianMeleeAttackGoal.AttackVariant.NONE;
      this.attackTicks = 0;
      this.hitADone = false;
      this.hitBDone = false;
      this.soundDone = false;
      this.cooldown = 6;
   }

   private void turnTowardTargetSmooth(LivingEntity target) {
      double dx = target.getX() - this.mob.getX();
      double dz = target.getZ() - this.mob.getZ();
      if (!(dx * dx + dz * dz < 1.0E-6D)) {
         float desiredYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
         float newYaw = Mth.approachDegrees(this.mob.getYRot(), desiredYaw, 10.0F);
         this.mob.setYRot(newYaw);
         float headNew = Mth.approachDegrees(this.mob.getYHeadRot(), desiredYaw, 15.0F);
         this.mob.setYHeadRot(headNew);
      }
   }

   private static enum AttackVariant {
      NONE,
      ATTACK1,
      ATTACK_DOUBLE,
      ATTACK_DELAY;
   }
}
