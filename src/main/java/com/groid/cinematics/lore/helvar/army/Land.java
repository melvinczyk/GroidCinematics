package com.groid.cinematics.lore.helvar.army;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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

    // ------------------------------------------------------------------ entity-aware placement

    /**
     * A spot near (x, y, z) where {@code e} can actually stand: its <b>whole</b> bounding box clear of the world, dry solid
     * ground under its feet, and a way to walk out. The exact column is tried first, then columns within {@code reach} blocks.
     * It is measured with its own {@link Entity#getDimensions}, so a rider enlarged to its pale size is
     * placed as the body it truly has. Returns the feet position, or null if there is nowhere to stand.
     */
    public static Vec3 stand(ServerLevel level, Entity e, double x, double y, double z, int reach) {
        Vec3 at = column(level, e, x, y, z);
        if (at != null) return at;
        for (int r = 2; r <= reach; r += 2)
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                at = column(level, e, x + Math.cos(a) * r, z + Math.sin(a) * r, y);
                if (at != null) return at;
            }
        return null;
    }

    /** The standable feet spot in the column (x, z) nearest to {@code y}, or null. */
    private static Vec3 column(ServerLevel level, Entity e, double x, double yHint, double z) {
        int bx = Mth.floor(x), bz = Mth.floor(z);
        if (!level.hasChunkAt(new BlockPos(bx, 0, bz))) return null;
        if (level.dimension() == Level.OVERWORLD) {                         // the surface, the only floor in the open world
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            return fits(level, e, bx, y, bz) ? new Vec3(bx + 0.5, y, bz + 0.5) : null;
        }
        for (int dy = 0; dy <= 12; dy++) {                                  // elsewhere: the nearest floor to the hint
            int up = Mth.floor(yHint) + dy, down = Mth.floor(yHint) - dy;
            if (fits(level, e, bx, up, bz)) return new Vec3(bx + 0.5, up, bz + 0.5);
            if (dy != 0 && fits(level, e, bx, down, bz)) return new Vec3(bx + 0.5, down, bz + 0.5);
        }
        return null;
    }

    /** Can {@code e} stand with its feet at (x, y, z): box clear, dry solid ground below, and a way out. */
    private static boolean fits(ServerLevel level, Entity e, int x, int y, int z) {
        AABB box = e.getDimensions(e.getPose()).makeBoundingBox(x + 0.5, y, z + 0.5);
        if (level.getBlockCollisions(e, box).iterator().hasNext() || !dry(level, box)) return false;
        BlockPos below = new BlockPos(x, y - 1, z);
        BlockState b = level.getBlockState(below);
        if (b.getCollisionShape(level, below).isEmpty() || !level.getFluidState(below).isEmpty()
                || b.is(BlockTags.LEAVES) || b.is(Blocks.MAGMA_BLOCK) || b.is(Blocks.CACTUS)) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) {                    // not sealed in a shaft: somewhere to walk out
            BlockPos n = new BlockPos(x, y, z).relative(d);
            if (level.getBlockState(n).getCollisionShape(level, n).isEmpty() && level.getBlockState(n.above()).getCollisionShape(level, n.above()).isEmpty()) return true;
        }
        return false;
    }

    /** Nothing but air — and no water or lava — inside {@code box}. */
    private static boolean dry(ServerLevel level, AABB box) {
        for (BlockPos c : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ)))
            if (!level.getFluidState(c).isEmpty()) return false;
        return true;
    }
}
