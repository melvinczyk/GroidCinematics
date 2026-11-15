package com.groid.cinematics.added.m3h;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * GROID: the M3H sound events the monsters play, as {@code groidcinematics:m3h_<original event>} (the procedures look them up by name). The boss themes are left
 * out (the owner's call, 2026-11-08). tools/port_m3h.py --assets copies their files and prints this list.
 */
public final class M3hSounds {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    static final String[] EVENTS = {"amphibianambient", "arzuroar", "bariroar", "basaroar", "blangoroar", "boulderroll", "chargebiped", "chargequad", "dssroar", "fwoosh", "heavymonsterambient", "heavyshot", "khezuroar", "nargaambient", "nargaroar", "plesiroar", "rhenokaikaroar", "scratch", "smash", "tetsuroar", "thundershot", "uragroar", "wind", "zamroar"};

    static {
        for (String e : EVENTS) REGISTRY.register("m3h_" + e, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "m3h_" + e)));
    }

    private M3hSounds() {}
}
