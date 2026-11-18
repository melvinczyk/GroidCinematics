package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class MadScientistZombieSpeciesConfig extends ZombieSpeciesConfig {
   public final MadScientistZombieSpeciesConfig.MadScientist MAD_SCIENTIST;

   public MadScientistZombieSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double bowChance, double shieldChance, int minCharges, int maxCharges) {
      super(manager, species, bowChance, shieldChance);
      this.MAD_SCIENTIST = new MadScientistZombieSpeciesConfig.MadScientist(species, minCharges, maxCharges);
   }

   public static class MadScientist {
      public final IntField.RandomRange chargeCount;

      MadScientist(MobFamily.Species<?> species, int minCharges, int maxCharges) {
         this.chargeCount = new IntField.RandomRange(minCharges, maxCharges);
      }
   }
}
