package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.block.MoltenFloorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: BlackBone's molten floor (the original's ModBlocks), as {@code groidcinematics:lb_molten_floor}. No item. */
public final class LbBlocks {
    static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    public static final RegistryObject<Block> MOLTEN_FLOOR = REGISTRY.register("lb_molten_floor", () -> new MoltenFloorBlock(Properties.of().mapColor(MapColor.FIRE).lightLevel((state) -> 15).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().sound(SoundType.BASALT).pushReaction(PushReaction.BLOCK).isValidSpawn((state, level, pos, type) -> false)));

    private LbBlocks() {}
}
