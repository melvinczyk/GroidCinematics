package com.groid.cinematics.added.dodo.init;

import com.groid.cinematics.added.dodo.util.LazyTagLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: the tags the Dead Horn reads, kept in the dodosmobs namespace (data/dodosmobs/tags ships with Groid World). */
public class ModTag {
   public static final TagKey<Block> NETHERITE_MONSTROSITY_IMMUNE = TagKey.create(Registries.BLOCK, new ResourceLocation("dodosmobs", "netherite_monstrosity_immune"));
   public static final TagKey<EntityType<?>> DEAD_CANT_POKE = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("dodosmobs", "dead_cant_poke"));
   public static final TagKey<DamageType> BYPASSES_HURT_TIME = TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("dodosmobs", "bypasses_hurt_time"));
   public static final TagKey<EntityType<?>> TEAM_MALEDICTUS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("dodosmobs", "team_maledictus"));
   public static final TagKey<MobEffect> EFFECTIVE_FOR_BOSSES = TagKey.create(Registries.MOB_EFFECT, new ResourceLocation("dodosmobs", "effective_for_bosses"));
   public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_BOSSES_LOOKUP = LazyTagLookup.create(ForgeRegistries.MOB_EFFECTS, EFFECTIVE_FOR_BOSSES);
}
