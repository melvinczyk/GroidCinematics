package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class WitchFamilyConfig extends FamilyConfig {
   public final WitchFamilyConfig.Witches WITCHES = new WitchFamilyConfig.Witches();

   public WitchFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Witches {
      public final BooleanField useSplashSwiftness = new BooleanField(true);
   }
}
