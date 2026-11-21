package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: The Creaking Forest's blocks the Cruncher's room is built of and the fight sets or looks for, as {@code groidcinematics:ck_<original id>}. No
 * items. The creaking heart and the amber log are plain blocks here (the original's have a block entity, a GUI and the world's heart hunt).
 */
public final class CkBlocks {
    static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    public static final RegistryObject<Block> CREAKING_NERVES = REGISTRY.register("ck_creaking_nerves", CreakingNervesBlock::new);
    public static final RegistryObject<Block> PALE_STONE = REGISTRY.register("ck_pale_stone", PaleStoneBlock::new);
    public static final RegistryObject<Block> HANGINGFLOVERS = REGISTRY.register("ck_hangingflovers", HangingfloversBlock::new);
    public static final RegistryObject<Block> BLOCKOF_AMBER = REGISTRY.register("ck_blockof_amber", BlockofAmberBlock::new);
    public static final RegistryObject<Block> PALEGLOWMUSHROOMWALL = REGISTRY.register("ck_paleglowmushroomwall", PaleglowmushroomwallBlock::new);
    public static final RegistryObject<Block> HANGINGPALEFLOVERSDOWN = REGISTRY.register("ck_hangingpalefloversdown", HangingpalefloversdownBlock::new);
    public static final RegistryObject<Block> PALE_OAK_STRIPPEDWOOD = REGISTRY.register("ck_pale_oak_strippedwood", PaleOakStrippedwoodBlock::new);
    public static final RegistryObject<Block> ROTTEN_PALE_LOG = REGISTRY.register("ck_rotten_pale_log", RottenPaleLogBlock::new);
    public static final RegistryObject<Block> PALEGLOWMUSHROOM = REGISTRY.register("ck_paleglowmushroom", PaleglowmushroomBlock::new);
    public static final RegistryObject<Block> PALE_LEAVES = REGISTRY.register("ck_pale_leaves", PaleLeavesBlock::new);
    public static final RegistryObject<Block> PALELOG = REGISTRY.register("ck_palelog", PalelogBlock::new);
    public static final RegistryObject<Block> PALE_SMOOTH_STONE = REGISTRY.register("ck_pale_smooth_stone", PaleSmoothStoneBlock::new);
    public static final RegistryObject<Block> PALE_OAK_WOOD = REGISTRY.register("ck_pale_oak_wood", Pale_OakWoodBlock::new);
    public static final RegistryObject<Block> PALE_VINES = REGISTRY.register("ck_pale_vines", PaleVinesBlock::new);
    public static final RegistryObject<Block> PALE_VINES_DOWN = REGISTRY.register("ck_pale_vines_down", PaleVinesDownBlock::new);
    public static final RegistryObject<Block> AMBER_IN_WOOD = REGISTRY.register("ck_amber_in_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.WOOD).strength(2.0F).lightLevel(s -> 6)));
    public static final RegistryObject<Block> CREAKING_HEART = REGISTRY.register("ck_creaking_heart", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.WOOD).strength(10.0F).lightLevel(s -> 9)));

    private CkBlocks() {}
}
