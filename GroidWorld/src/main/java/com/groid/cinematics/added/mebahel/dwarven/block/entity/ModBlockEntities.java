package com.groid.cinematics.added.mebahel.dwarven.block.entity;

import com.groid.cinematics.added.mebahel.dwarven.MebahelCreaturesDwarven;
import com.groid.cinematics.added.mebahel.dwarven.block.block.ModBlocks;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerChestBlockEntity;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerMetalPipeGearBlockEntity;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerSpiderBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModBlockEntities {
   public static final BlockEntityType<DwemerChestBlockEntity> DWEMER_CHEST_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwemer_chest"), FabricBlockEntityTypeBuilder.create(DwemerChestBlockEntity::new, new Block[]{ModBlocks.DWEMER_CHEST}).build());
   public static final BlockEntityType<DwemerMetalPipeGearBlockEntity> DWARVEN_METAL_PIPE_GEAR = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwemer_metal_pipe_gear"), FabricBlockEntityTypeBuilder.create(DwemerMetalPipeGearBlockEntity::new, new Block[]{ModBlocks.DWEMER_METAL_PIPE_GEAR}).build());
   public static final BlockEntityType<DwemerSpiderBlockEntity> DWEMER_SPIDER_BLOCK_ENTITY = (BlockEntityType)Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_spider_block"), FabricBlockEntityTypeBuilder.create(DwemerSpiderBlockEntity::new, new Block[]{ModBlocks.DWARVEN_SPIDER_BLOCK}).build());

   public static void registerModBlockEntities() {
      MebahelCreaturesDwarven.LOGGER.info("Registering BlockEntities for mebahelcreaturesdwarven");
   }
}
