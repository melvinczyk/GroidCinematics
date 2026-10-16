// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;

public final class PaimonHazards {
   private final PaimonEntity boss;

   public PaimonHazards(PaimonEntity boss) {
      this.boss = boss;
   }

   public void tick() {
      if (this.boss.state().fighting()) {
         ;
      }
   }

   public void clear() {
   }

   public void primeStarRain(int durationTicks) {
   }

   public void spawnGhostSlash(Vec3 apparitionAt, Vec3 slashTo, int delay, float damage, int seed) {
   }

   public void spawnCultApparition(Vec3 at, Vec3 toward, int duration, int interval, float damage, int seed) {
   }
}
