package com.groid.cinematics.compat.vzling.wraith.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: their sounds as {@code anka.<name>} in our namespace (sounds/anka). No music: the boss discs are not ported. */
public final class ModSoundEvent {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    public static final RegistryObject<SoundEvent> SHOOT = register("shoot");
    public static final RegistryObject<SoundEvent> METAL_HIT = register("metal_hit");

    private ModSoundEvent() {}

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register("anka." + name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "anka." + name)));
    }
}
