package com.groid.cinematics.added.soulslike.cinder;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/** GROID: where the Time Eraser's arena is: the throne room of Melkor's Keep (the structure ported with the Nightlord and Melkor, {@code SoulsLikeArenas}). */
public final class CinderKeep {
    private static final ResourceKey<Structure> MELKORS_KEEP = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("groidcinematics", "soulslike/melkors_keep"));
    private static final BlockPos ARENA_CENTER_LOCAL = new BlockPos(46, 0, 44);
    private static final Map<Long, BlockPos> CENTERS = new ConcurrentHashMap<>();

    private CinderKeep() {}

    /** The arena's centre if {@code pos} is inside a placed Keep, else null. */
    @Nullable
    public static BlockPos arenaCenter(ServerLevel level, BlockPos pos) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(MELKORS_KEEP);
        if (structure == null) return null;
        StructureStart start = level.structureManager().getStructureAt(pos, structure);
        if (!start.isValid() || start.getPieces().isEmpty()) return null;
        return CENTERS.computeIfAbsent(start.getChunkPos().toLong(), k -> {
            if (start.getPieces().get(0) instanceof PoolElementStructurePiece piece)
                return StructureTemplate.transform(ARENA_CENTER_LOCAL, Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
            return BlockPos.ZERO;
        });
    }
}
