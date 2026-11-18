package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class ZombieSpeciesConfig extends SpeciesConfig {
   public final ZombieSpeciesConfig.Zombies ZOMBIES;

   public ZombieSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double bowChance, double shieldChance) {
      super(manager, species);
      this.ZOMBIES = new ZombieSpeciesConfig.Zombies(species, bowChance, shieldChance);
   }

   public static class Zombies {
      public final DoubleField bowEquipChance;
      public final DoubleField shieldEquipChance;

      Zombies(MobFamily.Species<?> species, double bowChance, double shieldChance) {
         this.bowEquipChance = new DoubleField(species.bestiaryInfo.rangedAttackMaxRange > 0.0D ? bowChance : 0.0D);
         this.shieldEquipChance = new DoubleField(shieldChance);
      }
   }
}
