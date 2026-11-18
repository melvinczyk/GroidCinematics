package com.groid.cinematics.added.specialmobs.lib;

import net.minecraft.world.entity.LivingEntity;

/** GROID: the entity event Special Mobs broadcasts through Crust's EntityEventHelper (vanilla's id). */
public enum EntityEventHelper {
   TELEPORT_TRAIL_PARTICLES(46);

   public final byte ID;

   EntityEventHelper(int id) {
      this.ID = (byte) id;
   }

   public void broadcast(LivingEntity entity) {
      entity.level().broadcastEntityEvent(entity, this.ID);
   }
}
