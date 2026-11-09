package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class GumFlee {
   private GumFlee() {
   }

   public static boolean groundFlee(Entity var0) {
      return false && var0.isVehicle();
   }

   public static boolean clearForTakeoff(KingGumborahEntity var0) {
      if (EagleDrop.busy(var0)) {
         return true;
      } else {
         var0.landing = false;
         int var1 = var0.action();
         if (var1 != 0 && var1 != 9) {
            var0.scheduledTicks.clear();
            var0.scheduledJobs.clear();
            var0.startAction(0);
         }

         return false;
      }
   }

   public static boolean knocksOut(KingGumborahEntity var0, DamageSource var1) {
      if (false) {
         return false;
      } else {
         Entity var2 = var1 == null ? null : var1.getEntity();
         return var2 instanceof Player;
      }
   }

   public static String message(KingGumborahEntity var0, String var1) {
      return false ? "King Gumborah is badly hurt and flies off to recover!" : var1;
   }
}
