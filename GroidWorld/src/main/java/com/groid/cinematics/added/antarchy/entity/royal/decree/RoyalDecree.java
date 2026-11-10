package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public interface RoyalDecree {
   String translationKey();

   void apply(ServerLevel var1, KingEntity var2, LivingEntity var3);

   default RoyalDecree.Evaluation evaluate(ServerLevel level, KingEntity king, LivingEntity target) {
      return RoyalDecree.Evaluation.COMPLIANT;
   }

   default int countdownTicks(KingEntity king, LivingEntity target) {
      return -1;
   }

   default String instructionKey() {
      return this.translationKey() + ".subtitle";
   }

   default int contextWeight(KingEntity king, LivingEntity target) {
      return 4;
   }

   default void onKingDisplaced(LivingEntity target) {
   }

   default void onEnded() {
   }

   public static enum Evaluation {
      COMPLIANT,
      VIOLATED,
      COMPLETE;
   }
}
