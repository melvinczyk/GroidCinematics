package com.groid.cinematics.added.mebahel.dwarven.block.block;

import com.groid.cinematics.added.mebahel.dwarven.MebahelCreaturesDwarven;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwarvenMetalPipeBlock;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwemerChestBlock;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwemerMetalPipeGearBlock;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwemerSpiderBlock;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModBlocks {
   public static final Block DWARVEN_SPIDER_BLOCK = registerBlock("dwarven_spider_block", new DwemerSpiderBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));
   public static final Block DWEMER_CHEST = registerBlock("dwemer_chest", new DwemerChestBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));
   public static final Block DWEMER_METAL_PIPE = registerBlock("dwemer_metal_pipe", new DwarvenMetalPipeBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));
   public static final Block DWEMER_METAL_PIPE_GEAR = registerBlock("dwemer_metal_pipe_gear", new DwemerMetalPipeGearBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));
   public static final Block DWEMER_METAL_BLOCK = registerBlock("dwemer_metal_block", new Block(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK)));

   private static Block registerBlock(String name, Block block) {
      registerBlockItem(name, block);
      return (Block)Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation("mebahelcreaturesdwarven", name), block);
   }

   private static void registerBlockItem(String name, Block block) {
      Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("mebahelcreaturesdwarven", name), new BlockItem(block, new FabricItemSettings()));
   }

   public static void registerModBlocks() {
      MebahelCreaturesDwarven.LOGGER.info("Registering blocks for com.groid.cinematics.added.mebahel.dwarven.");
   }
}
