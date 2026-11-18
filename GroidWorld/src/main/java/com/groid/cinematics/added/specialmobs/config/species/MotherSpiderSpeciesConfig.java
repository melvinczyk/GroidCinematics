package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class MotherSpiderSpeciesConfig extends SpiderSpeciesConfig {
   public final MotherSpiderSpeciesConfig.Mother MOTHER;

   public MotherSpiderSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double spitChance, int minBabies, int maxBabies, int minExtraBabies, int maxExtraBabies) {
      super(manager, species, spitChance);
      this.MOTHER = new MotherSpiderSpeciesConfig.Mother(species, minBabies, maxBabies, minExtraBabies, maxExtraBabies);
   }

   public static class Mother {
      public final IntField.RandomRange babies;
      public final IntField.RandomRange extraBabies;

      Mother(MobFamily.Species<?> species, int minBabies, int maxBabies, int minExtraBabies, int maxExtraBabies) {
         this.babies = new IntField.RandomRange(minBabies, maxBabies);
         this.extraBabies = new IntField.RandomRange(minExtraBabies, maxExtraBabies);
      }
   }
}
