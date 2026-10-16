// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;

public final class PaimonDisabledMove extends PaimonMove {
   public PaimonDisabledMove(PaimonEntity boss) {
      super(boss, MoveId.ROYAL_CLEAVE_CHAIN);
   }

   protected void begin() {
   }

   protected void update() {
   }

   public boolean recovering() {
      return true;
   }
}
