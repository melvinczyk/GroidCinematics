package com.groid.cinematics.added.antarchy.entity.royal.decree;

import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public final class NoRespiteDecree implements RoyalDecree {
   public String translationKey() {
      return "decree.antarchy.no_respite";
   }

   public void apply(ServerLevel level, KingEntity king, LivingEntity target) {
   }
}
