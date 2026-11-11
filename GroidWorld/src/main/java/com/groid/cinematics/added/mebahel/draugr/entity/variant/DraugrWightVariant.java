package com.groid.cinematics.added.mebahel.draugr.entity.variant;

import java.util.Arrays;
import java.util.Comparator;

public enum DraugrWightVariant {
   TEMPERATE(0),
   COLD(1),
   HOT(2),
   TEMPERATE_AXE(3),
   COLD_AXE(4),
   HOT_AXE(5);

   private static final DraugrWightVariant[] BY_ID = (DraugrWightVariant[])Arrays.stream(values()).sorted(Comparator.comparingInt(DraugrWightVariant::getId)).toArray((x$0) -> new DraugrWightVariant[x$0]);
   private final int id;

   private DraugrWightVariant(int id) {
      this.id = id;
   }

   public int getId() {
      return this.id;
   }

   public static DraugrWightVariant byId(int id) {
      return BY_ID[id % BY_ID.length];
   }
}
