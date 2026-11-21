// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;

public final class PaimonClientClock {
   private static long last = Util.getMillis();
   private static long paused;

   private PaimonClientClock() {
   }

   public static long now() {
      long raw = Util.getMillis();
      if (Minecraft.getInstance().isPaused()) {
         paused += Math.max(0L, raw - last);
      }

      last = raw;
      return raw - paused;
   }

   public static void reset() {
      last = Util.getMillis();
      paused = 0L;
   }
}
