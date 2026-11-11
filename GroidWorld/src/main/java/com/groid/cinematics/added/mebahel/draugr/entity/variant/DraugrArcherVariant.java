package com.groid.cinematics.added.mebahel.draugr.entity.variant;

import java.util.Arrays;
import java.util.Comparator;

public enum DraugrArcherVariant {
   TEMPERATE(0),
   COLD(1),
   HOT(2);

   private static final DraugrArcherVariant[] BY_ID = (DraugrArcherVariant[])Arrays.stream(values()).sorted(Comparator.comparingInt(DraugrArcherVariant::getId)).toArray((x$0) -> new DraugrArcherVariant[x$0]);
   private final int id;

   private DraugrArcherVariant(int id) {
      this.id = id;
   }

   public int getId() {
      return this.id;
   }

   public static DraugrArcherVariant byId(int id) {
      return BY_ID[id % BY_ID.length];
   }
}
