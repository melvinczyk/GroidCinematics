package com.groid.cinematics.added.creaking;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: The Creaking Forest's sound events the fight plays, as {@code groidcinematics:ck_<original event>} (the procedures look them up by name). tools/port_memory_mobs.py creaking --assets copies their files and prints this list. */
public final class CkSounds {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    static final String[] EVENTS = {"amber_fly_death1", "amber_fly_death2", "amber_fly_hurt1", "amber_fly_hurt2", "amber_fly_hurt3", "amber_fly_hurt4", "amber_fly_item1", "amber_fly_item2", "amber_fly_item3", "amber_fly_item4", "creaking_attack", "creaking_attack_start", "creaking_boss_big_hit", "creaking_boss_death", "creaking_boss_going_for_target", "creaking_boss_hit1", "creaking_boss_hit2", "creaking_boss_hit3", "creaking_boss_hit4", "creaking_boss_hit5", "creaking_boss_idle1", "creaking_boss_idle2", "creaking_boss_idle3", "creaking_boss_jumpscare", "creaking_boss_jumpscare_kill", "creaking_boss_nerves", "creaking_boss_shokwave", "creaking_boss_spawn", "creaking_boss_teleport1", "creaking_boss_teleport2", "creaking_boss_walk", "creaking_heart_beat", "creaking_walk", "heart_locate", "light_locator_locate1", "light_locator_locate2"};

    static {
        for (String e : EVENTS) REGISTRY.register("ck_" + e, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "ck_" + e)));
    }

    private CkSounds() {}
}
