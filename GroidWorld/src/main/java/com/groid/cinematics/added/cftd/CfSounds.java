package com.groid.cinematics.added.cftd;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: the Call From The Depth sound events the bosses play, as {@code groidcinematics:cf_<original event>} (the procedures look them up by name). tools/port_memory_mobs.py cftd --assets copies their files and prints this list. */
public final class CfSounds {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    static final String[] EVENTS = {"agony_flames", "agony_large_roar", "agony_soul_hurt", "agony_soul_stomp", "agony_soul_summon_roar", "cs_hurt", "cs_stomp1", "marble_ambient", "marble_death", "marble_hurt", "sbm2", "spawnfx_ambient", "spawnfx_angry2", "spawnfx_angry3", "spawnfx_charge", "spawnfx_click", "spawnfx_dig", "spawnfx_hurt", "spawnfx_jaw", "spawnfx_kick3", "spawnfx_kick4", "spawnfx_roar", "spawnfx_summon"};

    static {
        for (String e : EVENTS) REGISTRY.register("cf_" + e, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "cf_" + e)));
    }

    private CfSounds() {}
}
