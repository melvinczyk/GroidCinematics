/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.BiomeTags
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraft.world.level.block.Block
 *  net.minecraftforge.common.Tags$Biomes
 *  net.minecraftforge.common.Tags$Blocks
 *  net.minecraftforge.common.Tags$EntityTypes
 *  net.minecraftforge.common.Tags$Items
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.common;

import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class Tags {
    private Tags() {
    }

    public static final class Items {
        public static final TagKey<Item> RAW_MATERIALS = net.minecraftforge.common.Tags.Items.RAW_MATERIALS;
        public static final TagKey<Item> ORES = Tags.Items.ORES;
        public static final TagKey<Item> GEMS = Tags.Items.GEMS;
        public static final TagKey<Item> INGOTS = Tags.Items.INGOTS;

        private Items() {
        }
    }

    public static final class Biomes {
        public static final TagKey<Biome> IS_DESERT = Tags.Biomes.IS_DESERT;
        public static final TagKey<Biome> IS_BADLANDS = BiomeTags.IS_BADLANDS;
        public static final TagKey<Biome> IS_SNOWY = Tags.Biomes.IS_SNOWY;
        public static final TagKey<Biome> IS_DEEP_OCEAN = BiomeTags.IS_DEEP_OCEAN;
        public static final TagKey<Biome> IS_OCEAN = BiomeTags.IS_OCEAN;
        public static final TagKey<Biome> IS_SWAMP = Tags.Biomes.IS_SWAMP;
        public static final TagKey<Biome> IS_SAVANNA = BiomeTags.IS_SAVANNA;
        public static final TagKey<Biome> IS_MOUNTAIN = Tags.Biomes.IS_MOUNTAIN;
        public static final TagKey<Biome> IS_JUNGLE = BiomeTags.IS_JUNGLE;
        public static final TagKey<Biome> IS_FOREST = BiomeTags.IS_FOREST;

        private Biomes() {
        }
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> BOSSES = Tags.EntityTypes.BOSSES;

        private EntityTypes() {
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> ORES = Tags.Blocks.ORES;

        private Blocks() {
        }
    }
}

