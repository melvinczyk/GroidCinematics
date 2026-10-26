// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.combat.moves.CrimsonHorizonHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.CrimsonHorizonMaximumHandler;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;

public final class CrimsonHorizonVariant {
   private CrimsonHorizonVariant() {
   }

   public static PaimonMove create(PaimonEntity boss) {
      return (PaimonMove)(boss.secondPhase() && boss.getRandom().nextInt(5) == 0 ? new CrimsonHorizonMaximumHandler(boss) : new CrimsonHorizonHandler(boss));
   }
}
