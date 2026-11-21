// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

public enum RenderStage {
   BEFORE_SKY,
   AFTER_SKY,
   BEFORE_TERRAIN,
   AFTER_OPAQUE_TERRAIN,
   AFTER_TRANSLUCENT,
   BEFORE_ENTITIES,
   AFTER_ENTITIES,
   BEFORE_PARTICLES,
   AFTER_PARTICLES,
   BEFORE_WEATHER,
   AFTER_WEATHER,
   PRE_COMPOSITE,
   FINAL;

   // $FF: synthetic method
   private static RenderStage[] $values() {
      return new RenderStage[]{BEFORE_SKY, AFTER_SKY, BEFORE_TERRAIN, AFTER_OPAQUE_TERRAIN, AFTER_TRANSLUCENT, BEFORE_ENTITIES, AFTER_ENTITIES, BEFORE_PARTICLES, AFTER_PARTICLES, BEFORE_WEATHER, AFTER_WEATHER, PRE_COMPOSITE, FINAL};
   }
}
