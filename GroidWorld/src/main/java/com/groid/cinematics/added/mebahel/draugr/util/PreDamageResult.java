package com.groid.cinematics.added.mebahel.draugr.util;

public final class PreDamageResult {
   public final boolean cancel;
   public final float finalAmount;
   public final DamageElementUtil.ElementResult element;

   public PreDamageResult(boolean cancel, float finalAmount, DamageElementUtil.ElementResult element) {
      this.cancel = cancel;
      this.finalAmount = finalAmount;
      this.element = element;
   }

   public static PreDamageResult cancel() {
      return new PreDamageResult(true, 0.0F, (DamageElementUtil.ElementResult)null);
   }
}
