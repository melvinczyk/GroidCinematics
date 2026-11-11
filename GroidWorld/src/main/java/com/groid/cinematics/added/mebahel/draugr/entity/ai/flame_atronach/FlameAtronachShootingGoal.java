package com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach;

import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvent;

public class FlameAtronachShootingGoal extends Goal {
   private final ProjectileUtil projectileUtil;
   private final FlameAtronachEntity actor;
   private final MovementUtil movementUtil;
   private final int STRAFE_DISTANCE = 2;
   private String chosenAnim = null;
   private int ATTACK_COOLDOWN = 20;
   private float damage;
   private static final String[] ATTACK_ANIMS = new String[]{"attack1", "attack2", "attackrotate", "attackdual"};

   public FlameAtronachShootingGoal(FlameAtronachEntity actor, float damage) {
      this.actor = actor;
      this.damage = damage;
      this.movementUtil = new MovementUtil(this.actor, 6.0D);
      this.projectileUtil = new ProjectileUtil();
   }

   private boolean isValidTarget(LivingEntity target) {
      if (target != null && target.isAlive()) {
         if (target == this.actor) {
            return false;
         } else if (this.actor.isSummoned() && this.actor.isOwner(target)) {
            return false;
         } else {
            if (target instanceof Player) {
               Player p = (Player)target;
               if (p.isCreative() || p.isSpectator()) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public boolean canUse() {
      return this.isValidTarget(this.actor.getTarget());
   }

   public boolean canContinueToUse() {
      return this.isValidTarget(this.actor.getTarget());
   }

   public void start() {
      this.actor.setCooldown(61);
      this.actor.setShooting(false);
   }

   public void stop() {
      this.actor.setCooldown(61);
      this.actor.setShooting(false);
      this.actor.getNavigation().stop();
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
      this.actor.setDeltaMovement(0.0D, this.actor.getDeltaMovement().y, 0.0D);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.actor.getTarget();
      if (target != null && target.isAlive()) {
         this.movementUtil.maintainRangedPosition(target);
         if (this.actor.getSensing().hasLineOfSight(target)) {
            this.actor.setCooldown(Math.max(this.actor.getCooldown() - 1, 0));
            if (this.actor.getCooldown() == 40) {
               this.actor.setShooting(true);
               this.chosenAnim = this.pickRandomAttackAnim();
               this.actor.triggerAnim("main", this.chosenAnim);
            }

            if (this.actor.getCooldown() == 0) {
               this.actor.setCooldown(61);
               this.actor.setShooting(false);
            }

            if (Objects.equals(this.chosenAnim, ATTACK_ANIMS[3])) {
               this.ATTACK_COOLDOWN = 12;
            } else if (Objects.equals(this.chosenAnim, ATTACK_ANIMS[2])) {
               this.ATTACK_COOLDOWN = 18;
            } else {
               this.ATTACK_COOLDOWN = 16;
            }

            if (this.actor.getCooldown() == this.ATTACK_COOLDOWN + 6) {
               this.playShootingSound(ModSounds.FLAME_ATRONACH_ATTACK_1);
            } else if (this.actor.getCooldown() == this.ATTACK_COOLDOWN) {
               this.projectileUtil.shootFirebolt(target, this.actor, this.damage);
               this.playShootingSound(ModSounds.FIREBOLT_FIRE);
            } else if (this.actor.getCooldown() == 0) {
               this.actor.setCooldown(61);
               this.actor.setShooting(false);
            } else if (this.actor.getCooldown() > 25 && this.actor.getCooldown() < 61) {
               this.actor.setShooting(false);
            }
         } else {
            this.actor.setShooting(false);
            this.actor.setCooldown(61);
         }

      } else {
         this.stop();
      }
   }

   private String pickRandomAttackAnim() {
      return ATTACK_ANIMS[this.actor.getRandom().nextInt(ATTACK_ANIMS.length)];
   }

   private void playShootingSound(SoundEvent sound) {
      this.actor.level().playSound((Player)null, this.actor.getX(), this.actor.getY(), this.actor.getZ(), sound, this.actor.getSoundSource(), 0.85F + this.actor.getRandom().nextFloat() * 0.2F, 0.8F + this.actor.getRandom().nextFloat() * 0.4F);
   }
}
