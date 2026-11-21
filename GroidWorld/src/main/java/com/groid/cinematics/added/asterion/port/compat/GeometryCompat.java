package com.groid.cinematics.added.asterion.port.compat;

import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

public final class GeometryCompat {
    public static AABB fullBlocks(BlockPos a, BlockPos b) {
        return new AABB((double)Math.min(a.getX(), b.getX()), (double)Math.min(a.getY(), b.getY()), (double)Math.min(a.getZ(), b.getZ()), (double)(Math.max(a.getX(), b.getX()) + 1), (double)(Math.max(a.getY(), b.getY()) + 1), (double)(Math.max(a.getZ(), b.getZ()) + 1));
    }

    public static BoundingBox inflate(BoundingBox b, int x, int y, int z) {
        return new BoundingBox(b.minX() - x, b.minY() - y, b.minZ() - z, b.maxX() + x, b.maxY() + y, b.maxZ() + z);
    }

    public static Stream<ChunkPos> chunks(BoundingBox b) {
        return IntStream.rangeClosed(b.minX() >> 4, b.maxX() >> 4).boxed().flatMap(x -> IntStream.rangeClosed(b.minZ() >> 4, b.maxZ() >> 4).mapToObj(z -> new ChunkPos(x.intValue(), z)));
    }
}

