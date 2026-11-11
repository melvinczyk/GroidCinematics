package com.groid.cinematics.added.mebahel.dwarven.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
   public static final java.util.List<SoundEvent> ALL = new java.util.ArrayList<>();
   public static SoundEvent DWARVEN_SPHERE_AMBIENT_1 = registerSoundEvent("dwarven_sphere_ambient_1");
   public static SoundEvent DWARVEN_SPHERE_ATTACK_1 = registerSoundEvent("dwarven_sphere_attack_1");
   public static SoundEvent DWARVEN_SPHERE_ATTACK_2 = registerSoundEvent("dwarven_sphere_attack_2");
   public static SoundEvent DWARVEN_SPHERE_ATTACK_3 = registerSoundEvent("dwarven_sphere_attack_3");
   public static SoundEvent DWARVEN_SPHERE_INJURED_1 = registerSoundEvent("dwarven_sphere_injured_1");
   public static SoundEvent DWARVEN_SPHERE_INJURED_2 = registerSoundEvent("dwarven_sphere_injured_2");
   public static SoundEvent DWARVEN_SPHERE_BOW_DRAW = registerSoundEvent("dwarven_sphere_bow_draw");
   public static SoundEvent DWARVEN_SPHERE_BOW_RELEASE = registerSoundEvent("dwarven_sphere_bow_release");
   public static SoundEvent DWARVEN_SPHERE_CLOSE = registerSoundEvent("dwarven_sphere_close");
   public static SoundEvent DWARVEN_SPHERE_OPEN = registerSoundEvent("dwarven_sphere_open");
   public static SoundEvent DWARVEN_SPHERE_DEATH_1 = registerSoundEvent("dwarven_sphere_death_1");
   public static SoundEvent DWARVEN_SPHERE_DEATH_2 = registerSoundEvent("dwarven_sphere_death_2");
   public static SoundEvent DWARVEN_SPHERE_WALK = registerSoundEvent("dwarven_sphere_walk");
   public static SoundEvent SWING = registerSoundEvent("swing1");
   public static SoundEvent DWARVEN_SPIDER_WALK = registerSoundEvent("dwarven_spider_walk");
   public static SoundEvent DWARVEN_SPIDER_AMBIENT_1 = registerSoundEvent("dwarven_spider_ambient_1");
   public static SoundEvent DWARVEN_SPIDER_INJURED_1 = registerSoundEvent("dwarven_spider_injured_1");
   public static SoundEvent DWARVEN_SPIDER_DEATH_1 = registerSoundEvent("dwarven_spider_death_1");
   public static SoundEvent DWARVEN_SPIDER_MINING = registerSoundEvent("dwarven_spider_mining");
   public static SoundEvent DWARVEN_SPIDER_JUMP_ATTACK = registerSoundEvent("dwarven_spider_jump_attack");
   public static SoundEvent DWARVEN_SPIDER_JUMP_ATTACK_2 = registerSoundEvent("dwarven_spider_jump_attack_2");
   public static SoundEvent DWARVEN_SPIDER_ATTACK_1 = registerSoundEvent("dwarven_spider_attack_1");
   public static SoundEvent DWARVEN_SPIDER_ATTACK_2 = registerSoundEvent("dwarven_spider_attack_2");
   public static SoundEvent DWARVEN_SPIDER_ATTACK_DOUBLE_1 = registerSoundEvent("dwarven_spider_attack_double_1");
   public static SoundEvent DWARVEN_SPIDER_ATTACK_DELAY_1 = registerSoundEvent("dwarven_spider_attack_delay_1");
   public static SoundEvent DWARVEN_CENTURION_ATTACK_1 = registerSoundEvent("dwarven_centurion_attack_1");
   public static SoundEvent DWARVEN_CENTURION_ATTACK_2 = registerSoundEvent("dwarven_centurion_attack_2");
   public static SoundEvent DWARVEN_CENTURION_DEATH_1 = registerSoundEvent("dwarven_centurion_death_1");
   public static SoundEvent DWARVEN_CENTURION_INJURED_1 = registerSoundEvent("dwarven_centurion_injured_1");
   public static SoundEvent DWARVEN_CENTURION_INJURED_2 = registerSoundEvent("dwarven_centurion_injured_2");
   public static SoundEvent DWARVEN_CENTURION_WALK = registerSoundEvent("dwarven_centurion_walk");
   public static SoundEvent DWARVEN_CENTURION_AMBIENT_1 = registerSoundEvent("dwarven_centurion_ambient_1");
   public static SoundEvent DWARVEN_CENTURION_SHOOTING = registerSoundEvent("dwarven_centurion_shooting");
   public static SoundEvent DWARVEN_CENTURION_POWER_ATTACK = registerSoundEvent("dwarven_centurion_power_attack");
   public static SoundEvent DWARVEN_GEAR_MULTIPLE = registerSoundEvent("dwarven_gear_multiple");
   public static SoundEvent DWARVEN_CHEST_OPEN = registerSoundEvent("dwarven_chest_open");
   public static SoundEvent DWARVEN_CHEST_CLOSE = registerSoundEvent("dwarven_chest_close");
   public static SoundEvent SUMMON_CHARGE = registerSoundEvent("summon_charge");
   public static SoundEvent SUMMON = registerSoundEvent("summon");

   /** GROID: groidcinematics:mb/dwarven/<name>, registered by MebahelBoot with the rest (ALL). */
   private static SoundEvent registerSoundEvent(String name) {
      SoundEvent e = SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mb/dwarven/" + name));
      ALL.add(e);
      return e;
   }

}
