package com.groid.cinematics.added.ember;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: the Ember and Icicle sound events the two bosses play, as {@code groidcinematics:ei_<original event>} (looked up by name). tools/port_memory_mobs.py ember --assets copies their files and prints this list. Their boss music is not ported. */
public final class EiSounds {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    static final String[] EVENTS = {"executionerhurt", "fgcasting", "fgdiveonhitfloor", "fgfiretornado", "fggrowl", "fghurt", "fgmagmaball", "fgmagmabeam", "fgmeteorexplom", "fgmeteorflying", "fgshieldblock", "fgwhoosmovement", "fgwingsflapingsfx", "isaction1", "isaction2", "isaction3", "isbeam", "isblizzardulti", "iscast", "iscastulti", "isdeath", "isfallstomp", "isfootstepssfx", "isidle", "isimpact1", "isimpact2", "isimpact3", "isimpact4", "ismissileexplosion", "ismissileshot", "isshieldhit", "isstomp", "iswoosh"};

    static {
        for (String e : EVENTS) REGISTRY.register("ei_" + e, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "ei_" + e)));
    }

    private EiSounds() {}
}
