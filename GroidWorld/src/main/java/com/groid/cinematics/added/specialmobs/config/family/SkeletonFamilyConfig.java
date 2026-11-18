package com.groid.cinematics.added.specialmobs.config.family;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;

/** GROID: defaults fixed. */
public class SkeletonFamilyConfig extends FamilyConfig {
   public final SkeletonFamilyConfig.Skeletons SKELETONS = new SkeletonFamilyConfig.Skeletons();

   public SkeletonFamilyConfig(ConfigManager manager, MobFamily<?, ?> family) {
      super(manager, family);
   }

   public static class Skeletons {
      public final DoubleField babyChance = new DoubleField(0.05D);
   }
}
