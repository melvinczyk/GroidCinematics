package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class UndeadWitchSpeciesConfig extends SpeciesConfig {
   public final UndeadWitchSpeciesConfig.Undead UNDEAD;

   public UndeadWitchSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, int minSummons, int maxSummons) {
      super(manager, species);
      this.UNDEAD = new UndeadWitchSpeciesConfig.Undead(species, minSummons, maxSummons);
   }

   public static class Undead {
      public final IntField.RandomRange summons;

      Undead(MobFamily.Species<?> species, int minSummons, int maxSummons) {
         this.summons = new IntField.RandomRange(minSummons, maxSummons);
      }
   }
}
