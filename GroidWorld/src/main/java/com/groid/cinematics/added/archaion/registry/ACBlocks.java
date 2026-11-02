package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.block.HologramBlock;
import com.groid.cinematics.added.archaion.block.ReinforcedBarBlock;
import com.groid.cinematics.added.archaion.block.TeleporterBlock;
import com.groid.cinematics.added.archaion.registry.ACItems;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class ACBlocks {
    public static final DeferredRegister<Block> BLOCK = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    public static final RegistryObject<Block> REINFORCED_POLISHED_DEEPSLATE = ACBlocks.registerBlock("reinforced_polished_deepslate", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(55.0f, 1200.0f)));
    public static final RegistryObject<Block> REINFORCED_DEEPSLATE_BRICKS = ACBlocks.registerBlock("reinforced_deepslate_bricks", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(55.0f, 1200.0f)));
    public static final RegistryObject<Block> REINFORCED_DEEPSLATE_TILES = ACBlocks.registerBlock("reinforced_deepslate_tiles", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(55.0f, 1200.0f)));
    public static final RegistryObject<Block> REINFORCED_DEEPSLATE_PILLAR = ACBlocks.registerBlock("reinforced_deepslate_pillar", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(55.0f, 1200.0f)));
    public static final RegistryObject<Block> DEEPSLATE_PILLAR = ACBlocks.registerBlock("deepslate_pillar", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(4.5f, 1200.0f)));
    public static final RegistryObject<Block> SOUL_LAMP = ACBlocks.registerBlock("soul_lamp", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.3f).sound(SoundType.GLASS).lightLevel(state -> 15)));
    public static final RegistryObject<Block> REINFORCED_GRATE = ACBlocks.registerBlock("reinforced_grate", () -> new net.minecraft.world.level.block.IronBarsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.COPPER).strength(55.0f, 1200.0f).noOcclusion()));
    public static final RegistryObject<Block> REINFORCED_CHAIN = ACBlocks.registerBlock("reinforced_chain", () -> new ChainBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.CHAIN).strength(55.0f, 1200.0f).noOcclusion()));
    public static final RegistryObject<StairBlock> REINFORCED_POLISHED_DEEPSLATE_STAIRS = ACBlocks.registerStairs("reinforced_polished_deepslate_stairs", REINFORCED_POLISHED_DEEPSLATE);
    public static final RegistryObject<StairBlock> REINFORCED_DEEPSLATE_BRICK_STAIRS = ACBlocks.registerStairs("reinforced_deepslate_brick_stairs", REINFORCED_DEEPSLATE_BRICKS);
    public static final RegistryObject<StairBlock> REINFORCED_DEEPSLATE_TILE_STAIRS = ACBlocks.registerStairs("reinforced_deepslate_tile_stairs", REINFORCED_DEEPSLATE_TILES);
    public static final RegistryObject<SlabBlock> REINFORCED_POLISHED_DEEPSLATE_SLAB = ACBlocks.registerSlabs("reinforced_polished_deepslate_slab", REINFORCED_POLISHED_DEEPSLATE);
    public static final RegistryObject<SlabBlock> REINFORCED_DEEPSLATE_BRICK_SLAB = ACBlocks.registerSlabs("reinforced_deepslate_brick_slab", REINFORCED_DEEPSLATE_BRICKS);
    public static final RegistryObject<SlabBlock> REINFORCED_DEEPSLATE_TILE_SLAB = ACBlocks.registerSlabs("reinforced_deepslate_tile_slab", REINFORCED_DEEPSLATE_TILES);
    public static final RegistryObject<WallBlock> REINFORCED_POLISHED_DEEPSLATE_WALL = ACBlocks.registerWalls("reinforced_polished_deepslate_wall", REINFORCED_POLISHED_DEEPSLATE);
    public static final RegistryObject<WallBlock> REINFORCED_DEEPSLATE_BRICK_WALL = ACBlocks.registerWalls("reinforced_deepslate_brick_wall", REINFORCED_DEEPSLATE_BRICKS);
    public static final RegistryObject<WallBlock> REINFORCED_DEEPSLATE_TILE_WALL = ACBlocks.registerWalls("reinforced_deepslate_tile_wall", REINFORCED_DEEPSLATE_TILES);
    public static final RegistryObject<ReinforcedBarBlock> REINFORCED_BARS = ACBlocks.registerBlock("reinforced_bars", () -> new ReinforcedBarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(55.0f, 1200.0f)));
    public static final RegistryObject<HologramBlock> DEEPSLATE_HOLOGRAM = ACBlocks.registerBlock("deepslate_hologram", () -> new HologramBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).noOcclusion().strength(4.5f, 1200.0f)));
    public static final RegistryObject<TeleporterBlock> DEEPSLATE_TELEPORTER = ACBlocks.registerBlock("deepslate_teleporter", () -> new TeleporterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).noOcclusion().strength(4.5f, 1200.0f)));

    public static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        return ACBlocks.registerBlock(name, block, new Item.Properties());
    }

    public static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block, Item.Properties properties) {
        RegistryObject<T> registeredBlock = BLOCK.register(name, block);
        ACItems.ITEM.register(name, () -> new BlockItem((Block)registeredBlock.get(), properties));
        return registeredBlock;
    }

    public static <T extends Block> RegistryObject<StairBlock> registerStairs(String name, RegistryObject<T> block) {
        return ACBlocks.registerBlock(name, () -> new StairBlock(((Block)block.get()).defaultBlockState(), BlockBehaviour.Properties.copy(block.get())));
    }

    public static <T extends Block> RegistryObject<SlabBlock> registerSlabs(String string, RegistryObject<T> block) {
        return ACBlocks.registerBlock(string, () -> new SlabBlock(BlockBehaviour.Properties.copy(block.get())), new Item.Properties());
    }

    public static <T extends Block> RegistryObject<WallBlock> registerWalls(String name, RegistryObject<T> block) {
        return ACBlocks.registerBlock(name, () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.COBBLESTONE_WALL)));
    }
}

