package com.groid.cinematics.added.asterion.port.compat;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

public final class BlockCompat {
    public static FenceGateBlock fenceGate(WoodType wood, BlockBehaviour.Properties props) {
        return new FenceGateBlock(props, wood);
    }
}

