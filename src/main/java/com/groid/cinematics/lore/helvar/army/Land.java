package com.groid.cinematics.lore.helvar.army;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Where the host may stand: the surface, on dry solid ground. Never underground (the surface heightmap), never in water or lava, never on leaves or a roof of ice. */
public final class Land {
    private Land() {}

    /** The surface block at (x, z) if a unit can stand there, else null. */
    public static BlockPos at(ServerLevel level, double x, double z) {
        BlockPos col = BlockPos.containing(x, 0, z);
        if (!level.hasChunkAt(col)) return null;
        BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col);
        BlockState below = level.getBlockState(p.below());
        if (!level.getFluidState(p).isEmpty() || !level.getFluidState(p.below()).isEmpty() || below.getCollisionShape(level, p.below()).isEmpty() || below.is(BlockTags.LEAVES)
                || below.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK) || below.is(net.minecraft.world.level.block.Blocks.CACTUS)) return null;
        return p;
    }

    /** Dry land at (x, z), or the nearest within {@code reach} blocks (searched in rings), or null. */
    public static BlockPos find(ServerLevel level, double x, double z, int reach) {
        BlockPos p = at(level, x, z);
        if (p != null) return p;
        for (int r = 3; r <= reach; r += 3)
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                p = at(level, x + Math.cos(a) * r, z + Math.sin(a) * r);
                if (p != null) return p;
            }
        return null;
    }
}
