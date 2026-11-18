package com.groid.cinematics.added.specialmobs.core.register;

import com.groid.cinematics.added.specialmobs.SpecialMobs;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the sound event is ours (groidcinematics:sm_imploding_creeper_implode); its .ogg files stay under assets/specialmobs/sounds. */
public class SMSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
   public static final RegistryObject<SoundEvent> IMPLODING_CREEPER_IMPLODE = register("imploding_creeper_implode");

   private static RegistryObject<SoundEvent> register(String name) {
      return REGISTRY.register("sm_" + name, () -> SoundEvent.createVariableRangeEvent(SpecialMobs.id(name)));
   }
}
