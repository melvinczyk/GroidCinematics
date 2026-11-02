package com.groid.cinematics.added.soulslike.nightlord.sound;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"groidcinematics");
    private static final String[] IDS = new String[]{"slb.boss_slain", "slb.killing_blow", "slb.lothran.player_light_wave", "slb.lothran.player_light_wave2", "slb.lothran.followup_light_wave", "slb.aw.abyss", "slb.aw.armor", "slb.aw.breathing", "slb.aw.death", "slb.aw.fighting", "slb.aw.fire", "slb.aw.gael.1", "slb.aw.gael.2", "slb.aw.heavy", "slb.aw.hurt", "slb.aw.jump.1", "slb.aw.jump.2", "slb.aw.light", "slb.nl.music.1", "slb.nl.music.2", "slb.nl.music.3", "slb.aw.roll.1", "slb.aw.roll.2", "slb.aw.running", "slb.aw.thrust.1", "slb.aw.thrust.2", "slb.aw.voice", "slb.aw.walking", "slb.lothran.teleport.in", "slb.lothran.teleport.out", "slb.soc.abyss.1", "slb.soc.abyss.2", "slb.soc.armor", "slb.soc.breathing", "slb.soc.death.1", "slb.soc.death.2", "slb.soc.death.3", "slb.soc.death.4", "slb.soc.fire", "slb.soc.gael.1", "slb.soc.gael.2", "slb.soc.heavy.1", "slb.soc.heavy.2", "slb.soc.jump_back", "slb.soc.kamehameha.1", "slb.soc.kamehameha.2", "slb.soc.light.1", "slb.soc.light.2", "slb.soc.lightning_charge.1", "slb.soc.lightning_jump.1", "slb.soc.lightning_jump.2", "slb.soc.lightning_jump.3", "slb.soc.lightning_jump.4", "slb.soc.lightning_jump.5", "slb.soc.lightning_strike", "slb.soc.lightning_throw.1", "slb.soc.lightning_throw.2", "slb.soc.orb.1", "slb.soc.orb.2", "slb.soc.orb.3", "slb.soc.phase_change.1", "slb.soc.phase_change.2", "slb.soc.phase_change.3", "slb.soc.phase_change.4", "slb.soc.phase_change.5", "slb.soc.phase_change.6", "slb.soc.running", "slb.soc.switch_mode", "slb.soc.thrust.1", "slb.soc.thrust.2", "slb.soc.walking", "slb.te.music.1", "slb.te.music.2", "slb.te.music.3", "slb.te.music.4", "slb.te.skip", "slb.te.small_fire_burst", "slb.te.big_fire_burst", "slb.te.fire_pillar", "slb.te.fire_cracks"};
    private static final Map<String, RegistryObject<SoundEvent>> BY_ID = new HashMap<String, RegistryObject<SoundEvent>>();

    public static SoundEvent get(String id) {
        RegistryObject<SoundEvent> obj = BY_ID.get(id);
        return obj != null && obj.isPresent() ? (SoundEvent)obj.get() : null;
    }

    private ModSounds() {
    }

    static {
        for (String id : IDS) {
            BY_ID.put(id, (RegistryObject<SoundEvent>)SOUND_EVENTS.register(id.replace('.', '_'), () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("groidcinematics", id))));
        }
    }
}

