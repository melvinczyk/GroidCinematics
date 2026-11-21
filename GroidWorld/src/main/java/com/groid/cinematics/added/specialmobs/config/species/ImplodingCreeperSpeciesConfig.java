package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class ImplodingCreeperSpeciesConfig extends CreeperSpeciesConfig {
   public final ImplodingCreeperSpeciesConfig.Imploding IMPLODING;

   public ImplodingCreeperSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, boolean cannotExplodeWhileWet, boolean explodeWhileBurning, boolean explodeWhenShot, double pullStrength, double pullRadius) {
      super(manager, species, cannotExplodeWhileWet, explodeWhileBurning, explodeWhenShot);
      this.IMPLODING = new ImplodingCreeperSpeciesConfig.Imploding(species, pullStrength, pullRadius);
   }

   public static class Imploding {
      public final DoubleField basePullStrength;
      public final DoubleField basePullRadius;

      Imploding(MobFamily.Species<?> species, double pullStrength, double pullRadius) {
         this.basePullStrength = new DoubleField(pullStrength);
         this.basePullRadius = new DoubleField(pullRadius);
      }
   }
}
