package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class DoNotRunDecree implements RoyalDecree {
   public String translationKey() {
      return "decree.antarchy.do_not_run";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
   }

   public RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      return target.isSprinting() ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
   }

   public int contextWeight(KingEntity king, LivingEntity target) {
      return 4 + king.behaviorScore(KingEntity.Behavior.SPRINTING);
   }
}
