package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.entity.LivingEntity;

public final class GumRoar {
   static final double FIGHT_RANGE = 48.0D;
   static final double BITE_RANGE = 14.0D;

   private GumRoar() {
   }

   static LivingEntity foe(KingGumborahEntity var0) {
      LivingEntity var1 = var0.getTarget();
      if (var1 == null || !var1.isAlive()) {
         var1 = var0.getLastHurtByMob();
      }

      if (var1 != null && var1.isAlive() && var1 != var0) {
         return var0.distanceToSqr(var1) <= 2304.0D ? var1 : null;
      } else {
         return null;
      }
   }

   public static boolean defend(KingGumborahEntity var0) {
      try {
         if (var0.level().isClientSide) {
            return false;
         } else {
            LivingEntity var1 = foe(var0);
            if (var1 == null) {
               return false;
            } else {
               boolean var2 = var0.distanceToSqr(var1) <= 196.0D;
               int var3 = var0.getRandom().nextInt(var2 ? 3 : 1);
               return var2 && var3 < 2 ? var0.roarBite(var3) : var0.roarBeam(true, var1);
            }
         }
      } catch (Throwable var4) {
         return false;
      }
   }
}
