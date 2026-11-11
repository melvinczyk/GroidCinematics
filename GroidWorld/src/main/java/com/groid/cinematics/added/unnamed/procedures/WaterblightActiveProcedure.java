package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class WaterblightActiveProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (entity instanceof Player) {
            Player _player = (Player)entity;
            _player.getFoodData().setSaturation(0.0F);
         }

      }
   }
}
