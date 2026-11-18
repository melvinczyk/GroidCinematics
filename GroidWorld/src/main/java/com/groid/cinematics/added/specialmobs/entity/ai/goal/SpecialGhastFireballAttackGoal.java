package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ghast._SpecialGhastEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class SpecialGhastFireballAttackGoal extends Goal {
   private final _SpecialGhastEntity ghast;
   private int chargeTime;

   public SpecialGhastFireballAttackGoal(_SpecialGhastEntity entity) {
      this.ghast = entity;
   }

   public boolean canUse() {
      return this.ghast.getTarget() != null;
   }

   public void start() {
      this.chargeTime = 0;
   }

   public void stop() {
      this.ghast.setCharging(false);
   }

   public void tick() {
      LivingEntity target = this.ghast.getTarget();
      if (target != null) {
         SpecialMobData<_SpecialGhastEntity> data = this.ghast.getSpecialData();
         if (target.distanceToSqr(this.ghast) < (double)(data.getRangedAttackMaxRange() * data.getRangedAttackMaxRange()) && this.ghast.hasLineOfSight(target)) {
            ++this.chargeTime;
            if (this.chargeTime == data.getRangedAttackCooldown() >> 1 && !this.ghast.isSilent()) {
               LevelEventHelper.GHAST_WARN.play(this.ghast);
            }

            if (this.chargeTime >= data.getRangedAttackCooldown()) {
               this.ghast.performRangedAttack(target, 1.0F);
               this.chargeTime = data.getRangedAttackCooldown() - data.getRangedAttackMaxCooldown();
            }
         } else if (this.chargeTime > 0) {
            --this.chargeTime;
         }

         this.ghast.setCharging(this.chargeTime > data.getRangedAttackCooldown() >> 1);
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
