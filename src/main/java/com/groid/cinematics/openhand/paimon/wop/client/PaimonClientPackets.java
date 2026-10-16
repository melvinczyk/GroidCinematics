// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonArenaClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.ui.PaimonDialogueClient;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonArenaS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonDialogueS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;

public final class PaimonClientPackets {
   private PaimonClientPackets() {
   }

   public static void fx(PaimonFxS2C packet) {
      PaimonClientEvents.ensureWorld();
      PaimonVfxClient.accept(packet);
   }

   public static void dialogue(PaimonDialogueS2C packet) {
      PaimonClientEvents.ensureWorld();
      PaimonDialogueClient.accept(packet);
   }

   public static void arena(PaimonArenaS2C packet) {
      PaimonClientEvents.ensureWorld();
      PaimonArenaClient.accept(packet);
   }
}
