package com.groid.cinematics.added.devourer.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"groidcinematics");
    public static final RegistryObject<SoundEvent> SPAWN = ModSounds.register("spawn");
    public static final RegistryObject<SoundEvent> LASER_READY = ModSounds.register("laser_ready");
    public static final RegistryObject<SoundEvent> LASER_HIT = ModSounds.register("laser_hit");
    public static final RegistryObject<SoundEvent> BIG_LASER_HIT = ModSounds.register("big_laser_hit");
    public static final RegistryObject<SoundEvent> FIREBALL = ModSounds.register("fireball");
    public static final RegistryObject<SoundEvent> RIFT_OPEN = ModSounds.register("rift_open");
    public static final RegistryObject<SoundEvent> RIFT_CRACK = ModSounds.register("rift_crack");
    public static final RegistryObject<SoundEvent> RIFT_BREAK = ModSounds.register("rift_break");
    public static final RegistryObject<SoundEvent> RIFT_TELEPORT = ModSounds.register("rift_teleport");
    public static final RegistryObject<SoundEvent> SEGMENT_BREAK = ModSounds.register("segment_break");
    public static final RegistryObject<SoundEvent> DEATH_ANIMATION = ModSounds.register("death_animation");
    public static final RegistryObject<SoundEvent> DEATH_EXPLOSION = ModSounds.register("death_explosion");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register("devourer." + name, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("groidcinematics", "devourer." + name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}

