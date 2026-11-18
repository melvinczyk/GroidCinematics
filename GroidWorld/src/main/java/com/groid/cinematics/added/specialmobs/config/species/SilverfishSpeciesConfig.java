package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class SilverfishSpeciesConfig extends SpeciesConfig {
   public final SilverfishSpeciesConfig.Silverfish SILVERFISH;

   public SilverfishSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double spitChance) {
      super(manager, species);
      this.SILVERFISH = new SilverfishSpeciesConfig.Silverfish(species, spitChance);
   }

   public static class Silverfish {
      public final DoubleField aggressiveChance;
      public final DoubleField spitterChance;

      Silverfish(MobFamily.Species<?> species, double spitChance) {
         this.aggressiveChance = new DoubleField(-1.0D);
         this.spitterChance = new DoubleField(species.bestiaryInfo.rangedAttackMaxRange > 0.0D ? spitChance : 0.0D);
      }
   }
}
