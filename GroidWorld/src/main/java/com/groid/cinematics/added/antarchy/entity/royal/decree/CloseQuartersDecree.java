package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class CloseQuartersDecree implements RoyalDecree {
   public String translationKey() {
      return "decree.antarchy.close_quarters";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
      king.requestCloseQuartersAssault(target);
   }

   public RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      return king.evaluateCloseQuarters(target);
   }

   public int countdownTicks(KingEntity king, LivingEntity target) {
      return king.closeQuartersCountdownTicks(target);
   }

   public int contextWeight(KingEntity king, LivingEntity target) {
      return 4 + king.behaviorScore(KingEntity.Behavior.RANGED);
   }
}
