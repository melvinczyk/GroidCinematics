package com.groid.cinematics.added.monsterexpansion.entity.ai;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;

public class SwitchTargetGoal extends Goal {
   private final AbstractLargeMonster<?, ?> largeMonster;
   private final int switchIntervalBase;
   private int cooldownTimer;

   public SwitchTargetGoal(AbstractLargeMonster<?, ?> largeMonster) {
      this.largeMonster = largeMonster;
      this.switchIntervalBase = 200;
      this.cooldownTimer = this.switchIntervalBase;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      if (this.cooldownTimer-- > 0) {
         return false;
      } else {
         this.cooldownTimer = this.switchIntervalBase + this.largeMonster.getRandom().nextInt(60);
         return this.largeMonster.getTarget() != null && !this.getPotentialTargets().isEmpty();
      }
   }

   public void start() {
      List<LivingEntity> potentialTargets = this.getPotentialTargets();
      if (!potentialTargets.isEmpty()) {
         LivingEntity currentTarget = this.largeMonster.getTarget();
         LivingEntity newTarget = (LivingEntity)potentialTargets.get(this.largeMonster.getRandom().nextInt(potentialTargets.size()));
         float currentThreat = 0.0F;
         if (currentTarget != null) {
            currentThreat = this.largeMonster.getTotalThreat(currentTarget.getUUID());
         }

         float newTargetExistingThreat = this.largeMonster.getTotalThreat(newTarget.getUUID());
         float threatDiff = currentThreat - newTargetExistingThreat;
         float threatToAdd = Math.max(500.0F, threatDiff + 100.0F);
         this.largeMonster.applyTemporaryThreat(newTarget.getUUID(), threatToAdd, 100);
      }
   }

   private List<LivingEntity> getPotentialTargets() {
      LivingEntity currentTarget = this.largeMonster.getTarget();
      return this.largeMonster.level().getEntitiesOfClass(LivingEntity.class, this.largeMonster.getBoundingBox().inflate(32.0D), (entity) -> {
         if (entity != this.largeMonster && entity.isAlive()) {
            if (entity == currentTarget) {
               return false;
            } else if (this.largeMonster.isThreatExcluded(entity.getUUID())) {
               return false;
            } else if (!(entity instanceof Player)) {
               return false;
            } else {
               Player player = (Player)entity;
               return !player.isCreative() && !player.isSpectator();
            }
         } else {
            return false;
         }
      });
   }
}
