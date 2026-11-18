package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class WildfireBlazeSpeciesConfig extends BlazeSpeciesConfig {
   public final WildfireBlazeSpeciesConfig.Wildfire WILDFIRE;

   public WildfireBlazeSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, int fireballBurstCount, int fireballBurstDelay, int minBabies, int maxBabies, int minSummons, int maxSummons) {
      super(manager, species, fireballBurstCount, fireballBurstDelay);
      this.WILDFIRE = new WildfireBlazeSpeciesConfig.Wildfire(species, minBabies, maxBabies, minSummons, maxSummons);
   }

   public static class Wildfire {
      public final IntField.RandomRange babies;
      public final IntField.RandomRange summons;

      Wildfire(MobFamily.Species<?> species, int minBabies, int maxBabies, int minSummons, int maxSummons) {
         this.babies = new IntField.RandomRange(minBabies, maxBabies);
         this.summons = new IntField.RandomRange(minSummons, maxSummons);
      }
   }
}
