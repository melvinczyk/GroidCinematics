package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.entity.TetsucabraEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/** GROID: cut to the animation reset (the theme, the spawn flag and the quest counters are not ported). */
public class TetsuRoarResetProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (entity instanceof TetsucabraEntity) {
            ((TetsucabraEntity)entity).setAnimation("empty");
         }
      }
   }
}
