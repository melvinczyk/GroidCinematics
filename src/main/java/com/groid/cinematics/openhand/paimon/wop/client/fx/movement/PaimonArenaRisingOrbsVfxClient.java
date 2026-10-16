// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.movement;

import com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonCeremonyClient;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class PaimonArenaRisingOrbsVfxClient {
   private PaimonArenaRisingOrbsVfxClient() {
   }

   public static void tick() {
      PaimonCeremonyClient.tick();
   }

   public static void render(RenderLevelStageEvent event) {
   }

   public static void clear() {
      PaimonCeremonyClient.clear();
   }
}
