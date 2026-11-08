package com.groid.cinematics.added.m3h.procedures;

public class BleedingActiveTickConditionProcedure {
   public static boolean execute(double amplifier, double duration) {
      double baseRate = 0.0D;
      double rateWithAmplifier = 0.0D;
      baseRate = 50.0D;
      rateWithAmplifier = baseRate / Math.pow(2.0D, amplifier);
      if (Math.floor(rateWithAmplifier) > 0.0D) {
         return duration % Math.floor(rateWithAmplifier) == 0.0D;
      } else {
         return true;
      }
   }
}
