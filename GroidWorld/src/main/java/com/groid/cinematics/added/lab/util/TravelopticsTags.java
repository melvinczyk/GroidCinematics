/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.util.LazyTagLookup
 *  com.groid.cinematics.added.lab.iron.SpellRegistry
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.damagesource.DamageType
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.levelgen.structure.Structure
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 */
package com.groid.cinematics.added.lab.util;

import com.github.L_Ender.cataclysm.util.LazyTagLookup;
import com.groid.cinematics.added.lab.iron.SpellRegistry;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

public class TravelopticsTags {
    public static final TagKey<Item> CAN_CAST_REVERSAL = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"can_cast_reversal"));
    public static final TagKey<Item> ECHO_CURIO = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"echo_curio"));
    public static final TagKey<Item> AQUA_FOCUS = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"aqua_focus"));
    public static final TagKey<Block> TECTONIC_RIFT_DESTROYABLE = TagKey.create((ResourceKey)Registries.BLOCK, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"tectonic_rift_destroyable"));
    public static final TagKey<Block> EXTINCTION_BLOCK_BLACKLIST = TagKey.create((ResourceKey)Registries.BLOCK, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"extinction_block_blacklist"));
    public static final TagKey<Block> EXTREMELY_VALUABLES = TagKey.create((ResourceKey)Registries.BLOCK, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"extremely_valuables"));
    public static final TagKey<Block> IS_ENDSTONE_CATEGORY = TagKey.create((ResourceKey)Registries.BLOCK, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"is_endstone_category"));
    public static final TagKey<EntityType<?>> AERIAL_COLLAPSE_DR = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"aerial_collapse_dr"));
    public static final TagKey<EntityType<?>> SPECTRAL_SHIFT_BLACKLIST = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"spectral_shift_blacklist"));
    public static final TagKey<EntityType<?>> SPECTRAL_BLINK_BLACKLIST = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"spectral_blink_blacklist"));
    public static final TagKey<EntityType<?>> ELEMENT_FIRE = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"element_fire"));
    public static final TagKey<EntityType<?>> SENSED_ENTITIES = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"sensed_entities"));
    public static final TagKey<EntityType<?>> APPROACH_ENTITY_BLACKLIST = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"approach_entity_blacklist"));
    public static final TagKey<EntityType<?>> TEAM_THE_NIGHTWARDEN = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"team_the_nightwarden"));
    public static final TagKey<EntityType<?>> SUPERMASSIVE_BLACKHOLE_PULL_BLACKLIST = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"supermassive_blackhole_pull_blacklist"));
    public static final TagKey<EntityType<?>> TEAM_AQUA_GRANDMASTER = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"team_aqua_grandmaster"));
    public static final TagKey<EntityType<?>> BOSS_GLOBAL_ANTI_CC = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"boss_global_anti_cc"));
    public static final TagKey<EntityType<?>> TEAM_ZAEVORATH = TagKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"team_zaevorath"));
    public static final TagKey<DamageType> NIGHTWARDEN_MAGIC_ADAPT = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"nightwarden_magic_adapt"));
    public static final TagKey<DamageType> NIGHTWARDEN_MELEE_PHASE_ACCEPT = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"nightwarden_melee_phase_accept"));
    public static final TagKey<DamageType> BYPASSES_ADAPTATION = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"bypasses_adaptation"));
    public static final TagKey<DamageType> IGNORES_ZAEVORATH_SHIELDS = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"ignores_zaevorath_shields"));
    public static final TagKey<AbstractSpell> AFFECTED_BY_GLOBAL_SUMMON_COUNT = TagKey.create((ResourceKey)SpellRegistry.SPELL_REGISTRY_KEY, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"affected_by_global_summon_count"));
    public static final TagKey<Structure> EYE_OF_NOTHINGNESS_DESTINATION = TagKey.create((ResourceKey)Registries.STRUCTURE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"eye_of_nothingness_destination"));
    public static final TagKey<Structure> CRADLE_OF_WILL_DESTINATION = TagKey.create((ResourceKey)Registries.STRUCTURE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"cradle_of_will_destination"));
    public static final TagKey<Structure> EYE_OF_MOONLIGHT_DESTINATION = TagKey.create((ResourceKey)Registries.STRUCTURE, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"eye_of_moonlight_destination"));
    public static final TagKey<MobEffect> EFFECTIVE_FOR_NIGHTWARDEN = TravelopticsTags.registerEffectTag("effective_for_nightwarden");
    public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_NIGHTWARDEN_LOOKUP = LazyTagLookup.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, EFFECTIVE_FOR_NIGHTWARDEN);
    public static final TagKey<MobEffect> EFFECTIVE_FOR_ELITE_ENEMIES = TravelopticsTags.registerEffectTag("effective_for_elite_enemies");
    public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_ELITE_ENEMIES_LOOKUP = LazyTagLookup.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, EFFECTIVE_FOR_ELITE_ENEMIES);
    public static final TagKey<MobEffect> EFFECTIVE_FOR_ZAEVORATH = TravelopticsTags.registerEffectTag("effective_for_zaevorath");
    public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_ZAEVORATH_LOOKUP = LazyTagLookup.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, EFFECTIVE_FOR_ZAEVORATH);
    public static final TagKey<MobEffect> ZAEVORATH_BAD_EFFECTS_REMOVAL = TravelopticsTags.registerEffectTag("zaevorath_bad_effects_removal");
    public static final LazyTagLookup<MobEffect> ZAEVORATH_BAD_EFFECTS_REMOVAL_LOOKUP = LazyTagLookup.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, ZAEVORATH_BAD_EFFECTS_REMOVAL);

    private static TagKey<MobEffect> registerEffectTag(String name) {
        return TagKey.create((ResourceKey)Registries.MOB_EFFECT, (ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)name));
    }

    public static void init() {
    }
}

