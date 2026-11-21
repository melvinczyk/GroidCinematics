package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Ember and Icicle blocks the two boss arenas are built of (structures ember/ice_sentinel_arena, ember/fire_gargoyle_arena: tools/port_ember_arenas.py), as {@code groidcinematics:ei_<original id>}. No items: only the arenas place them. */
public final class EiBlocks {
    static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    public static final RegistryObject<Block> ANCIENT_MAGMA_BLOCK = REGISTRY.register("ei_ancient_magma_block", AncientMagmaBlockBlock::new);
    public static final RegistryObject<Block> CRYO_PIPELINE = REGISTRY.register("ei_cryo_pipeline", CryoPipelineBlock::new);
    public static final RegistryObject<Block> ANCIENT_ICE_CORE_BLOCK = REGISTRY.register("ei_ancient_ice_core_block", AncientIceCoreBlockBlock::new);
    public static final RegistryObject<Block> ANCIENT_ICE_RUNE_1 = REGISTRY.register("ei_ancient_ice_rune_1", AncientIceRune1Block::new);
    public static final RegistryObject<Block> ANCIENT_ICE_RUNE_2 = REGISTRY.register("ei_ancient_ice_rune_2", AncientIceRune2Block::new);
    public static final RegistryObject<Block> ANCIENT_ICE_RUNE_3 = REGISTRY.register("ei_ancient_ice_rune_3", AncientIceRune3Block::new);
    public static final RegistryObject<Block> ANCIENT_ICE_RUNE_4 = REGISTRY.register("ei_ancient_ice_rune_4", AncientIceRune4Block::new);
    public static final RegistryObject<Block> ANCIENT_ICE_RUNE_5 = REGISTRY.register("ei_ancient_ice_rune_5", AncientIceRune5Block::new);
    public static final RegistryObject<Block> CRYO_CRYSTAL_CLUSTER_BLOCK = REGISTRY.register("ei_cryo_crystal_cluster_block", CryoCrystalClusterBlockBlock::new);
    public static final RegistryObject<Block> IRON_GRID_BLOCK = REGISTRY.register("ei_iron_grid_block", IronGridBlockBlock::new);
    public static final RegistryObject<Block> MOURNITE_BLOCK = REGISTRY.register("ei_mournite_block", MourniteBlockBlock::new);
    public static final RegistryObject<Block> CRYOICICLEBASE = REGISTRY.register("ei_cryoiciclebase", CryoiciclebaseBlock::new);
    public static final RegistryObject<Block> CRYOICICLEFRUST = REGISTRY.register("ei_cryoiciclefrust", CryoiciclefrustBlock::new);
    public static final RegistryObject<Block> CRYOICICLEMID = REGISTRY.register("ei_cryoiciclemid", CryoiciclemidBlock::new);
    public static final RegistryObject<Block> CRYOICICLETIP = REGISTRY.register("ei_cryoicicletip", CryoicicletipBlock::new);
    public static final RegistryObject<Block> CRYOICICLEMERGETIP = REGISTRY.register("ei_cryoiciclemergetip", CryoiciclemergetipBlock::new);
    public static final RegistryObject<Block> CRYO_ICE_BLOCK = REGISTRY.register("ei_cryo_ice_block", CryoIceBlockBlock::new);
    public static final RegistryObject<Block> MOURNITE_TILE = REGISTRY.register("ei_mournite_tile", MourniteTileBlock::new);
    public static final RegistryObject<Block> MOURNITE_CRYO_LAMP = REGISTRY.register("ei_mournite_cryo_lamp", MourniteCryoLampBlock::new);
    public static final RegistryObject<Block> ISTP_BLOCK = REGISTRY.register("ei_istp_block", ISTPBlockBlock::new);

    private EiBlocks() {}
}
