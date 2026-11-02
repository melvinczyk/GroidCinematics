package com.groid.cinematics.added.saintsdragons;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the swarm's own sounds from their ModSounds, as {@code saintsdragons.<name>} in our namespace (sounds/saintsdragons). */
public final class SwarmSounds {
    static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");

    public static final RegistryObject<SoundEvent> LATCHER_BITE = reg("latcher_bite");
    public static final RegistryObject<SoundEvent> DRACONIAN_SWARM_HURT = reg("draconian_swarm_hurt");
    public static final RegistryObject<SoundEvent> DRACONIAN_SWARM_DEATH = reg("draconian_swarm_death");
    public static final RegistryObject<SoundEvent> DRACONIAN_SWARM_IDLE_0 = reg("draconian_swarm_idle0");
    public static final RegistryObject<SoundEvent> DRACONIAN_SWARM_IDLE_1 = reg("draconian_swarm_idle1");
    public static final RegistryObject<SoundEvent> DRACONIAN_SWARM_IDLE_2 = reg("draconian_swarm_idle2");
    public static final RegistryObject<SoundEvent> WHETTLED_STRIKE = reg("whettled_strike");
    public static final RegistryObject<SoundEvent> WHETTLED_STRIKE_2 = reg("whettled_strike2");

    private SwarmSounds() {}

    private static RegistryObject<SoundEvent> reg(String name) {
        String id = "saintsdragons." + name;
        return SOUND_EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", id)));
    }
}
