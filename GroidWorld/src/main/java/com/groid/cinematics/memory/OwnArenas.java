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
    record Placed(BoundingBox box, BlockPos center) {}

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
        if (marker != null)
            for (Marker m : level.getEntitiesOfClass(Marker.class, AABB.of(bb).inflate(2), m -> m.getTags().contains(marker))) center = m.blockPosition();
        if (center == null && local != null && !start.getPieces().isEmpty() && start.getPieces().get(0) instanceof PoolElementStructurePiece piece)
            center = StructureTemplate.transform(local, Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
        if (center == null) center = bb.getCenter();
        return new Placed(bb, center);
    }

    /** The Tree of Light's crown, its first piece's corner at {@code at}; its centre the crown's middle. */
    @Nullable
    static Placed tree(ServerLevel level, BlockPos at) {
        BoundingBox bb = com.groid.cinematics.added.soulslike.SoulsLikeArenas.placeTree(level, at);
        return bb == null ? null : new Placed(bb, bb.getCenter());
    }
}
