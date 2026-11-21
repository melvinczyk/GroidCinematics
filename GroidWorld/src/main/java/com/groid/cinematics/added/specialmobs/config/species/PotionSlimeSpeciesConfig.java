package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.core.register.SMEffects;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.RegistryEntryList;
import com.groid.cinematics.added.specialmobs.lib.Cfg.Value;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/** GROID: defaults fixed. Crust's Weight effect is cut (Crust is not a dependency); its Vulnerability is ours (SMEffects). */
public class PotionSlimeSpeciesConfig extends SpeciesConfig {
   public final PotionSlimeSpeciesConfig.Potion POTION;

   public PotionSlimeSpeciesConfig(ConfigManager manager, MobFamily.Species<?> species) {
      super(manager, species);
      this.POTION = new PotionSlimeSpeciesConfig.Potion();
   }

   public static class Potion {
      public final Value<RegistryEntryList<MobEffect>> allowedPotions = new Value<>(new RegistryEntryList<>(MobEffects.MOVEMENT_SPEED, MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.DIG_SPEED, MobEffects.DIG_SLOWDOWN, MobEffects.DAMAGE_BOOST, MobEffects.WEAKNESS, MobEffects.HEAL, MobEffects.HARM, MobEffects.HUNGER,
            MobEffects.REGENERATION, MobEffects.POISON, MobEffects.WITHER, MobEffects.JUMP, MobEffects.LEVITATION, MobEffects.SLOW_FALLING,
            MobEffects.DAMAGE_RESISTANCE, SMEffects.VULNERABILITY, MobEffects.FIRE_RESISTANCE, MobEffects.WATER_BREATHING, MobEffects.BLINDNESS,
            MobEffects.NIGHT_VISION, MobEffects.CONFUSION, MobEffects.HEALTH_BOOST, MobEffects.ABSORPTION, MobEffects.GLOWING));
   }
}
