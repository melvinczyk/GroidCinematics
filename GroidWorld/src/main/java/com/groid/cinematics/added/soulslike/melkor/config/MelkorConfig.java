package com.groid.cinematics.added.soulslike.melkor.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MelkorConfig {
    public static final double BASE_HEALTH = 600.0;
    public static final double BASE_ARMOR = 10.0;
    public static final double BASE_SPEED = 0.25;
    public static final double PHASE_CHANGE_FRACTION = 0.5;
    public static ForgeConfigSpec.DoubleValue HEALTH_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue ARMOR_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue SPEED_MULTIPLIER;
    public static ForgeConfigSpec.IntValue ATTACKS_PER_COMBO;
    public static ForgeConfigSpec.DoubleValue SPEAR_DAMAGE;
    public static ForgeConfigSpec.IntValue SPEAR_DURABILITY;
    public static ForgeConfigSpec.IntValue SPEAR_WAVE_CHARGES;
    public static ForgeConfigSpec.DoubleValue SPEAR_WAVE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SPEAR_PILLAR_DAMAGE;
    public static ForgeConfigSpec.IntValue SPEAR_WAVE_COOLDOWN;
    public static ForgeConfigSpec.IntValue SPEAR_PILLAR_COOLDOWN;

    public static void defineMob(ForgeConfigSpec.Builder builder) {
        builder.push("Melkor Settings");
        HEALTH_MULTIPLIER = builder.comment(new String[]{"Multiplies health of Melkor, Eraser of Time.", "This is his total health, not per phase: the phase change fires at half."}).defineInRange("Melkor Health Multiplier", 1.0, 0.0, 1000.0);
        DAMAGE_MULTIPLIER = builder.comment("Multiplies damage dealt by Melkor.").defineInRange("Melkor Damage Multiplier", 1.0, 0.0, 1000.0);
        ARMOR_MULTIPLIER = builder.comment("Multiplies armor of Melkor.").defineInRange("Melkor Armor Multiplier", 1.0, 0.0, 1000.0);
        SPEED_MULTIPLIER = builder.comment("Multiplies movement speed of Melkor.").defineInRange("Melkor Speed Multiplier", 1.0, 0.0, 1000.0);
        ATTACKS_PER_COMBO = builder.comment(new String[]{"How many attacks Melkor chains before he takes a breather.", "The datapack default is 3 (.s_l_b_global te_combo_length).", "Note that he also has a one-in-three chance to cut a combo short."}).defineInRange("Melkor Attacks Per Combo", 3, 1, 20);
        builder.pop();
    }

    public static void defineItem(ForgeConfigSpec.Builder builder) {
        builder.push("Spear of Melkor Settings");
        SPEAR_DAMAGE = builder.comment("Melee attack damage of the Spear of Melkor, in half-hearts.").defineInRange("Spear of Melkor Damage", 12.0, 0.0, 2048.0);
        SPEAR_DURABILITY = builder.comment(new String[]{"How many uses the spear has before it breaks.", "The spear Melkor drops is unbreakable; this applies to any other copy."}).defineInRange("Spear of Melkor Durability", 2031, 1, 100000);
        SPEAR_WAVE_CHARGES = builder.comment("How many flame waves can be fired, three seconds apart, before the long cooldown starts.").defineInRange("Spear of Melkor Wave Charges", 5, 1, 64);
        SPEAR_WAVE_DAMAGE = builder.comment(new String[]{"Damage of a single flame wave hit, in half-hearts.", "Flame waves and fire pillars cast with the spear never hurt players."}).defineInRange("Spear of Melkor Wave Damage", 8.0, 0.0, 2048.0);
        SPEAR_PILLAR_DAMAGE = builder.comment("Damage per hit of the fire pillar, in half-hearts. It keeps hitting for several seconds.").defineInRange("Spear of Melkor Pillar Damage", 50.0, 0.0, 2048.0);
        SPEAR_WAVE_COOLDOWN = builder.comment("Cooldown after the last flame wave charge has been spent, in seconds.").defineInRange("Spear of Melkor Wave Cooldown", 60, 0, 3600);
        SPEAR_PILLAR_COOLDOWN = builder.comment("Cooldown of the fire pillar ability, in seconds.").defineInRange("Spear of Melkor Pillar Cooldown", 60, 0, 3600);
        builder.pop();
    }

    private MelkorConfig() {
    }
}

