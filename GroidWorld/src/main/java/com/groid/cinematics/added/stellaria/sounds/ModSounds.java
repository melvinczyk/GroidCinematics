package com.groid.cinematics.added.stellaria.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: their sounds the bosses use, as {@code stellaria.<name>} (sounds/stellaria); the events are made here and registered from these same objects. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    public static final SoundEvent ZREGOS_LASER_BEAM = register("zregos_laser_beam");
    public static final SoundEvent ZREGOS_SHATTER = register("zregos_shatter");
    public static final SoundEvent ZREGOS_BOULDERS_BREAK = register("zregos_boulders_break");
    public static final SoundEvent ZREGOS_BOULDERS_SUMMON = register("zregos_boulders_summon");
    public static final SoundEvent PAPER_HIT = register("paper_hit");
    public static final SoundEvent MESSIER_STAR_IMPACT = register("messier_star_impact");
    public static final SoundEvent STATUE_SUMMON = register("statue_summon");
    public static final SoundEvent MESSIER_SPAWN = register("messier_spawn");
    public static final SoundEvent MESSIER_LASERS = register("messier_lasers");
    public static final SoundEvent VOID_DEALER_LASER = register("void_dealer_laser");
    public static final SoundEvent STAR_PHANTOM_TP = register("star_phantom_tp");
    public static final SoundEvent STAR_PHANTOM_SLASH = register("star_phantom_slash");
    public static final SoundEvent STAR_PHANTOM_SHOOT = register("star_phantom_shoot");
    public static final SoundEvent EINIFARBIG_SPAWN = register("einifarbig_spawn");
    public static final SoundEvent EINI_DEFEAT = register("eini_defeat");
    public static final SoundEvent EINI_LASER = register("eini_laser");
    public static final SoundEvent EINI_PHASE = register("eini_phase");
    public static final SoundEvent EINI_STARS = register("eini_stars");
    public static final SoundEvent EINI_TP = register("eini_tp");

    private ModSounds() {}

    private static SoundEvent register(String path) {
        SoundEvent e = SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "stellaria." + path));
        SOUND_EVENTS.register("stellaria." + path, () -> e);
        return e;
    }
}
