package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class HandsOffTheCrownDecree implements RoyalDecree {
   public String translationKey() {
      return "decree.antarchy.hands_off_the_crown";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
   }
}
