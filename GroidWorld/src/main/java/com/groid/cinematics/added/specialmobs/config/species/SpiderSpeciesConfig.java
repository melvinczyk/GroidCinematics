package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class SpiderSpeciesConfig extends SpeciesConfig {
   public final SpiderSpeciesConfig.Spiders SPIDERS;

   public SpiderSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double spitChance) {
      super(manager, species);
      this.SPIDERS = new SpiderSpeciesConfig.Spiders(species, spitChance);
   }

   public static class Spiders {
      public final DoubleField spitterChance;

      Spiders(MobFamily.Species<?> species, double spitChance) {
         this.spitterChance = new DoubleField(species.bestiaryInfo.rangedAttackMaxRange > 0.0D ? spitChance : 0.0D);
      }
   }
}
