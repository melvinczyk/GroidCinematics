package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class SkyIsMineDecree implements RoyalDecree {
   private static final int AIRBORNE_LIMIT_TICKS = 10;
   private final Map<UUID, Integer> airborneTicks = new HashMap();

   public String translationKey() {
      return "decree.antarchy.the_sky_is_mine";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
   }

   public RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      if (!target.onGround() && !target.isPassenger() && !target.isInWater() && !target.isInLava() && !target.onClimbable()) {
         return this.airborneTicks.merge(target.getUUID(), 1, Integer::sum) > 10 ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
      } else {
         this.airborneTicks.remove(target.getUUID());
         return RoyalDecree.Evaluation.COMPLIANT;
      }
   }

   public int contextWeight(KingEntity king, LivingEntity target) {
      return 4 + king.behaviorScore(KingEntity.Behavior.AIRBORNE);
   }

   public void onKingDisplaced(LivingEntity target) {
      this.airborneTicks.remove(target.getUUID());
   }

   public void onEnded() {
      this.airborneTicks.clear();
   }
}
