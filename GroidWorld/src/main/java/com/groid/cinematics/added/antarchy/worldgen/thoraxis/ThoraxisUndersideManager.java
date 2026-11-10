package com.groid.cinematics.added.antarchy.worldgen.thoraxis;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** GROID: Antarchy's Thoraxis dimension (its upside-down underside) is not ported: no level is it, nothing is ever in its underside. */
public final class ThoraxisUndersideManager {
   private ThoraxisUndersideManager() {
   }

   public static void applyUndersideInversion(LivingEntity living) {
   }

   public static boolean isUndersideCeilingSpawn(EntityType<?> type, ServerLevelAccessor level, BlockPos pos) {
      return false;
   }

   public static boolean isUndersideCeilingSpot(ServerLevelAccessor level, BlockPos pos, EntityType<?> type) {
      return false;
   }

   public static boolean isThoraxis(Level level) {
      return false;
   }

   public static boolean isInUnderside(Entity entity) {
      return false;
   }

   public static boolean shouldInvertInUnderside(Entity entity) {
      return false;
   }
}
