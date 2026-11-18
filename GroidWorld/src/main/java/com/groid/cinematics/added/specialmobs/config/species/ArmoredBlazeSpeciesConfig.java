package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class ArmoredBlazeSpeciesConfig extends BlazeSpeciesConfig {
   public final ArmoredBlazeSpeciesConfig.Armored ARMORED;

   public ArmoredBlazeSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, int fireballBurstCount, int fireballBurstDelay, int minArmor, int maxArmor) {
      super(manager, species, fireballBurstCount, fireballBurstDelay);
      this.ARMORED = new ArmoredBlazeSpeciesConfig.Armored(species, minArmor, maxArmor);
   }

   public static class Armored {
      public final IntField.RandomRange armor;

      Armored(MobFamily.Species<?> species, int minArmor, int maxArmor) {
         this.armor = new IntField.RandomRange(minArmor, maxArmor);
      }
   }
}
