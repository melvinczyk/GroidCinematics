/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class GuardSounds {
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "bestiary");
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> ICE = new HashMap<String, DeferredHolder<SoundEvent, SoundEvent>>();
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_AMBIENT = GuardSounds.s("warden_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_STEP = GuardSounds.s("warden_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_HURT = GuardSounds.s("warden_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_DEATH = GuardSounds.s("warden_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_SLAM = GuardSounds.s("warden_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_BLOCK = GuardSounds.s("warden_block");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_ROUSE = GuardSounds.s("warden_rouse");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_AMBIENT = GuardSounds.s("wolf_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_GROWL = GuardSounds.s("wolf_growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_HOWL = GuardSounds.s("wolf_howl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_BITE = GuardSounds.s("wolf_bite");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_HURT = GuardSounds.s("wolf_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_DEATH = GuardSounds.s("wolf_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_STEP = GuardSounds.s("wolf_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_GNAW = GuardSounds.s("wolf_gnaw");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_PLAY = GuardSounds.s("wolf_play");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_SIGH = GuardSounds.s("wolf_sigh");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_AMBIENT = GuardSounds.s("frostling_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_THROW = GuardSounds.s("frostling_throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_HURT = GuardSounds.s("frostling_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_DEATH = GuardSounds.s("frostling_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_STEP = GuardSounds.s("frostling_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_LANTERN = GuardSounds.s("frostling_lantern");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_AMBIENT_ICE = GuardSounds.ice("warden_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_HURT_ICE = GuardSounds.ice("warden_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_DEATH_ICE = GuardSounds.ice("warden_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_ROUSE_ICE = GuardSounds.ice("warden_rouse");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_STEP_ICE = GuardSounds.ice("warden_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_BLOCK_ICE = GuardSounds.ice("warden_block");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_AMBIENT_ICE = GuardSounds.ice("wolf_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_GROWL_ICE = GuardSounds.ice("wolf_growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_HOWL_ICE = GuardSounds.ice("wolf_howl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_HURT_ICE = GuardSounds.ice("wolf_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOLF_DEATH_ICE = GuardSounds.ice("wolf_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_AMBIENT_ICE = GuardSounds.ice("frostling_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_HURT_ICE = GuardSounds.ice("frostling_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LING_DEATH_ICE = GuardSounds.ice("frostling_death");

    private GuardSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> s(String name) {
        String id = "guard." + name;
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("bestiary", id)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> ice(String voice) {
        DeferredHolder<SoundEvent, SoundEvent> h = GuardSounds.s(voice + "_ice");
        ICE.put("guard." + voice, h);
        return h;
    }

    @Nullable
    static SoundEvent iceOf(SoundEvent voice) {
        ResourceLocation id = voice.getLocation();
        if (!"bestiary".equals(id.getNamespace())) {
            return null;
        }
        DeferredHolder<SoundEvent, SoundEvent> h = ICE.get(id.getPath());
        return h == null ? null : h.get();
    }

    static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}

