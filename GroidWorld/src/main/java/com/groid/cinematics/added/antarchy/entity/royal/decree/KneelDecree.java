package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class KneelDecree implements RoyalDecree {
   private static final long KNEEL_TICKS = 100L;
   private final Map<UUID, Long> deadlines = new HashMap();

   public String translationKey() {
      return "decree.antarchy.kneel";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
      this.deadlines.computeIfAbsent(target.getUUID(), (ignored) -> level.getGameTime() + 100L);
   }

   public RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      if (target.isCrouching()) {
         return RoyalDecree.Evaluation.COMPLETE;
      } else {
         long deadline = this.deadlines.computeIfAbsent(target.getUUID(), (ignored) -> level.getGameTime() + 100L);
         return level.getGameTime() >= deadline ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
      }
   }

   public int countdownTicks(KingEntity king, LivingEntity target) {
      long now = king.level().getGameTime();
      return (int)Math.max(0L, this.deadlines.getOrDefault(target.getUUID(), now + 100L) - now);
   }

   public void onEnded() {
      this.deadlines.clear();
   }
}
