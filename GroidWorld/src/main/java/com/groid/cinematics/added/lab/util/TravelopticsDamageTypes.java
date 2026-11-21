/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.DamageSources
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageType
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 */
package com.groid.cinematics.added.lab.util;

import com.groid.cinematics.added.lab.iron.DamageSources;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class TravelopticsDamageTypes {
    public static final ResourceKey<DamageType> NULLFLARE_BLAST = TravelopticsDamageTypes.register("nullflare_blast");
    public static final ResourceKey<DamageType> NULLFLARE_FIRE = TravelopticsDamageTypes.register("nullflare_fire");
    public static final ResourceKey<DamageType> NULLFLARE_ICE = TravelopticsDamageTypes.register("nullflare_ice");
    public static final ResourceKey<DamageType> VOIDSTRIKE_REAPER_BONUS_DAMAGE = TravelopticsDamageTypes.register("voidstrike_reaper_bonus_damage");
    public static final ResourceKey<DamageType> REVERSAL = TravelopticsDamageTypes.register("reversal");
    public static final ResourceKey<DamageType> VOID_UPPERCUT = TravelopticsDamageTypes.register("void_uppercut");
    public static final ResourceKey<DamageType> AERIAL_COLLAPSE = TravelopticsDamageTypes.register("aerial_collapse");
    public static final ResourceKey<DamageType> EXTENDED_WATER_BOLT = TravelopticsDamageTypes.register("extended_water_bolt");
    public static final ResourceKey<DamageType> BLACKOUT = TravelopticsDamageTypes.register("blackout");
    public static final ResourceKey<DamageType> ASTEROID_IMPACT_CRATER = TravelopticsDamageTypes.register("asteroid_impact_crater");
    public static final ResourceKey<DamageType> AQUA_MAGIC = TravelopticsDamageTypes.register("aqua_magic");
    public static final ResourceKey<DamageType> LINGERING_STRAIN = TravelopticsDamageTypes.register("lingering_strain");
    public static final ResourceKey<DamageType> PRIMORDIAL_CREST = TravelopticsDamageTypes.register("primordial_crest");
    public static final ResourceKey<DamageType> TECTONIC_CREST = TravelopticsDamageTypes.register("tectonic_crest");
    public static final ResourceKey<DamageType> BLIZZARD_DAMAGE = TravelopticsDamageTypes.register("blizzard_damage");
    public static final ResourceKey<DamageType> LAMENT_OF_THE_MOON = TravelopticsDamageTypes.register("lament_of_the_moon");
    public static final ResourceKey<DamageType> ETERNAL_HUNGER = TravelopticsDamageTypes.register("eternal_hunger");
    public static final ResourceKey<DamageType> PHANTOM_BLOOM = TravelopticsDamageTypes.register("phantom_bloom");
    public static final ResourceKey<DamageType> ZAEVORATH_MAGIC = TravelopticsDamageTypes.register("zaevorath_magic");

    public static ResourceKey<DamageType> register(String name) {
        return ResourceKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)name));
    }

    public static DamageSource causeLamentOfTheMoonDamage(LivingEntity target, LivingEntity attacker) {
        return new DamageSource(DamageSources.getHolderFromResource(target, LAMENT_OF_THE_MOON), attacker);
    }

    public static DamageSource causeEternalHungerDamage(LivingEntity target, LivingEntity attacker) {
        return new DamageSource(DamageSources.getHolderFromResource(target, ETERNAL_HUNGER), attacker);
    }

    public static DamageSource causeZaevorathMagicDamage(Entity target, Entity attacker) {
        return new DamageSource(DamageSources.getHolderFromResource(target, ZAEVORATH_MAGIC), attacker);
    }
}

