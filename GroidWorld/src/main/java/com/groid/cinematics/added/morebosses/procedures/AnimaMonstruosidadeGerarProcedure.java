package com.groid.cinematics.added.morebosses.procedures;

import com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity;
import net.minecraft.world.entity.Entity;

public class AnimaMonstruosidadeGerarProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (entity instanceof CopperMonstrosityEntity) {
            ((CopperMonstrosityEntity)entity).setAnimation("spawn");
         }

      }
   }
}
