package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class CreeperFamilyConfig extends FamilyConfig {
   public final CreeperFamilyConfig.Creepers CREEPERS = new CreeperFamilyConfig.Creepers();

   public CreeperFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Creepers {
      public final DoubleField familyStormChargeChance = new DoubleField(0.01D);
      public final DoubleField superchargeChance = new DoubleField(0.1D);
   }
}
