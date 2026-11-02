package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.world.entity.Entity;

public class AnimationsLOOPProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else if (((MechMonstrosityEntity)entity).animationprocedure.equals("A04")) {
         return true;
      } else {
         return ((MechMonstrosityEntity)entity).animationprocedure.equals("A06");
      }
   }
}
