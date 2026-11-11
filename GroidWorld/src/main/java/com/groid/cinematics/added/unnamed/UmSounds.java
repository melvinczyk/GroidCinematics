package com.groid.cinematics.added.unnamed;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: the Unnamed Monster sound events the monsters play, as {@code groidcinematics:um_<original event>} (the procedures look them up by name). tools/port_unnamed.py --assets copies their files and prints this list. */
public final class UmSounds {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    static final String[] EVENTS = {"effect.ground_hit.1", "entity.anjanath.bite", "entity.anjanath.charge", "entity.anjanath.die", "entity.anjanath.fire", "entity.anjanath.hurt", "entity.anjanath.living", "entity.anjanath.miniroar", "entity.anjanath.roar", "entity.barroth.die", "entity.barroth.hit", "entity.barroth.living", "entity.barroth.persecution", "entity.barroth.small_roar", "entity.great_girros.aggressive_roar", "entity.great_girros.die", "entity.great_girros.hurt", "entity.great_girros.idle", "entity.great_girros.prepare_spit", "entity.great_girros.spit", "entity.great_girros.summon", "entity.great_jagras.attack", "entity.great_jagras.bloat", "entity.great_jagras.die", "entity.great_jagras.hurt", "entity.great_jagras.idle", "entity.great_jagras.special", "entity.jyuratodus.die", "entity.jyuratodus.hurt", "entity.jyuratodus.idle", "entity.jyuratodus.mud", "entity.jyuratodus.scream", "entity.jyuratodus.small", "entity.jyuratodus.special", "entity.rathalos.airborne", "entity.rathalos.die", "entity.rathalos.fireball", "entity.rathalos.hiss", "entity.rathalos.hurt", "entity.rathalos.idle", "entity.rathalos.roar", "entity.zinogre.attack", "entity.zinogre.die", "entity.zinogre.fulgurhowl", "entity.zinogre.heavy", "entity.zinogre.hurt", "entity.zinogre.idle"};

    static {
        for (String e : EVENTS) REGISTRY.register("um_" + e, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "um_" + e)));
    }

    private UmSounds() {}
}
