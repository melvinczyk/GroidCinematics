package com.groid.cinematics.added.antarchy;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the original's AntarchySoundEvents, cut to the events the ported mobs play, as {@code groidcinematics:antarchy_<event>}
 * (tools/port_antarchy.py --assets copies their files and sounds.json entries from this list).
 */
public final class AntarchySoundEvents {
    static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");

    public static final RegistryObject<SoundEvent> BASILISK_DEATH = register("basilisk_death");
    public static final RegistryObject<SoundEvent> BASILISK_HISS = register("basilisk_hiss");
    public static final RegistryObject<SoundEvent> BASILISK_HURT = register("basilisk_hurt");
    public static final RegistryObject<SoundEvent> DIMENSIONAL_TEAR_CLOSE = register("dimensional_tear_close");
    public static final RegistryObject<SoundEvent> DIMENSIONAL_TEAR_CREATURE_LEAVES = register("dimensional_tear_creature_leaves");
    public static final RegistryObject<SoundEvent> DIMENSIONAL_TEAR_OPEN = register("dimensional_tear_open");
    public static final RegistryObject<SoundEvent> EMPEROR_SCORPION_AMBIENT = register("emperor_scorpion_ambient");
    public static final RegistryObject<SoundEvent> EMPEROR_SCORPION_ATTACK = register("emperor_scorpion_attack");
    public static final RegistryObject<SoundEvent> EMPEROR_SCORPION_HURT = register("emperor_scorpion_hurt");
    public static final RegistryObject<SoundEvent> EMPEROR_SCORPION_ROAR = register("emperor_scorpion_roar");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_ATTACK = register("hercules_beetle_attack");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_CHARGE_START = register("hercules_beetle_charge_start");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_CRY = register("hercules_beetle_cry");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_HURT = register("hercules_beetle_hurt");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_IDLE = register("hercules_beetle_idle");
    public static final RegistryObject<SoundEvent> HERCULES_BEETLE_KNOCKED_DOWN = register("hercules_beetle_knocked_down");
    public static final RegistryObject<SoundEvent> KING_BEAM_SHOOT = register("king_beam_shoot");
    public static final RegistryObject<SoundEvent> KING_BITE = register("king_bite");
    public static final RegistryObject<SoundEvent> KING_DEATH = register("king_death");
    public static final RegistryObject<SoundEvent> KING_DECREE = register("king_decree");
    public static final RegistryObject<SoundEvent> KING_DECREE_CAST = register("king_decree_cast");
    public static final RegistryObject<SoundEvent> KING_FIREBALL_SHOOT = register("king_fireball_shoot");
    public static final RegistryObject<SoundEvent> KING_FLY_LOOP = register("king_fly_loop");
    public static final RegistryObject<SoundEvent> KING_HURT = register("king_hurt");
    public static final RegistryObject<SoundEvent> KING_ICE_SPIKES = register("king_ice_spikes");
    public static final RegistryObject<SoundEvent> KING_IDLE = register("king_idle");
    public static final RegistryObject<SoundEvent> KING_JUDGEMENT = register("king_judgement");
    public static final RegistryObject<SoundEvent> KING_ROAR = register("king_roar");
    public static final RegistryObject<SoundEvent> KING_STOMP = register("king_stomp");
    public static final RegistryObject<SoundEvent> KING_SUCCESS = register("king_success");
    public static final RegistryObject<SoundEvent> KING_WING_FLAP = register("king_wing_flap");
    public static final RegistryObject<SoundEvent> KRAKEN_ATTACK = register("kraken_attack");
    public static final RegistryObject<SoundEvent> KRAKEN_DEATH = register("kraken_death");
    public static final RegistryObject<SoundEvent> KRAKEN_FLYING_LOOP = register("kraken_flying_loop");
    public static final RegistryObject<SoundEvent> KRAKEN_HURT = register("kraken_hurt");
    public static final RegistryObject<SoundEvent> KRAKEN_ROAR = register("kraken_roar");
    public static final RegistryObject<SoundEvent> KRAKEN_SPIN = register("kraken_spin");
    public static final RegistryObject<SoundEvent> KRAKEN_SUMMON = register("kraken_summon");
    public static final RegistryObject<SoundEvent> MANTICORE_BITE = register("manticore_bite");
    public static final RegistryObject<SoundEvent> MANTICORE_FLY = register("manticore_fly");
    public static final RegistryObject<SoundEvent> MANTICORE_IDLE = register("manticore_idle");
    public static final RegistryObject<SoundEvent> MANTICORE_WALK = register("manticore_walk");
    public static final RegistryObject<SoundEvent> MANTIS_AMBIENT = register("mantis_ambient");
    public static final RegistryObject<SoundEvent> MANTIS_ATTACK = register("mantis_attack");
    public static final RegistryObject<SoundEvent> MANTIS_FLY_LOOP = register("mantis_fly_loop");
    public static final RegistryObject<SoundEvent> MANTIS_HURT = register("mantis_hurt");
    public static final RegistryObject<SoundEvent> MISSILE_SQUID_AMBIENT = register("missile_squid_ambient");
    public static final RegistryObject<SoundEvent> MISSILE_SQUID_ATTACK = register("missile_squid_attack");
    public static final RegistryObject<SoundEvent> MISSILE_SQUID_DEATH = register("missile_squid_death");
    public static final RegistryObject<SoundEvent> MISSILE_SQUID_HURT = register("missile_squid_hurt");
    public static final RegistryObject<SoundEvent> NIGHTMARE_BITE = register("nightmare_bite");
    public static final RegistryObject<SoundEvent> NIGHTMARE_DEATH = register("nightmare_death");
    public static final RegistryObject<SoundEvent> NIGHTMARE_FLAP = register("nightmare_flap");
    public static final RegistryObject<SoundEvent> NIGHTMARE_IDLE = register("nightmare_idle");
    public static final RegistryObject<SoundEvent> NIGHTMARE_ROAR = register("nightmare_roar");
    public static final RegistryObject<SoundEvent> QUEEN_BEAM_END = register("queen_beam_end");
    public static final RegistryObject<SoundEvent> QUEEN_BEAM_LOOP = register("queen_beam_loop");
    public static final RegistryObject<SoundEvent> QUEEN_BEAM_SHOOT = register("queen_beam_shoot");
    public static final RegistryObject<SoundEvent> QUEEN_BEAM_START = register("queen_beam_start");
    public static final RegistryObject<SoundEvent> QUEEN_BITE = register("queen_bite");
    public static final RegistryObject<SoundEvent> QUEEN_DEATH = register("queen_death");
    public static final RegistryObject<SoundEvent> QUEEN_FLY_LOOP = register("queen_fly_loop");
    public static final RegistryObject<SoundEvent> QUEEN_HURT = register("queen_hurt");
    public static final RegistryObject<SoundEvent> QUEEN_IDLE = register("queen_idle");
    public static final RegistryObject<SoundEvent> QUEEN_ROAR = register("queen_roar");
    public static final RegistryObject<SoundEvent> SCORPION_AMBIENT = register("scorpion_ambient");
    public static final RegistryObject<SoundEvent> SCORPION_ATTACK = register("scorpion_attack");
    public static final RegistryObject<SoundEvent> SCORPION_HURT = register("scorpion_hurt");
    public static final RegistryObject<SoundEvent> SPIT_BUG_HURT = register("spit_bug_hurt");
    public static final RegistryObject<SoundEvent> SPIT_BUG_IDLE = register("spit_bug_idle");
    public static final RegistryObject<SoundEvent> SPIT_BUG_SPIT = register("spit_bug_spit");
    public static final RegistryObject<SoundEvent> SPRINGBUG_HURT = register("springbug_hurt");
    public static final RegistryObject<SoundEvent> SPRINGBUG_IDLE = register("springbug_idle");
    public static final RegistryObject<SoundEvent> SPRINGBUG_JUMP = register("springbug_jump");
    public static final RegistryObject<SoundEvent> STRATOSHARK_BITE = register("stratoshark_bite");
    public static final RegistryObject<SoundEvent> STRATOSHARK_DEATH = register("stratoshark_death");
    public static final RegistryObject<SoundEvent> STRATOSHARK_FLY = register("stratoshark_fly");
    public static final RegistryObject<SoundEvent> STRATOSHARK_HURT = register("stratoshark_hurt");
    // played only by the animations' sound keyframes
    public static final RegistryObject<SoundEvent> BASILISK_BITE = register("basilisk_bite");
    public static final RegistryObject<SoundEvent> BASILISK_IDLE_LOOP = register("basilisk_idle_loop");
    public static final RegistryObject<SoundEvent> BASILISK_SLITHER_LOOP = register("basilisk_slither_loop");
    public static final RegistryObject<SoundEvent> KRAKEN_FLYING_SIDEWAYS_LOOP = register("kraken_flying_sideways_loop");

    private AntarchySoundEvents() {}

    private static RegistryObject<SoundEvent> register(String id) {
        return REGISTRY.register("antarchy_" + id, () -> SoundEvent.createVariableRangeEvent(AntarchyPort.id(id)));
    }
}
