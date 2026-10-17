// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import java.util.Locale;

public enum MoveId {
   ROYAL_CLEAVE_CHAIN(0, 64, 180, "royal_cleave_chain", "Royal Cleave", false),
   HEAVENBREAKER_RUSH(0, 92, 205, "crownwheel_pursuit", "Crownwheel Pursuit", false),
   SERAPHIC_COMET(0, 124, 280, "black_star_cascade", "Black Star Cascade", false),
   FUNERAL_CONSTELLATION(0, 108, 300, "rancor_storm", "Rancor Storm", false),
   BLACK_SUN_COLLAPSE(1, 314, 720, "black_sun_collapse", "Black Sun Collapse", false),
   CRIMSON_HORIZON(0, 276, 300, "crimson_cross", "Crimson Cross", false),
   IMPERIAL_HALO_BARRAGE(1, 136, 360, "storm_of_the_throne", "Storm of the Throne", false),
   HEAVENFALL_ARSENAL(0, 100, 300, "blazing_edict", "Blazing Edict", false),
   THRONEBREAKER(1, 296, 300, "crimson_horizon_maximum", "Crimson Horizon Maximum!", false),
   PHANTOM_PROCESSION(1, 130, 410, "phantom_procession", "Phantom Procession", false),
   KNEEL(1, 238, 1450, "kneel", "Kneel — Crownless Edict", true),
   FINAL_SENTENCE(1, 260, 1800, "fractured_heaven", "Fractured Heaven — Cathedral Rupture", true),
   // GROID: new workings of ours, on his framework and visuals
   SEVERING_STEPS(0, 50, 150, "severing_steps", "Severing Steps", false),
   THRONE_GRASP(1, 44, 240, "throne_grasp", "Throne's Grasp", false),
   STARFALL_CHAIN(1, 82, 260, "starfall_chain", "Starfall Chain", false),
   CROWN_BREAKER(0, 28, 90, "crown_breaker", "Crown Breaker", false),
   // GROID: the True Paimon's own (the Mansion's), never an Echo's
   BLACK_SUN_ECLIPSE(1, 166, 2000, "black_sun_eclipse", "Black Sun Eclipse", true),
   CATHEDRAL_OF_BLADES(1, 140, 2000, "cathedral_of_blades", "Cathedral of Blades", true),
   ROYAL_EXECUTION(1, 76, 420, "royal_execution", "Royal Execution", false),
   THOUSAND_EDICTS(1, 92, 320, "thousand_edicts", "Thousand Edicts", false);

   /** GROID: the workings only the True Paimon has. */
   public boolean trueOnly() {
      return this == BLACK_SUN_ECLIPSE || this == CATHEDRAL_OF_BLADES || this == ROYAL_EXECUTION || this == THOUSAND_EDICTS;
   }

   public final int phase;
   public final int duration;
   public final int cooldown;
   public final String slug;
   public final String title;
   public final boolean ultimate;

   private MoveId(int phase, int duration, int cooldown, String slug, String title, boolean ultimate) {
      this.phase = phase;
      this.duration = duration;
      this.cooldown = cooldown;
      this.slug = slug;
      this.title = title;
      this.ultimate = ultimate;
   }

   public static MoveId decode(int ordinal) {
      MoveId[] values = values();
      return ordinal >= 0 && ordinal < values.length ? values[ordinal] : ROYAL_CLEAVE_CHAIN;
   }

   public static MoveId parse(String text) {
      String key = text == null ? "" : text.toLowerCase(Locale.ROOT).trim();
      if (key.equals("heavenbreaker_rush")) {
         return HEAVENBREAKER_RUSH;
      } else if (key.equals("seraphic_comet")) {
         return SERAPHIC_COMET;
      } else if (key.equals("funeral_constellation")) {
         return FUNERAL_CONSTELLATION;
      } else if (key.equals("black_sun_collapse")) {
         return BLACK_SUN_COLLAPSE;
      } else if (key.equals("crimson_horizon")) {
         return CRIMSON_HORIZON;
      } else if (key.equals("imperial_halo_barrage")) {
         return IMPERIAL_HALO_BARRAGE;
      } else if (key.equals("heavenfall_arsenal")) {
         return HEAVENFALL_ARSENAL;
      } else if (!key.equals("crimson_horizon_maximum") && !key.equals("crimsonhorizon_maximum") && !key.equals("crimsonhorizonmaximum") && !key.equals("crimson_horizon_maximun") && !key.equals("crimsonhorizonmaximun")) {
         if (key.equals("final_sentence")) {
            return FINAL_SENTENCE;
         } else {
            for(MoveId id : values()) {
               if (id.slug.equals(key) || id.name().equalsIgnoreCase(key) || id.title.equalsIgnoreCase(text)) {
                  return id;
               }
            }

            throw new IllegalArgumentException(text);
         }
      } else {
         return THRONEBREAKER;
      }
   }

   // $FF: synthetic method
   private static MoveId[] $values() {
      return new MoveId[]{ROYAL_CLEAVE_CHAIN, HEAVENBREAKER_RUSH, SERAPHIC_COMET, FUNERAL_CONSTELLATION, BLACK_SUN_COLLAPSE, CRIMSON_HORIZON, IMPERIAL_HALO_BARRAGE, HEAVENFALL_ARSENAL, THRONEBREAKER, PHANTOM_PROCESSION, KNEEL, FINAL_SENTENCE};
   }
}
