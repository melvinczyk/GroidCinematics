package com.groid.cinematics.added.soulslike.nightlord.config;

import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class NightLordConfig {
    public static final double BASE_HEALTH = 500.0;
    public static final double BASE_ARMOR = 10.0;
    public static final double BASE_SPEED = 0.25;
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue HEALTH_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ARMOR_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue SPEED_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue ATTACKS_PER_COMBO;
    public static final ForgeConfigSpec.DoubleValue SWORD_DAMAGE;
    public static final ForgeConfigSpec.IntValue SWORD_DURABILITY;
    public static final ForgeConfigSpec.IntValue SWORD_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue SWORD_CHARGES;
    public static final ForgeConfigSpec.DoubleValue SWORD_WAVE_DAMAGE;

    private NightLordConfig() {
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("Mob Settings");
        builder.push("Night Lord Settings");
        HEALTH_MULTIPLIER = builder.comment(new String[]{"Multiplies health of the Nightlord.", "Applies per phase: phase 1 drains the bar to 1, then he is healed to full", "for phase 2. At 1.0 that is 500 per phase, 1000 over the whole fight."}).defineInRange("Night Lord Health Multiplier", 1.0, 0.0, 1000.0);
        DAMAGE_MULTIPLIER = builder.comment("Multiplies damage dealt by the Nightlord.").defineInRange("Night Lord Damage Multiplier", 1.0, 0.0, 1000.0);
        ARMOR_MULTIPLIER = builder.comment("Multiplies armor of the Nightlord.").defineInRange("Night Lord Armor Multiplier", 1.0, 0.0, 1000.0);
        SPEED_MULTIPLIER = builder.comment("Multiplies movement speed of the Nightlord.").defineInRange("Night Lord Speed Multiplier", 1.0, 0.0, 1000.0);
        ATTACKS_PER_COMBO = builder.comment(new String[]{"How many attacks the Nightlord chains before he takes a breather.", "Only applies to phase 2 - in phase 1 he recovers after every attack.", "There is also a one in three chance per attack to cut the chain short,", "so the average is well below this number. Lower it to make the fight", "less relentless."}).defineInRange("Night Lord Attacks Per Combo", 5, 1, 20);
        builder.pop();
        MelkorConfig.defineMob(builder);
        builder.pop();
        builder.push("Item Settings");
        builder.push("Dark Moon Greatsword Settings");
        SWORD_DAMAGE = builder.comment("Melee attack damage of the Dark Moon Greatsword, in half-hearts.").defineInRange("Dark Moon Greatsword Damage", 12.0, 0.0, 2048.0);
        SWORD_DURABILITY = builder.comment("How many uses the sword has before it breaks.").defineInRange("Dark Moon Greatsword Durability", 2031, 1, 100000);
        SWORD_COOLDOWN_SECONDS = builder.comment("Cooldown after the last charge has been spent, in seconds.").defineInRange("Dark Moon Greatsword Cooldown", 120, 0, 3600);
        SWORD_CHARGES = builder.comment(new String[]{"How many light waves can be fired before the cooldown starts.", "Each right-click spends one charge."}).defineInRange("Dark Moon Greatsword Charges", 3, 1, 64);
        SWORD_WAVE_DAMAGE = builder.comment(new String[]{"Damage of a single light wave, in half-hearts.", "Applies to every wave regardless of its element - the element only decides", "the extra status effect (fire, poison, slowness) that comes on top."}).defineInRange("Dark Moon Greatsword Wave Damage", 7.0, 0.0, 2048.0);
        builder.pop();
        MelkorConfig.defineItem(builder);
        builder.pop();
        SPEC = builder.build();
    }
}

