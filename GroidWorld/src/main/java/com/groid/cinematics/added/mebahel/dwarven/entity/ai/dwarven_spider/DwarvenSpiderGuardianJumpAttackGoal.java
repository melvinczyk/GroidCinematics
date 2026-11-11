package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider;

import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DwarvenSpiderGuardianJumpAttackGoal extends Goal {
   private final DwemerSpiderGuardianEntity guardian;
   private boolean hasDealtDamage = false;
   private static final int MAX_COOLDOWN = 280;
   private static final double MIN_DISTANCE = 5.0D;
   private static final double MAX_DISTANCE = 12.0D;
   private static final int ANIM_TICK = 50;
   private static final int JUMP_TICK = 41;
   private static final int DAMAGE_TICK = 29;

   public DwarvenSpiderGuardianJumpAttackGoal(DwemerSpiderGuardianEntity guardian) {
      this.guardian = guardian;
   }

   public boolean canUse() {
      LivingEntity t = this.guardian.getTarget();
      if (t != null && t.isAlive()) {
         if (t instanceof Player) {
            Player p = (Player)t;
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }
         }

         return this.guardian.getCooldown() <= 0.0F;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      LivingEntity t = this.guardian.getTarget();
      if (t != null && t.isAlive()) {
         if (t instanceof Player) {
            Player p = (Player)t;
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }
         }

         return this.guardian.getCooldown() > 0.0F;
      } else {
         return false;
      }
   }

   public void start() {
      this.guardian.setCooldown(101.0F);
      this.hasDealtDamage = false;
      this.guardian.setShooting(false);
   }

   public void stop() {
      this.hasDealtDamage = false;
      this.guardian.setShooting(false);
      this.guardian.setCooldown(280.0F);
   }

   public void tick() {
      LivingEntity livingEntity = this.guardian.getTarget();
      if (livingEntity != null && livingEntity.isAlive()) {
         if (this.guardian.isShooting()) {
            this.guardian.getNavigation().stop();
         }

         this.guardian.setCooldown(Math.max(this.guardian.getCooldown() - 1.0F, 0.0F));
         if (!(this.guardian.getCooldown() > 101.0F)) {
            double dist = (double)this.guardian.distanceTo(livingEntity);
            boolean inRange = dist < 10.0D && dist >= 5.0D && dist <= 12.0D;
            if (inRange) {
               if (this.guardian.isShooting() && this.guardian.distanceTo(livingEntity) <= 2.0F && !this.hasDealtDamage && this.guardian.getCooldown() == 29.0F) {
                  livingEntity.hurt(this.guardian.damageSources().mobAttack(this.guardian), ModEntityDamageConfig.dwemerSpiderGuardianEntityJumpDamage);
                  this.guardian.playSound(ModSounds.SWING, 0.8F, 1.2F);
                  livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2, false, false));
                  this.hasDealtDamage = true;
               }

               if (this.guardian.getCooldown() == 41.0F) {
                  Vec3 direction = livingEntity.position().subtract(this.guardian.position()).normalize();
                  Vec3 jumpVelocity;
                  if (dist < 10.0D && dist > 4.0D) {
                     jumpVelocity = new Vec3(direction.x * 1.2D, 0.6D, direction.z * 1.1D);
                  } else {
                     jumpVelocity = new Vec3(direction.x * 0.7D, 0.5D, direction.z * 0.55D);
                  }

                  this.guardian.setDeltaMovement(jumpVelocity);
                  this.guardian.hurtMarked = true;
               } else if (this.guardian.getCooldown() == 50.0F) {
                  this.guardian.triggerAnim("attacking", "jump_attack");
                  this.guardian.setShooting(true);
               } else if (this.guardian.getCooldown() == 48.0F) {
                  this.guardian.playSound(ModSounds.DWARVEN_SPIDER_JUMP_ATTACK, 0.6F, 0.85F);
               } else if (this.guardian.getCooldown() == 0.0F) {
                  this.hasDealtDamage = false;
                  this.guardian.setShooting(false);
                  this.stop();
               } else if (this.guardian.getCooldown() <= 100.0F && this.guardian.getCooldown() > 24.0F) {
                  this.hasDealtDamage = false;
                  this.guardian.setShooting(false);
               }
            } else {
               this.hasDealtDamage = false;
               this.guardian.setShooting(false);
               if (this.guardian.getCooldown() <= 101.0F) {
                  this.guardian.setCooldown(101.0F);
               }
            }

         }
      } else {
         this.stop();
      }
   }
}
