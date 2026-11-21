package com.groid.cinematics.added.antarchy.effect;

import javax.annotation.Nullable;
import net.minecraft.world.effect.MobEffect;

/**
 * GROID: the royal effects the original looked up. Commanded (the King's Royal Muster turning nearby monsters to his side) needs Antarchy's commanded-mob
 * mixins, and Dilated/Contracted are Anthology's time effects: none is ported, so each is null and the code that uses them skips (as it did with them missing).
 */
public final class RoyalEffectHooks {
   private RoyalEffectHooks() {
   }

   public static @Nullable MobEffect commandedHolder() {
      return null;
   }

   public static @Nullable MobEffect dilatedHolder() {
      return null;
   }

   public static @Nullable MobEffect contractedHolder() {
      return null;
   }
}
