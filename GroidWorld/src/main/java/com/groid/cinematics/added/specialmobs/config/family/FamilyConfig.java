package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;

/** GROID: a family's config, defaults fixed. The variant chances and weights are gone with the replacer (nothing spawns these naturally). */
public class FamilyConfig {
   public final FamilyConfig.General GENERAL = new FamilyConfig.General();

   public static FamilyConfig newLessSpecial(ConfigManager manager, MobFamily<?, ?> family) {
      return new FamilyConfig(manager, family);
   }

   public static FamilyConfig newMoreSpecial(ConfigManager manager, MobFamily<?, ?> family) {
      return new FamilyConfig(manager, family);
   }

   public FamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
   }

   public static class General {
      public final DoubleField familyRandomScaling = new DoubleField(-1.0D);
   }
}
