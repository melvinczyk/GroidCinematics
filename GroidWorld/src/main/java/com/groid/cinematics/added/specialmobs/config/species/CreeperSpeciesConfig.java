package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class CreeperSpeciesConfig extends SpeciesConfig {
   public final CreeperSpeciesConfig.Creepers CREEPERS;

   public CreeperSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, boolean cannotExplodeWhileWet, boolean explodeWhileBurning, boolean explodeWhenShot) {
      super(manager, species);
      this.CREEPERS = new CreeperSpeciesConfig.Creepers(species, cannotExplodeWhileWet, explodeWhileBurning, explodeWhenShot);
   }

   public static class Creepers {
      public final DoubleField stormChargeChance;
      public final BooleanField canExplodeWhileWet;
      public final BooleanField explodesWhileBurning;
      public final BooleanField explodesWhenShot;

      Creepers(MobFamily.Species<?> species, boolean cannotExplodeWhileWet, boolean explodeWhileBurning, boolean explodeWhenShot) {
         this.stormChargeChance = new DoubleField(-1.0D);
         this.canExplodeWhileWet = new BooleanField(!cannotExplodeWhileWet);
         this.explodesWhileBurning = new BooleanField(explodeWhileBurning);
         this.explodesWhenShot = new BooleanField(explodeWhenShot);
      }
   }
}
