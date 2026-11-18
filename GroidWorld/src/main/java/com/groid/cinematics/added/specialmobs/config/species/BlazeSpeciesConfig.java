package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class BlazeSpeciesConfig extends SpeciesConfig {
   public final BlazeSpeciesConfig.Blazes BLAZES;

   public BlazeSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, int fireballBurstCount, int fireballBurstDelay) {
      super(manager, species);
      this.BLAZES = new BlazeSpeciesConfig.Blazes(species, fireballBurstCount, fireballBurstDelay);
   }

   public static class Blazes {
      public final IntField fireballBurstCount;
      public final IntField fireballBurstDelay;

      Blazes(MobFamily.Species<?> species, int fireballBurstCount, int fireballBurstDelay) {
         this.fireballBurstCount = new IntField(fireballBurstCount);
         this.fireballBurstDelay = new IntField(fireballBurstDelay);
      }
   }
}
