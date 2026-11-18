package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class SilverfishFamilyConfig extends FamilyConfig {
   public final SilverfishFamilyConfig.Silverfish SILVERFISH = new SilverfishFamilyConfig.Silverfish();

   public SilverfishFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Silverfish {
      public final DoubleField familyAggressiveChance = new DoubleField(0.05D);
   }
}
