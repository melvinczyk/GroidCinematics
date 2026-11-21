package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrScourgeEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DraugrIceSpikeSpellGoal extends Goal {
   private final DraugrScourgeEntity actor;
   private final float iceSpikeDamage;
   private final float frostBiteDamage;
   private final ProjectileUtil projectileUtil;
   private final MovementUtil movementUtil;
   private boolean castIceSpike = true;
   private static final int COOLDOWN_TICKS = 140;
   private static final int SHOOT_START = 60;
   private static final int SHOOT_END = 10;
   private static final int SHOOT_INTERVAL = 5;

   public DraugrIceSpikeSpellGoal(DraugrScourgeEntity actor, float frostbiteDamage, float iceSpikeDamage) {
      this.actor = actor;
      this.frostBiteDamage = frostbiteDamage;
      this.iceSpikeDamage = iceSpikeDamage;
      this.movementUtil = new MovementUtil(this.actor, 8.0D);
      this.projectileUtil = new ProjectileUtil();
   }

   public boolean canUse() {
      LivingEntity livingEntity = this.actor.getTarget();
      if (livingEntity instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return livingEntity != null && livingEntity.isAlive() && this.actor.getHasSpawned();
   }

   public void start() {
      this.actor.setCooldown(140);
      this.actor.setShooting(false);
   }

   public void stop() {
      this.actor.setCooldown(141);
      this.actor.setShooting(false);
      this.actor.getMoveControl().strafe(0.0F, 0.0F);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public boolean canContinueToUse() {
      LivingEntity livingEntity = this.actor.getTarget();
      if (livingEntity instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return livingEntity != null && livingEntity.isAlive() && this.actor.getHasSpawned();
   }

   public void tick() {
      if (!this.actor.isUsingPotion() && this.actor.getHealTicks() <= 0) {
         LivingEntity target = this.actor.getTarget();
         if (target != null && target.isAlive()) {
            this.movementUtil.maintainRangedPosition(target);
            if (!this.actor.getSensing().hasLineOfSight(target)) {
               this.actor.setShooting(false);
               this.actor.setCooldown(140);
            } else {
               this.actor.setCooldown(Math.max(this.actor.getCooldown() - 1, 0));
               int cd = this.actor.getCooldown();
               if (this.castIceSpike) {
                  this.handleIceSpike(target, cd);
               } else {
                  this.handleFrostbite(target, cd);
               }

            }
         } else {
            this.stop();
         }
      } else {
         this.actor.setShooting(false);
         this.actor.getNavigation().stop();
      }
   }

   private void handleIceSpike(LivingEntity target, int cd) {
      if (cd == 60) {
         this.actor.setAttackName("ice_spike");
         this.actor.setShooting(true);
         this.actor.triggerAnim("attacking", this.actor.getAttackName());
      }

      if (cd == 30) {
         this.projectileUtil.shootProjectile(target, this.actor, this.iceSpikeDamage, new Vec3(0.0D, 0.0D, 0.0D));
         this.actor.level().playSound((Player)null, this.actor.getX(), this.actor.getY(), this.actor.getZ(), ModSounds.DRAUGR_ICE_SPIKE, this.actor.getSoundSource(), 0.75F + this.actor.getRandom().nextFloat() * 0.2F, 0.8F + this.actor.getRandom().nextFloat() * 0.4F);
      }

      if (cd == 0) {
         this.castIceSpike = Math.random() < 0.65D;
         this.actor.setCooldown(140);
         this.actor.setShooting(false);
      }

   }

   private void handleFrostbite(LivingEntity target, int cd) {
      if (cd == 60) {
         this.actor.setAttackName("frostbite");
         this.actor.setShooting(true);
         this.actor.triggerAnim("attacking", this.actor.getAttackName());
      }

      if (cd == 50) {
         this.actor.level().playSound((Player)null, this.actor.getX(), this.actor.getY(), this.actor.getZ(), ModSounds.DRAUGR_FROST_SPELL, this.actor.getSoundSource(), 0.75F + this.actor.getRandom().nextFloat() * 0.2F, 0.8F + this.actor.getRandom().nextFloat() * 0.4F);
      }

      if (cd <= 50 && cd >= 10 && cd % 5 == 0) {
         this.projectileUtil.shootFrostBiteProjectile(target, this.actor, this.frostBiteDamage, new Vec3(0.0D, 0.0D, 0.0D));
      }

      if (cd == 0) {
         this.castIceSpike = Math.random() < 0.65D;
         this.actor.setShooting(false);
         this.actor.setCooldown(140);
      }

   }
}
