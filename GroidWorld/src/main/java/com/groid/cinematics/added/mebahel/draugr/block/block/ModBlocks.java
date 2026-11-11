package com.groid.cinematics.added.mebahel.draugr.block.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import com.groid.cinematics.added.mebahel.draugr.MebahelCreaturesDraugr;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.DraugrAltarBlock;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.DraugrChestBlock;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.FireboltTrapBlock;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.FrostSpikeTrapBlock;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.FrostbiteTrapBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ModBlocks {
   public static final Block DUNGEON_SPELLCASTER_TRAP_FIREBOLT_BLOCK = registerBlock("dungeon_spellcaster_trap_firebolt", new FireboltTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), false));
   public static final Block SPELLCASTER_TRAP_FIREBOLT_BLOCK = registerBlock("spellcaster_trap_firebolt", new FireboltTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), true));
   public static final Block DUNGEON_SPELLCASTER_TRAP_FROSTBITE_BLOCK = registerBlock("dungeon_spellcaster_trap_frostbite", new FrostbiteTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), false));
   public static final Block SPELLCASTER_TRAP_FROSTBITE_BLOCK = registerBlock("spellcaster_trap_frostbite", new FrostbiteTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), true));
   public static final Block DUNGEON_SPELLCASTER_TRAP_FROST_SPIKE_BLOCK = registerBlock("dungeon_spellcaster_trap_frost_spike", new FrostSpikeTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), false));
   public static final Block SPELLCASTER_TRAP_FROST_SPIKE_BLOCK = registerBlock("spellcaster_trap_frost_spike", new FrostSpikeTrapBlock(Properties.copy(Blocks.STONE_BRICKS).strength(3.5F), true));
   public static final Block DRAUGR_ALTAR_BLOCK = registerBlock("draugr_altar", new DraugrAltarBlock(FabricBlockSettings.copyOf(Blocks.STONE_BRICKS).nonOpaque().strength(50.0F, 1200.0F).requiresTool()));
   public static final Block DRAUGR_CHEST = registerBlock("draugr_chest", new DraugrChestBlock(FabricBlockSettings.copyOf(Blocks.CHEST).nonOpaque()));

   private static Block registerBlock(String name, Block block) {
      registerBlockItem(name, block);
      return (Block)Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation("mebahelcreaturesdraugr", name), block);
   }

   private static Item registerBlockItem(String name, Block block) {
      return (Item)Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("mebahelcreaturesdraugr", name), new BlockItem(block, new FabricItemSettings()));
   }

   public static void registerModBlocks() {
      MebahelCreaturesDraugr.LOGGER.info("[Mebahel's Creatures - Draugr] Registering blocks for mebahelcreaturesdraugr.");
   }
}
