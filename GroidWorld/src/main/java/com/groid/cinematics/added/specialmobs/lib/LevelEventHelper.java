package com.groid.cinematics.added.specialmobs.lib;

import net.minecraft.world.entity.Entity;

/** GROID: the level events (sounds) Special Mobs plays through Crust's LevelEventHelper; ids are vanilla's LevelEvent constants. */
public enum LevelEventHelper {
   GHAST_WARN(1015),
   GHAST_SHOOT(1016),
   BLAZE_SHOOT(1018),
   ZOMBIE_CONVERTED_TO_DROWNED(1040);

   public final int ID;

   LevelEventHelper(int id) {
      this.ID = id;
   }

   public void play(Entity entity) {
      if (!entity.isSilent()) entity.level().levelEvent(null, this.ID, entity.blockPosition(), 0);
   }
}
