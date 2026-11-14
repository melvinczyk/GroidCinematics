/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ColossusSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "bestiary");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAR = ColossusSounds.sound("roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEP = ColossusSounds.sound("step");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLAM = ColossusSounds.sound("slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> STOMP = ColossusSounds.sound("stomp");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWEEP = ColossusSounds.sound("sweep");
    public static final DeferredHolder<SoundEvent, SoundEvent> INHALE = ColossusSounds.sound("inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> BREATH = ColossusSounds.sound("breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> VOLLEY = ColossusSounds.sound("volley");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRYSTAL = ColossusSounds.sound("crystal");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAPE = ColossusSounds.sound("scrape");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHARGE = ColossusSounds.sound("charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRASH = ColossusSounds.sound("crash");
    public static final DeferredHolder<SoundEvent, SoundEvent> AVALANCHE = ColossusSounds.sound("avalanche");
    public static final DeferredHolder<SoundEvent, SoundEvent> MELT = ColossusSounds.sound("melt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SNORT = ColossusSounds.sound("snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = ColossusSounds.sound("hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = ColossusSounds.sound("death");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAKE = ColossusSounds.sound("wake");

    private ColossusSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        String id = "beast.colossus_" + name;
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("bestiary", id)));
    }

    static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}

