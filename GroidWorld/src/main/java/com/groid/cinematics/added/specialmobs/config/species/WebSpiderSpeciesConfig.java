package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;

/** GROID: defaults fixed (the values the species passes in). */
@SuppressWarnings("unused")
public class WebSpiderSpeciesConfig extends SpiderSpeciesConfig {
   public final WebSpiderSpeciesConfig.Web WEB;

   public WebSpiderSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species, double spitChance, int minWebs, int maxWebs) {
      super(manager, species, spitChance);
      this.WEB = new WebSpiderSpeciesConfig.Web(species, minWebs, maxWebs);
   }

   public static class Web {
      public final IntField.RandomRange webCount;

      Web(MobFamily.Species<?> species, int minWebs, int maxWebs) {
         this.webCount = new IntField.RandomRange(minWebs, maxWebs);
      }
   }
}
