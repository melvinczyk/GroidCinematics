package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class SlimeFamilyConfig extends FamilyConfig {
   public final SlimeFamilyConfig.Slimes SLIMES = new SlimeFamilyConfig.Slimes();

   public SlimeFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Slimes {
      public final BooleanField tinySlimesDealDamage = new BooleanField(true);
   }
}
