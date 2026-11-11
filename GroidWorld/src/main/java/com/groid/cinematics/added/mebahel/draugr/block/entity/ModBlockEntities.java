package com.groid.cinematics.added.mebahel.draugr.block.entity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import com.groid.cinematics.added.mebahel.draugr.MebahelCreaturesDraugr;
import com.groid.cinematics.added.mebahel.draugr.block.block.ModBlocks;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrChestBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.FrostBiteTrapBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.FrostSpikeTrapBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModBlockEntities {
   public static final BlockEntityType<FrostSpikeTrapBlockEntity> FIREBOLT_TRAP_BLOCK_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.tryBuild("mebahelcreaturesdraugr", "spellcaster_trap_firebolt_be"), FabricBlockEntityTypeBuilder.create(FrostSpikeTrapBlockEntity::new, new Block[]{ModBlocks.SPELLCASTER_TRAP_FIREBOLT_BLOCK, ModBlocks.DUNGEON_SPELLCASTER_TRAP_FIREBOLT_BLOCK}).build());
   public static final BlockEntityType<FrostSpikeTrapBlockEntity> FROST_SPIKE_TRAP_BLOCK_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.tryBuild("mebahelcreaturesdraugr", "spellcaster_trap_frost_spike_be"), FabricBlockEntityTypeBuilder.create(FrostSpikeTrapBlockEntity::new, new Block[]{ModBlocks.SPELLCASTER_TRAP_FROST_SPIKE_BLOCK, ModBlocks.DUNGEON_SPELLCASTER_TRAP_FROST_SPIKE_BLOCK}).build());
   public static final BlockEntityType<FrostBiteTrapBlockEntity> FROSTBITE_TRAP_BLOCK_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.tryBuild("mebahelcreaturesdraugr", "spellcaster_trap_frostbite_be"), FabricBlockEntityTypeBuilder.create(FrostBiteTrapBlockEntity::new, new Block[]{ModBlocks.SPELLCASTER_TRAP_FROSTBITE_BLOCK, ModBlocks.DUNGEON_SPELLCASTER_TRAP_FROSTBITE_BLOCK}).build());
   public static final BlockEntityType<DraugrAltarBlockEntity> DRAUGR_ALTAR_BLOCK_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_altar_block_entity"), FabricBlockEntityTypeBuilder.create(DraugrAltarBlockEntity::new, new Block[]{ModBlocks.DRAUGR_ALTAR_BLOCK}).build());
   public static final BlockEntityType<DraugrChestBlockEntity> DRAUGR_CHEST_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_chest"), FabricBlockEntityTypeBuilder.create(DraugrChestBlockEntity::new, new Block[]{ModBlocks.DRAUGR_CHEST}).build());

   public static void registerModBlockEntities() {
      MebahelCreaturesDraugr.LOGGER.info("[Mebahel's Creatures - Draugr] Registering BlockEntities for mebahelcreaturesdraugr");
   }
}
