package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class SnowCreeperSpeciesConfig extends CreeperSpeciesConfig {
   public final SnowCreeperSpeciesConfig.Snow SNOW;

   public SnowCreeperSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, boolean cannotExplodeWhileWet, boolean explodeWhileBurning, boolean explodeWhenShot, double globeChance) {
      super(manager, species, cannotExplodeWhileWet, explodeWhileBurning, explodeWhenShot);
      this.SNOW = new SnowCreeperSpeciesConfig.Snow(species, globeChance);
   }

   public static class Snow {
      public final DoubleField snowGlobeChance;

      Snow(MobFamily.Species<?> species, double globeChance) {
         this.snowGlobeChance = new DoubleField(globeChance);
      }
   }
}
