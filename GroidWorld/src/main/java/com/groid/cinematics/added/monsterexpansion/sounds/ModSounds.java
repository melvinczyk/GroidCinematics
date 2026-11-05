package com.groid.cinematics.added.monsterexpansion.sounds;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, com.groid.cinematics.added.monsterexpansion.MonsterExpansion.NS);
   public static final RegistryObject<SoundEvent> GENERIC_LARGE_STOMP = SOUND_EVENTS.register("generic_large_stomp", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_large_stomp")));
   public static final RegistryObject<SoundEvent> GENERIC_PART_BREAK = SOUND_EVENTS.register("generic_part_break", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_part_break")));
   public static final RegistryObject<SoundEvent> GENERIC_LARGE_WHOOSH = SOUND_EVENTS.register("generic_large_whoosh", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_large_whoosh")));
   public static final RegistryObject<SoundEvent> GENERIC_SHORT_WHOOSH = SOUND_EVENTS.register("generic_short_whoosh", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_short_whoosh")));
   public static final RegistryObject<SoundEvent> GENERIC_DRAG = SOUND_EVENTS.register("generic_drag", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_drag")));
   public static final RegistryObject<SoundEvent> GENERIC_SHORT_DRAG = SOUND_EVENTS.register("generic_short_drag", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_short_drag")));
   public static final RegistryObject<SoundEvent> GENERIC_TINY_DRAG = SOUND_EVENTS.register("generic_tiny_drag", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_tiny_drag")));
   public static final RegistryObject<SoundEvent> GENERIC_LARGE_EXPLOSION = SOUND_EVENTS.register("generic_large_explosion", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("generic_large_explosion")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_BITE = SOUND_EVENTS.register("skrythe_air_bite", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_bite")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_KICK = SOUND_EVENTS.register("skrythe_air_kick", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_kick")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_TAILSWIPE = SOUND_EVENTS.register("skrythe_air_tailswipe", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_tailswipe")));
   public static final RegistryObject<SoundEvent> SKRYTHE_FRONT_BITE = SOUND_EVENTS.register("skrythe_front_bite", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_front_bite")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ENRAGED_FRONT_BITE = SOUND_EVENTS.register("skrythe_enraged_front_bite", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_enraged_front_bite")));
   public static final RegistryObject<SoundEvent> SKRYTHE_LEFT_KICK = SOUND_EVENTS.register("skrythe_left_kick", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_left_kick")));
   public static final RegistryObject<SoundEvent> SKRYTHE_RIGHT_BITE = SOUND_EVENTS.register("skrythe_right_bite", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_right_bite")));
   public static final RegistryObject<SoundEvent> SKRYTHE_LEG_STOMP = SOUND_EVENTS.register("skrythe_leg_stomp", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_leg_stomp")));
   public static final RegistryObject<SoundEvent> SKRYTHE_TAILSWIPE = SOUND_EVENTS.register("skrythe_tailswipe", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_tailswipe")));
   public static final RegistryObject<SoundEvent> SKRYTHE_RUSH = SOUND_EVENTS.register("skrythe_rush", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_rush")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ENRAGED_RUSH_RERUSH = SOUND_EVENTS.register("skrythe_enraged_rush_rerush", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_enraged_rush_rerush")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ENRAGED_RUSH_SLIDE = SOUND_EVENTS.register("skrythe_enraged_rush_slide", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_enraged_rush_slide")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_ORB = SOUND_EVENTS.register("skrythe_air_orb", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_orb")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ENRAGED_AIR_ORB = SOUND_EVENTS.register("skrythe_enraged_air_orb", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_enraged_air_orb")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ROAR = SOUND_EVENTS.register("skrythe_roar", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_roar")));
   public static final RegistryObject<SoundEvent> SKRYTHE_ROAR_ENRAGE = SOUND_EVENTS.register("skrythe_roar_enrage", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_roar_enrage")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AERIAL_ASSAULT_RISE = SOUND_EVENTS.register("skrythe_aerial_assault_rise", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_aerial_assault_rise")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AERIAL_ASSAULT_CRASH = SOUND_EVENTS.register("skrythe_aerial_assault_crash", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_aerial_assault_crash")));
   public static final RegistryObject<SoundEvent> SKRYTHE_SEISMIC_ROAR = SOUND_EVENTS.register("skrythe_seismic_roar", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_seismic_roar")));
   public static final RegistryObject<SoundEvent> SKRYTHE_GROUND_STAGGER = SOUND_EVENTS.register("skrythe_ground_stagger", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_ground_stagger")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_STAGGER = SOUND_EVENTS.register("skrythe_air_stagger", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_stagger")));
   public static final RegistryObject<SoundEvent> SKRYTHE_GROUND_TOPPLE = SOUND_EVENTS.register("skrythe_ground_topple", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_ground_topple")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_TOPPLE = SOUND_EVENTS.register("skrythe_air_topple", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_topple")));
   public static final RegistryObject<SoundEvent> SKRYTHE_STRUGGLE = SOUND_EVENTS.register("skrythe_struggle", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_struggle")));
   public static final RegistryObject<SoundEvent> SKRYTHE_TAIL_CUT = SOUND_EVENTS.register("skrythe_tail_cut", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_tail_cut")));
   public static final RegistryObject<SoundEvent> SKRYTHE_TAIL_CUT_RECOVER = SOUND_EVENTS.register("skrythe_tail_cut_recover", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_tail_cut_recover")));
   public static final RegistryObject<SoundEvent> SKRYTHE_AIR_CLAW = SOUND_EVENTS.register("skrythe_air_claw", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_air_claw")));
   public static final RegistryObject<SoundEvent> SKRYTHE_WING_BREAK = SOUND_EVENTS.register("skrythe_wing_break", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_wing_break")));
   public static final RegistryObject<SoundEvent> SKRYTHE_TAIL_SLAM = SOUND_EVENTS.register("skrythe_tail_slam", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("skrythe_tail_slam")));
   public static final RegistryObject<SoundEvent> RHYZA_ROAR_ENRAGE = SOUND_EVENTS.register("rhyza_roar_enrage", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_roar_enrage")));
   public static final RegistryObject<SoundEvent> RHYZA_BACKSLASH = SOUND_EVENTS.register("rhyza_backslash", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_backslash")));
   public static final RegistryObject<SoundEvent> RHYZA_CLAW_UNSTUCK = SOUND_EVENTS.register("rhyza_claw_unstuck", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_claw_unstuck")));
   public static final RegistryObject<SoundEvent> RHYZA_DRAG = SOUND_EVENTS.register("rhyza_drag", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_drag")));
   public static final RegistryObject<SoundEvent> RHYZA_LEAP = SOUND_EVENTS.register("rhyza_leap", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_leap")));
   public static final RegistryObject<SoundEvent> RHYZA_RUSH = SOUND_EVENTS.register("rhyza_rush", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_rush")));
   public static final RegistryObject<SoundEvent> RHYZA_SLASH = SOUND_EVENTS.register("rhyza_slash", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_slash")));
   public static final RegistryObject<SoundEvent> RHYZA_SLAM = SOUND_EVENTS.register("rhyza_slam", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_slam")));
   public static final RegistryObject<SoundEvent> RHYZA_CLAW = SOUND_EVENTS.register("rhyza_claw", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_claw")));
   public static final RegistryObject<SoundEvent> RHYZA_DASH = SOUND_EVENTS.register("rhyza_dash", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_dash")));
   public static final RegistryObject<SoundEvent> RHYZA_FLASHBANG = SOUND_EVENTS.register("rhyza_flashbang", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_flashbang")));
   public static final RegistryObject<SoundEvent> RHYZA_FLASHBANG_HUM = SOUND_EVENTS.register("rhyza_flashbang_hum", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_flashbang_hum")));
   public static final RegistryObject<SoundEvent> RHYZA_FLASHBANG_RING = SOUND_EVENTS.register("rhyza_flashbang_ring", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_flashbang_ring")));
   public static final RegistryObject<SoundEvent> RHYZA_STAGGER = SOUND_EVENTS.register("rhyza_stagger", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rhyza_stagger")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_STAGGER = SOUND_EVENTS.register("leivekilth_stagger", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_stagger")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_CHARGE = SOUND_EVENTS.register("leivekilth_charge", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_charge")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_ICE_CHARGE = SOUND_EVENTS.register("leivekilth_ice_charge", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_ice_charge")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_GROWL = SOUND_EVENTS.register("leivekilth_growl", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_growl")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_BELLY_FLOP = SOUND_EVENTS.register("leivekilth_belly_flop", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_belly_flop")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_BELLY_FLOP_FAST = SOUND_EVENTS.register("leivekilth_belly_flop_fast", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_belly_flop_fast")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_TAIL_CUT = SOUND_EVENTS.register("leivekilth_tail_cut", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_tail_cut")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_ICE_BREATH_LOOP = SOUND_EVENTS.register("leivekilth_ice_breath_loop", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_ice_breath_loop")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_ICE_BREATH_LOOP2 = SOUND_EVENTS.register("leivekilth_ice_breath_loop2", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_ice_breath_loop2")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_ROAR = SOUND_EVENTS.register("leivekilth_roar", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_roar")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_BITE = SOUND_EVENTS.register("leivekilth_bite", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_bite")));
   public static final RegistryObject<SoundEvent> LEIVEKILTH_PRESSURE_BREATH = SOUND_EVENTS.register("leivekilth_pressure_breath", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("leivekilth_pressure_breath")));
   public static final RegistryObject<SoundEvent> RAKOTH_ENRAGE = SOUND_EVENTS.register("rakoth_enrage", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_enrage")));
   public static final RegistryObject<SoundEvent> RAKOTH_ROAR = SOUND_EVENTS.register("rakoth_roar", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_roar")));
   public static final RegistryObject<SoundEvent> RAKOTH_GROWL = SOUND_EVENTS.register("rakoth_growl", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_growl")));
   public static final RegistryObject<SoundEvent> RAKOTH_GALLOP = SOUND_EVENTS.register("rakoth_gallop", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_gallop")));
   public static final RegistryObject<SoundEvent> RAKOTH_GROWL_SHORT = SOUND_EVENTS.register("rakoth_growl_short", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_growl_short")));
   public static final RegistryObject<SoundEvent> RAKOTH_GROWL_LONG = SOUND_EVENTS.register("rakoth_growl_long", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_growl_long")));
   public static final RegistryObject<SoundEvent> RAKOTH_ROLL = SOUND_EVENTS.register("rakoth_roll", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_roll")));
   public static final RegistryObject<SoundEvent> RAKOTH_STAGGER = SOUND_EVENTS.register("rakoth_stagger", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("rakoth_stagger")));
   public static final RegistryObject<SoundEvent> SOUND_RIPPLE = SOUND_EVENTS.register("sound_ripple", () -> SoundEvent.createVariableRangeEvent(MonsterExpansion.id("sound_ripple")));

   public ModSounds() {
   }

   public static void register(IEventBus eventBus) {
      SOUND_EVENTS.register(eventBus);
   }
}
