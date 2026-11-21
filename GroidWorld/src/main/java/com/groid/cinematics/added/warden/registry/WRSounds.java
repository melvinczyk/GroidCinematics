package com.groid.cinematics.added.warden.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WRSounds {
   public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
   public static final RegistryObject<SoundEvent> BOSS_AMBIENT = register("entity.abyssal_warden.ambient");
   public static final RegistryObject<SoundEvent> BOSS_HURT = register("entity.abyssal_warden.hurt");
   public static final RegistryObject<SoundEvent> BOSS_DEATH = register("entity.abyssal_warden.death");
   public static final RegistryObject<SoundEvent> BOSS_ROAR = register("entity.abyssal_warden.roar");
   public static final RegistryObject<SoundEvent> BOSS_STEP = register("entity.abyssal_warden.step");
   public static final RegistryObject<SoundEvent> BOSS_ATTACK = register("entity.abyssal_warden.attack");
   public static final RegistryObject<SoundEvent> BOSS_SLAM = register("entity.abyssal_warden.slam");
   public static final RegistryObject<SoundEvent> BOSS_SONIC_CHARGE = register("entity.abyssal_warden.sonic_charge");
   public static final RegistryObject<SoundEvent> BOSS_SONIC_BOOM = register("entity.abyssal_warden.sonic_boom");
   public static final RegistryObject<SoundEvent> BOSS_SPIKES = register("entity.abyssal_warden.spikes");
   public static final RegistryObject<SoundEvent> BOSS_BURROW = register("entity.abyssal_warden.burrow");
   public static final RegistryObject<SoundEvent> BOSS_EMERGE = register("entity.abyssal_warden.emerge");
   public static final RegistryObject<SoundEvent> BOSS_BEAM_CHARGE = register("entity.abyssal_warden.beam_charge");
   public static final RegistryObject<SoundEvent> BOSS_BEAM_FIRE = register("entity.abyssal_warden.beam_fire");
   public static final RegistryObject<SoundEvent> BOSS_PHASE_CHANGE = register("entity.abyssal_warden.phase_change");
   public static final RegistryObject<SoundEvent> BOSS_ECHO = register("entity.abyssal_warden.echo");
   public static final RegistryObject<SoundEvent> BOSS_LEAP = register("entity.abyssal_warden.leap");
   public static final RegistryObject<SoundEvent> BOSS_LAND = register("entity.abyssal_warden.land");
   public static final RegistryObject<SoundEvent> BOSS_SUMMON = register("entity.abyssal_warden.summon");
   public static final RegistryObject<SoundEvent> BOSS_ERUPT = register("entity.abyssal_warden.erupt");
   public static final RegistryObject<SoundEvent> BOSS_HEARTBEAT = register("entity.abyssal_warden.heartbeat");
   public static final RegistryObject<SoundEvent> SPAWN_AMBIENT = register("entity.sculk_spawn.ambient");
   public static final RegistryObject<SoundEvent> SPAWN_HURT = register("entity.sculk_spawn.hurt");
   public static final RegistryObject<SoundEvent> SPAWN_DEATH = register("entity.sculk_spawn.death");

   private static RegistryObject<SoundEvent> register(String name) {
      return SOUND_EVENTS.register("wr." + name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "wr." + name)));
   }

   private WRSounds() {
   }
}
