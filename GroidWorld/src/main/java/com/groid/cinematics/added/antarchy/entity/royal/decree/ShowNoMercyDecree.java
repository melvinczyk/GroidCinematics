package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class ShowNoMercyDecree implements RoyalDecree {
   private static final long IDLE_DAMAGE_LIMIT_TICKS = 80L;

   public String translationKey() {
      return "decree.antarchy.show_no_mercy";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
   }

   public RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      return king.ticksSincePlayerDamage(target) > 80L ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
   }

   public int countdownTicks(KingEntity king, LivingEntity target) {
      return (int)Math.max(0L, 80L - king.ticksSincePlayerDamage(target));
   }
}
