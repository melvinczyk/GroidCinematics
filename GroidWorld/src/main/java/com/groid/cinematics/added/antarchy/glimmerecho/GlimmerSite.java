package com.groid.cinematics.added.antarchy.glimmerecho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** GROID: where a glimmer echo may be summoned; only the match record is left (no glimmer summoning here). */
public interface GlimmerSite {
   record Match(BoundingBox area, String kind, BlockPos anchor, BlockPos spawnCenter) {
      public boolean is(String siteKind) {
         return this.kind.equals(siteKind);
      }
   }
}
