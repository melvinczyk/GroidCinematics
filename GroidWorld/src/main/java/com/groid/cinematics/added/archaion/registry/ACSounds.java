package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.Archaion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class ACSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENT = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    public static final RegistryObject<SoundEvent> BRAVE_AMBIENT = ACSounds.register("brave_ambient");
    public static final RegistryObject<SoundEvent> BRAVE_HURT = ACSounds.register("brave_hurt");
    public static final RegistryObject<SoundEvent> BRAVE_DEATH = ACSounds.register("brave_death");
    public static final RegistryObject<SoundEvent> BRAVE_JUMP = ACSounds.register("brave_jump");
    public static final RegistryObject<SoundEvent> ECHO_MACE_THROW = ACSounds.register("echo_mace_throw");
    public static final RegistryObject<SoundEvent> ECHO_STAR_BLAST = ACSounds.register("echo_star_blast");
    public static final RegistryObject<SoundEvent> LOD_ACTION_START = ACSounds.register("lod_action_start");
    public static final RegistryObject<SoundEvent> LOD_ACTIVATE = ACSounds.register("lod_activate");
    public static final RegistryObject<SoundEvent> LOD_ACTIVATE_SMASH = ACSounds.register("lod_activate_smash");
    public static final RegistryObject<SoundEvent> LOD_AMBIENT = ACSounds.register("lod_ambient");
    public static final RegistryObject<SoundEvent> LOD_DEATH = ACSounds.register("lod_death");
    public static final RegistryObject<SoundEvent> LOD_HURT = ACSounds.register("lod_hurt");
    public static final RegistryObject<SoundEvent> LOD_SHOOT = ACSounds.register("lod_shoot");
    public static final RegistryObject<SoundEvent> LOD_SMASH = ACSounds.register("lod_smash");
    public static final RegistryObject<SoundEvent> LOD_SPAWN_ARCHAICS = ACSounds.register("lod_spawn_archaics");
    public static final RegistryObject<SoundEvent> LOD_SPIN = ACSounds.register("lod_spin");
    public static final RegistryObject<SoundEvent> LOD_STEP = ACSounds.register("lod_step");
    public static final RegistryObject<SoundEvent> LOD_WARN_ARCHAICS = ACSounds.register("lod_warn_archaics");
    public static final RegistryObject<SoundEvent> LOD_ECHO_CHARGE_INTERACT = ACSounds.register("lod_echo_charge_interact");
    public static final RegistryObject<SoundEvent> LOD_BLOCK_FALL = ACSounds.register("lod_block_fall");
    public static final RegistryObject<SoundEvent> LOD_THEME_PHASE_1 = ACSounds.register("lod_boss_theme_phase_1");
    public static final RegistryObject<SoundEvent> LOD_THEME_PHASE_2 = ACSounds.register("lod_boss_theme_phase_2");
    public static final RegistryObject<SoundEvent> LOD_THEME_PHASE_3 = ACSounds.register("lod_boss_theme_phase_3");
    public static final RegistryObject<SoundEvent> SENTINEL_AMBIENT = ACSounds.register("sentinel_ambient");
    public static final RegistryObject<SoundEvent> SENTINEL_HURT = ACSounds.register("sentinel_hurt");
    public static final RegistryObject<SoundEvent> SENTINEL_DEATH = ACSounds.register("sentinel_death");
    public static final RegistryObject<SoundEvent> SENTINEL_START_CHARGING = ACSounds.register("sentinel_start_charging");
    public static final RegistryObject<SoundEvent> HAUNTER_AMBIENT = ACSounds.register("haunter_ambient");
    public static final RegistryObject<SoundEvent> HAUNTER_EXPLODE = ACSounds.register("haunter_explode");
    public static final RegistryObject<SoundEvent> HAUNTER_HURT = ACSounds.register("haunter_hurt");
    public static final RegistryObject<SoundEvent> TELEPORTER_WARPS = ACSounds.register("teleporter_warps");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENT.register("archaion_" + name, () -> SoundEvent.createVariableRangeEvent(Archaion.prefix("archaion_" + name)));
    }
}

