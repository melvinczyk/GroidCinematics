package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.phys.Vec3;

public final class EagleFix {
   private EagleFix() {
   }

   public static boolean force(KingGumborahEntity var0, EagleDrop.St var1, Vec3 var2) {
      try {
         if (var1.t >= 60 && var2 != null) {
            if (var2.distanceTo(var0.position()) > 96.0D) {
               return false;
            } else {
               var0.setPos(var2.x, var2.y, var2.z);
               var0.setDeltaMovement(Vec3.ZERO);
               return true;
            }
         } else {
            return false;
         }
      } catch (RuntimeException var4) {
         return false;
      }
   }
}
