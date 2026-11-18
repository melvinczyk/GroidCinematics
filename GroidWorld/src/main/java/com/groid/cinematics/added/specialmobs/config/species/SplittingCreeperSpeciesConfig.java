package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class SplittingCreeperSpeciesConfig extends CreeperSpeciesConfig {
   public final SplittingCreeperSpeciesConfig.Splitting SPLITTING;

   public SplittingCreeperSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, boolean cannotExplodeWhileWet, boolean explodeWhileBurning, boolean explodeWhenShot, int minExtraBabies, int maxExtraBabies) {
      super(manager, species, cannotExplodeWhileWet, explodeWhileBurning, explodeWhenShot);
      this.SPLITTING = new SplittingCreeperSpeciesConfig.Splitting(species, minExtraBabies, maxExtraBabies);
   }

   public static class Splitting {
      public final IntField.RandomRange extraBabies;

      Splitting(MobFamily.Species<?> species, int minExtraBabies, int maxExtraBabies) {
         this.extraBabies = new IntField.RandomRange(minExtraBabies, maxExtraBabies);
      }
   }
}
