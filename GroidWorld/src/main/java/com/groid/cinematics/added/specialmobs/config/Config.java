package com.groid.cinematics.added.specialmobs.config;

import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;

/** GROID: Special Mobs' main config, its defaults fixed (no config files: Crust is not a dependency). */
public final class Config {
   public static final ConfigManager MANAGER = ConfigManager.NONE;
   public static final Config MAIN = new Config();
   public final General GENERAL = new General();

   private Config() {}

   public static final class General {
      /** Plague and desert spiders' nausea: on, as the mod ships. */
      public final BooleanField enableNausea = new BooleanField(true);
      /** Random render scale, +/- 7%. */
      public final DoubleField masterRandomScaling = new DoubleField(0.07D);
   }
}
