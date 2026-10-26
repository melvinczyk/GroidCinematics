// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

public enum EncounterState {
   WAITING,
   PHASE_ONE,
   FALLING,
   MERCY,
   ABANDONED,
   REVIVING,
   PHASE_TWO,
   SPARING,
   FRIENDLY;

   public boolean fighting() {
      return this == PHASE_ONE || this == PHASE_TWO;
   }

   public boolean fallen() {
      return this == FALLING || this == MERCY || this == ABANDONED;
   }

   public static EncounterState decode(int id) {
      return id >= 0 && id < values().length ? values()[id] : WAITING;
   }

   // $FF: synthetic method
   private static EncounterState[] $values() {
      return new EncounterState[]{WAITING, PHASE_ONE, FALLING, MERCY, ABANDONED, REVIVING, PHASE_TWO, SPARING, FRIENDLY};
   }
}
