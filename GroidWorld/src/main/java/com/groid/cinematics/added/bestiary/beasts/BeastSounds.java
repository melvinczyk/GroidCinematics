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

public final class BeastSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "bestiary");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOAR_AMBIENT = BeastSounds.sound("boar_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOAR_HURT = BeastSounds.sound("boar_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOAR_DEATH = BeastSounds.sound("boar_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENT_CREAK = BeastSounds.sound("ent_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENT_GROAN = BeastSounds.sound("ent_groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_ROAR = BeastSounds.sound("maw_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_BURROW = BeastSounds.sound("maw_burrow");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_BREACH = BeastSounds.sound("maw_breach");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_SPIT = BeastSounds.sound("maw_spit");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_SLAM = BeastSounds.sound("maw_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_THRASH = BeastSounds.sound("maw_thrash");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAW_SUCK = BeastSounds.sound("maw_suck");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_ROAR = BeastSounds.sound("drake_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_FLAP = BeastSounds.sound("drake_flap");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_BREATH = BeastSounds.sound("drake_breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_BITE = BeastSounds.sound("drake_bite");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_CRACK = BeastSounds.sound("ice_crack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_SPIKE = BeastSounds.sound("ice_spike");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_STING = BeastSounds.sound("drake_sting");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_GROAN = BeastSounds.sound("deep_groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_SLAM = BeastSounds.sound("deep_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_JET = BeastSounds.sound("deep_jet");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_WHIRL = BeastSounds.sound("deep_whirl");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_INK = BeastSounds.sound("deep_ink");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_ROAR = BeastSounds.sound("ember_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_STEP = BeastSounds.sound("ember_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_SLAM = BeastSounds.sound("ember_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_FLAME = BeastSounds.sound("ember_flame");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_RUPTURE = BeastSounds.sound("ember_rupture");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_SMOKE = BeastSounds.sound("ember_smoke");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_ROCKS = BeastSounds.sound("ember_rocks");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_SPIT = BeastSounds.sound("deep_spit");
    public static final DeferredHolder<SoundEvent, SoundEvent> INK_SPLAT = BeastSounds.sound("ink_splat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_ARM = BeastSounds.sound("deep_arm");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_GEYSER = BeastSounds.sound("deep_geyser");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_WAVE = BeastSounds.sound("deep_wave");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_SHATTER = BeastSounds.sound("drake_shatter");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_STREAM = BeastSounds.sound("drake_stream");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_REFORM = BeastSounds.sound("drake_reform");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAKE_INHALE = BeastSounds.sound("drake_inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_INHALE = BeastSounds.sound("deep_inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEAST_FALL = BeastSounds.sound("beast_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_SNAP = BeastSounds.sound("crown_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_RUSTLE = BeastSounds.sound("crown_rustle");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_CREAK = BeastSounds.sound("crown_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_SPIT = BeastSounds.sound("crown_spit");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_SPORES = BeastSounds.sound("crown_spores");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_ROAR = BeastSounds.sound("crown_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_HURT = BeastSounds.sound("crown_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_DEATH = BeastSounds.sound("crown_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROWN_LASH = BeastSounds.sound("crown_lash");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SAND_MAW = BeastSounds.music("sand_maw");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_ICE_COLOSSUS = BeastSounds.music("ice_colossus");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_EMBER_HEART = BeastSounds.music("ember_heart");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DEEP_MOTHER = BeastSounds.music("deep_mother");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_TRAP_CROWN = BeastSounds.music("trap_crown");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISC_SAND_MAW = BeastSounds.music("disc_sand_maw");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISC_ICE_COLOSSUS = BeastSounds.music("disc_ice_colossus");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISC_EMBER_HEART = BeastSounds.music("disc_ember_heart");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISC_DEEP_MOTHER = BeastSounds.music("disc_deep_mother");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISC_TRAP_CROWN = BeastSounds.music("disc_trap_crown");

    private BeastSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> music(String name) {
        return SOUNDS.register("music." + name, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("bestiary", "music." + name)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register("beast." + name, () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation("bestiary", "beast." + name)));
    }

    static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}

