package com.groid.cinematics.added.mebahel.draugr.sound;

import com.groid.cinematics.added.mebahel.draugr.MebahelCreaturesDraugr;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModSounds {
   public static SoundEvent SWING = registerSoundEvent("swing1");
   public static SoundEvent MUMMY_SPAWN = registerSoundEvent("mummy_spawn");
   public static SoundEvent DRAUGR_AMBIENT_1 = registerSoundEvent("draugr_ambient_1");
   public static SoundEvent DRAUGR_AMBIENT_2 = registerSoundEvent("draugr_ambient_2");
   public static SoundEvent DRAUGR_AMBIENT_3 = registerSoundEvent("draugr_ambient_3");
   public static SoundEvent DRAUGR_AMBIENT_4 = registerSoundEvent("draugr_ambient_4");
   public static SoundEvent DRAUGR_AMBIENT_5 = registerSoundEvent("draugr_ambient_5");
   public static SoundEvent DRAUGR_TAUNT_1 = registerSoundEvent("draugr_taunt_1");
   public static SoundEvent DRAUGR_TAUNT_2 = registerSoundEvent("draugr_taunt_2");
   public static SoundEvent DRAUGR_DEATH_1 = registerSoundEvent("draugr_death_1");
   public static SoundEvent DRAUGR_HURT_1 = registerSoundEvent("draugr_hurt_1");
   public static SoundEvent DRAUGR_HURT_2 = registerSoundEvent("draugr_hurt_2");
   public static SoundEvent DRAUGR_HURT_3 = registerSoundEvent("draugr_hurt_3");
   public static SoundEvent DRAUGR_HURT_4 = registerSoundEvent("draugr_hurt_4");
   public static SoundEvent DRAUGR_WALK_1 = registerSoundEvent("draugr_walk_1");
   public static SoundEvent DRAUGR_FROST_SPELL = registerSoundEvent("draugr_frost_spell");
   public static SoundEvent DRAUGR_ICE_SPIKE = registerSoundEvent("draugr_ice_spike");
   public static SoundEvent WINNING_RAID_1 = registerSoundEvent("winning_raid_1");
   public static SoundEvent STARTING_RAID_1 = registerSoundEvent("starting_raid_1");
   public static SoundEvent FROST_SPIKE_BREAK = registerSoundEvent("frost_spike_break");
   public static SoundEvent FROST_SPELL_3 = registerSoundEvent("frost_spell_3");
   public static SoundEvent FROST_CHARGE = registerSoundEvent("frost_charge");
   public static SoundEvent WEAPON_CRACKED_GROUND = registerSoundEvent("cracked_ground");
   public static SoundEvent WEAPON_GROUND_IMPACT = registerSoundEvent("ground_impact");
   public static SoundEvent WEAPON_SWORD_IMPACT = registerSoundEvent("sword_impact");
   public static SoundEvent WEAPON_SWORD_SLASH = registerSoundEvent("sword_slash");
   public static SoundEvent WEAPON_SWORD_SLASH_RING = registerSoundEvent("sword_slash_ring");
   public static SoundEvent WEAPON_SWORD_BLOCK = registerSoundEvent("sword_block");
   public static SoundEvent FLAME_ATRONACH_ATTACK_1 = registerSoundEvent("flame_atronach_attack_1");
   public static SoundEvent FLAME_ATRONACH_INJURED_1 = registerSoundEvent("flame_atronach_injured_1");
   public static SoundEvent FLAME_ATRONACH_INJURED_2 = registerSoundEvent("flame_atronach_injured_2");
   public static SoundEvent FLAME_ATRONACH_IDLE_1 = registerSoundEvent("flame_atronach_idle_1");
   public static SoundEvent FLAME_ATRONACH_DEATH_1 = registerSoundEvent("flame_atronach_death_1");
   public static SoundEvent FLAME_ATRONACH_WALK_1 = registerSoundEvent("flame_atronach_walk_1");
   public static SoundEvent FLAME_ATRONACH_SUMMON = registerSoundEvent("flame_atronach_summon");
   public static SoundEvent FLAME_ATRONACH_SUMMON_CHARGE = registerSoundEvent("flame_atronach_summon_charge");
   public static SoundEvent FLAME_ATRONACH_SUMMON_CHARGED = registerSoundEvent("flame_atronach_summon_charged");
   public static SoundEvent FIREBOLT_FIRE = registerSoundEvent("firebolt_fire");
   public static SoundEvent FIREBOLT_IMPACT = registerSoundEvent("firebolt_impact");
   public static SoundEvent RUIN_PUZZLE_CLAW = registerSoundEvent("ruin_puzzle_claw_turn");
   public static SoundEvent SKELETON_WARRIOR_AMBIENT_1 = registerSoundEvent("skeleton_warrior_ambient_1");
   public static SoundEvent SKELETON_WARRIOR_AMBIENT_2 = registerSoundEvent("skeleton_warrior_ambient_2");
   public static SoundEvent SKELETON_WARRIOR_DEATH_1 = registerSoundEvent("skeleton_warrior_death_1");
   public static SoundEvent SKELETON_WARRIOR_DEATH_2 = registerSoundEvent("skeleton_warrior_death_2");
   public static SoundEvent SKELETON_WARRIOR_HURT_2 = registerSoundEvent("skeleton_warrior_hurt_2");
   public static SoundEvent SKELETON_WARRIOR_HURT_3 = registerSoundEvent("skeleton_warrior_hurt_3");
   public static SoundEvent SKELETON_WARRIOR_WALK_1 = registerSoundEvent("skeleton_warrior_walk_1");

   private static SoundEvent registerSoundEvent(String name) {
      ResourceLocation id = new ResourceLocation("mebahelcreaturesdraugr", name);
      return (SoundEvent)Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
   }

   public static void registerSounds() {
      MebahelCreaturesDraugr.LOGGER.info("[Mebahel's Creatures - Draugr] Registering sounds formebahelcreaturesdraugr.");
   }
}
