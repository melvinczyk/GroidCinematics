package com.groid.cinematics.added.infinitygolem.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class TestOneProjectileHitsBlockProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z) {
        if (world.isEmptyBlock(BlockPos.containing((double)x, (double)(y + 1.0), (double)z))) {
            world.setBlock(BlockPos.containing((double)x, (double)(y + 1.0), (double)z), Blocks.FIRE.defaultBlockState(), 3);
        }
    }
}

