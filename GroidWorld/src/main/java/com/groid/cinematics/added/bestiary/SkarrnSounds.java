/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package com.groid.cinematics.added.bestiary;

import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class SkarrnSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "bestiary");
    public static final DeferredHolder<SoundEvent, SoundEvent> THUNDER = SkarrnSounds.reg("thunder");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRACKLE = SkarrnSounds.reg("crackle");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHARGE_UP = SkarrnSounds.reg("charge_up");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANTLER_BREAK = SkarrnSounds.reg("antler_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROAN = SkarrnSounds.reg("groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = SkarrnSounds.reg("hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = SkarrnSounds.reg("death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STOMP = SkarrnSounds.reg("stomp");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEP = SkarrnSounds.reg("step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WHOOSH = SkarrnSounds.reg("whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> SNORT = SkarrnSounds.reg("snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAP = SkarrnSounds.reg("zap");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPARK = SkarrnSounds.reg("spark");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEAR_FORM = SkarrnSounds.reg("spear_form");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEAR_LAUNCH = SkarrnSounds.reg("spear_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEAR_BURST = SkarrnSounds.reg("spear_burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT = SkarrnSounds.reg("ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_1 = SkarrnSounds.reg("music_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_2 = SkarrnSounds.reg("music_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_3 = SkarrnSounds.reg("music_3");

    private SkarrnSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("bestiary", name)));
    }
}

