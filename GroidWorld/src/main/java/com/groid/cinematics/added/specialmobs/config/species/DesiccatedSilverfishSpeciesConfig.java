package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class DesiccatedSilverfishSpeciesConfig extends SilverfishSpeciesConfig {
   public final DesiccatedSilverfishSpeciesConfig.Desiccated DESICCATED;

   public DesiccatedSilverfishSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double spitChance, int minAbsorb, int maxAbsorb) {
      super(manager, species, spitChance);
      this.DESICCATED = new DesiccatedSilverfishSpeciesConfig.Desiccated(species, minAbsorb, maxAbsorb);
   }

   public static class Desiccated {
      public final IntField.RandomRange absorbCount;

      Desiccated(MobFamily.Species<?> species, int minAbsorb, int maxAbsorb) {
         this.absorbCount = new IntField.RandomRange(minAbsorb, maxAbsorb);
      }
   }
}
