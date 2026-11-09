package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.entity.Entity;

public final class EdgeDist {
   private EdgeDist() {
   }

   public static double horiz(Entity var0, Entity var1) {
      double var2 = var1.getX() - var0.getX();
      double var4 = var1.getZ() - var0.getZ();
      double var6 = Math.sqrt(var2 * var2 + var4 * var4);
      double var8 = Math.max(0.0D, (double)var1.getBbWidth() * 0.5D - 1.5D);
      return Math.max(0.0D, var6 - var8);
   }

   public static double horizSqr(Entity var0, Entity var1) {
      double var2 = horiz(var0, var1);
      return var2 * var2;
   }
}
