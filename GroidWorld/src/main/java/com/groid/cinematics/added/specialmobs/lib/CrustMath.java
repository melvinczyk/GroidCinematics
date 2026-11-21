package com.groid.cinematics.added.specialmobs.lib;

/** GROID: Crust's colour helpers that Special Mobs' renderers use. */
public final class CrustMath {
   private CrustMath() {}

   public static float getRed(int color) {
      return (color >> 16 & 255) / 255.0F;
   }

   public static float getGreen(int color) {
      return (color >> 8 & 255) / 255.0F;
   }

   public static float getBlue(int color) {
      return (color & 255) / 255.0F;
   }
}
