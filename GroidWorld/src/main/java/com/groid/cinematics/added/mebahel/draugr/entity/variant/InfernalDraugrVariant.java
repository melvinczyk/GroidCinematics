package com.groid.cinematics.added.mebahel.draugr.entity.variant;

import java.util.Arrays;
import java.util.Comparator;

public enum InfernalDraugrVariant {
   VARIANT_1(0),
   VARIANT_2(1);

   private static final InfernalDraugrVariant[] BY_ID = (InfernalDraugrVariant[])Arrays.stream(values()).sorted(Comparator.comparingInt(InfernalDraugrVariant::getId)).toArray((x$0) -> new InfernalDraugrVariant[x$0]);
   private final int id;

   private InfernalDraugrVariant(int id) {
      this.id = id;
   }

   public int getId() {
      return this.id;
   }

   public static InfernalDraugrVariant byId(int id) {
      return BY_ID[id % BY_ID.length];
   }
}
