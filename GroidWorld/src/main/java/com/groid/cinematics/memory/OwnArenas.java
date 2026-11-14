package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/**
 * A memory boss's own mod arena, built whole on a fight plot (docs/delve/MEMORY_HALL.md): a jigsaw structure placed as {@code /place structure} places it
 * (Melkor's Keep, the Cinder arenas), or the Tree of Light's crown. Its centre is a marker the structure carries (the Cinder arenas' own fight markers) or a
 * point in its first piece; its box is what is cleared after.
 */
final class OwnArenas {
    /** {@code marked}: the centre is a point the arena itself marks at its fight's height (a marker or a local point), not just its box's middle. */
    record Placed(BoundingBox box, BlockPos center, boolean marked) {}

    private OwnArenas() {}

    /** Places structure {@code id} with its start in {@code at}'s chunk; null if it cannot be placed. */
    @Nullable
    static Placed structure(ServerLevel level, ResourceLocation id, BlockPos at, @Nullable String marker, @Nullable BlockPos local) {
        var st = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
        if (st == null) return null;
        var gen = level.getChunkSource().getGenerator();
        StructureStart start = st.generate(level.registryAccess(), gen, gen.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(),
                level.getSeed(), new ChunkPos(at), 0, level, b -> true);
        if (!start.isValid()) return null;
        BoundingBox bb = start.getBoundingBox();
        for (int cx = bb.minX() >> 4; cx <= bb.maxX() >> 4; cx++)
            for (int cz = bb.minZ() >> 4; cz <= bb.maxZ() >> 4; cz++) {
                level.getChunk(cx, cz);                                                         // loaded, so the pieces land
                ChunkPos cp = new ChunkPos(cx, cz);
                start.placeInChunk(level, level.structureManager(), gen, level.getRandom(),
                        new BoundingBox(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ(), cp.getMaxBlockX(), level.getMaxBuildHeight(), cp.getMaxBlockZ()), cp);
            }
        BlockPos center = null;
        boolean marked = true;
        if (marker != null)
            for (Marker m : level.getEntitiesOfClass(Marker.class, AABB.of(bb).inflate(2), m -> m.getTags().contains(marker))) center = m.blockPosition();
        if (center == null && local != null && !start.getPieces().isEmpty() && start.getPieces().get(0) instanceof PoolElementStructurePiece piece)
            center = StructureTemplate.transform(local, Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
        if (center == null) {
            center = bb.getCenter();
            marked = false;
        }
        return new Placed(bb, center, marked);
    }

    /** The Tree of Light's crown, its first piece's corner at {@code at}; its centre the crown's middle. */
    @Nullable
    static Placed tree(ServerLevel level, BlockPos at) {
        BoundingBox bb = com.groid.cinematics.added.soulslike.SoulsLikeArenas.placeTree(level, at, CROWN);
        if (bb == null) return null;
        var powder = net.minecraft.world.level.block.Blocks.WHITE_CONCRETE_POWDER;
        var hard = net.minecraft.world.level.block.Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int y = at.getY() + CROWN; y <= at.getY() + CROWN + 1; y++)
            for (int x = bb.minX(); x <= bb.maxX(); x++)
                for (int z = bb.minZ(); z <= bb.maxZ(); z++)
                    if (level.getBlockState(q.set(x, y, z)).is(powder)) level.setBlock(q, hard, 2 | 16);
        return new Placed(bb, bb.getCenter(), false);
    }

    /** The Tree of Light's arena is the white floor on top of its crown (walked at y 82 of its pieces): a slab of white concrete powder from y 74 up on a
     * sandstone layer. Below that (leaves, branches, trunk) it is not placed. Its two lowest layers are made white concrete (hidden under the floor) so the
     * powder never falls once nothing is under it (cut at 77 it collapsed and dropped the player through, 2026-11-14). */
    static final int CROWN = 74;

    /** The entity of type {@code type} the arena brought (the one nearest its middle), or null. */
    @Nullable
    static net.minecraft.world.entity.LivingEntity anchor(ServerLevel level, BoundingBox box, ResourceLocation type) {
        var c = AABB.of(box).getCenter();
        net.minecraft.world.entity.LivingEntity best = null;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, AABB.of(box).inflate(2),
                e -> type.equals(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()))))
            if (best == null || e.distanceToSqr(c) < best.distanceToSqr(c)) best = e;
        return best;
    }

    /** The floor under {@code at}: the first cell a player can stand in, looking down from it (up to 32 blocks). */
    static BlockPos ground(ServerLevel level, BlockPos at) {
        for (int dy = 0; dy >= -32; dy--)
            if (standable(level, at.offset(0, dy, 0))) return at.offset(0, dy, 0);
        return at;
    }

    /** Where a player starts {@code (dx, dz)} from a fight's centre on its own floor: the first cell to stand in on the line from there back to the
     * centre, within a few blocks of the centre's height, so a wall, a roof or a pit there never takes the start (a start on the arena's roof was the bug). */
    static BlockPos stand(ServerLevel level, BlockPos center, double dx, double dz) {
        int steps = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dz)));
        for (int k = 0; k <= steps; k++) {
            double t = steps == 0 ? 0 : 1.0 - (double) k / steps;
            BlockPos c = new BlockPos(center.getX() + (int) Math.round(dx * t), center.getY(), center.getZ() + (int) Math.round(dz * t));
            for (int dy : new int[]{0, -1, 1, -2, 2, -3, 3, 4, 5})
                if (standable(level, c.offset(0, dy, 0))) return c.offset(0, dy, 0);
        }
        return center;
    }

    private static boolean standable(ServerLevel level, BlockPos q) {
        return level.getBlockState(q.below()).isSolid() && !level.getBlockState(q).isSolid() && !level.getBlockState(q.above()).isSolid()
                && level.getFluidState(q).isEmpty();
    }
}
