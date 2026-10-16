// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PaimonAwakeningAfterglow {
   public static final int END = 710;
   private final Map<UUID, PaimonCeremonyClient.Scene> tails = new LinkedHashMap();

   public void handoff(PaimonCeremonyClient.Scene previous, PaimonCeremonyClient.Scene next) {
      if (next.mode() == 0 && next.fighting() && next.phaseTwo()) {
         if (previous != null && previous.mode() == 1 && next.mode() == 0 && next.fighting() && next.phaseTwo()) {
            this.tails.put(next.id(), new PaimonCeremonyClient.Scene(previous.id(), previous.center(), previous.arena(), 1, Math.max(600.0D, previous.age() + 1.0D), previous.yaw(), true, false, next.clock()));
         }

      } else {
         this.tails.remove(next.id());
      }
   }

   public void tick() {
      this.tails.replaceAll((id, s) -> new PaimonCeremonyClient.Scene(id, s.center(), s.arena(), 1, s.age() + 1.0D, s.yaw(), true, false, s.clock() + 1.0D));
      this.tails.values().removeIf((s) -> s.age() >= 710.0D);
   }

   public void cancel(UUID id) {
      this.tails.remove(id);
   }

   public boolean active() {
      return !this.tails.isEmpty();
   }

   public List<PaimonCeremonyClient.Scene> snapshot() {
      return List.copyOf(this.tails.values());
   }

   public void clear() {
      this.tails.clear();
   }
}
