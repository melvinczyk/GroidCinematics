package com.groid.cinematics.added.asterion.block;

import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** GROID: Asterion's heavy water is not ported (it is plain water here), so the decoration only tracks vanilla waterlogging. */
public interface WaterloggedDecoration extends SimpleWaterloggedBlock {
    static BlockState retain(BlockState state, FluidState fluid) {
        return state.setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
    }
}
