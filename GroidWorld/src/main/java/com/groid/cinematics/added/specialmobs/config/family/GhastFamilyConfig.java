package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class GhastFamilyConfig extends FamilyConfig {
   public final GhastFamilyConfig.Ghasts GHASTS = new GhastFamilyConfig.Ghasts();

   public GhastFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Ghasts {
      public final BooleanField allowVerticalTargeting = new BooleanField(true);
   }
}
