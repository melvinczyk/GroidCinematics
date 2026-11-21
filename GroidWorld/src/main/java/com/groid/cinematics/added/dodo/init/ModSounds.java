package com.groid.cinematics.added.dodo.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: groidcinematics:dodo/&lt;original id&gt; (sounds.json points at the dodosmobs files). */
public class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
   public static final RegistryObject<SoundEvent> SKELETON_HORSE_DEATH = reg("skeleton_horse_death");
   public static final RegistryObject<SoundEvent> SKELETON_HURT1 = reg("skeleton_hurt1");
   public static final RegistryObject<SoundEvent> DEAD_HORN_ROAR = reg("dead_horn_roar");
   public static final RegistryObject<SoundEvent> FLAP1 = reg("ender_dragon_flap3");
   public static final RegistryObject<SoundEvent> FLAP2 = reg("ender_dragon_flap4");
   public static final RegistryObject<SoundEvent> FLAP3 = reg("ender_dragon_flap2");
   public static final RegistryObject<SoundEvent> ELYTRA = reg("elytra_loop");

   private static RegistryObject<SoundEvent> reg(String id) {
      return SOUNDS.register("dodo/" + id, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "dodo/" + id)));
   }
}
