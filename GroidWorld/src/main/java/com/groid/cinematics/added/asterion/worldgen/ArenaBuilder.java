package com.groid.cinematics.added.asterion.worldgen;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.PillarBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.LevelReader;

/**
 * GROID: lays out the Minotaur's arena, Asterion's nine 41x48x41 catacomb arena parts, as Asterion did around the world origin (x and z within 61, y from 49): the whole arena
 * in one go, then its boss pillars (27 tall) and the fight is armed. Asterion placed it chunk by chunk as the world generated.
 */
public final class ArenaBuilder {
    public static final int FLOOR_Y = 49;
    public static final int RADIUS = 61;

    private ArenaBuilder() {}

    /** Cyan wool marks spots the authors left to the generator. */
    private static final StructureProcessor REMOVE_MARKERS = new StructureProcessor() {
        @Override
        public StructureTemplate.StructureBlockInfo processBlock(LevelReader world, BlockPos origin, BlockPos reference, StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo transformed, StructurePlaceSettings settings) {
            return transformed.state().is(Blocks.CYAN_WOOL) ? new StructureTemplate.StructureBlockInfo(transformed.pos(), Blocks.AIR.defaultBlockState(), null) : transformed;
        }

        @Override
        protected StructureProcessorType<?> getType() { return StructureProcessorType.BLOCK_IGNORE; }
    };

    /** @return whether every part was found and placed */
    public static boolean place(ServerLevel level) {
        boolean all = true;
        for (int part = 1; part <= 9; ++part) {
            BlockPos origin = new BlockPos(-RADIUS + (part - 1) % 3 * 41, FLOOR_Y, -RADIUS + (part - 1) / 3 * 41);
            var template = level.getStructureManager().get(Asterion.res("catacombs/arena_part" + part));
            if (template.isEmpty()) {
                all = false;
                continue;
            }
            BoundingBox clip = new BoundingBox(origin.getX(), FLOOR_Y, origin.getZ(), origin.getX() + 40, FLOOR_Y + 47, origin.getZ() + 40);
            StructurePlaceSettings settings = new StructurePlaceSettings().setBoundingBox(clip).setIgnoreEntities(true).setKeepLiquids(false).addProcessor(REMOVE_MARKERS);
            template.get().placeInWorld(level, origin, origin, settings, RandomSource.create(part), 18);
        }
        // each pillar root grows its 27-tall structure, standing on a mazesteel block
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -RADIUS; x <= RADIUS; ++x) {
            for (int z = -RADIUS; z <= RADIUS; ++z) {
                for (int y = FLOOR_Y; y <= FLOOR_Y + 8; ++y) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (!state.is(Asterion.PILLAR) || !PillarBlock.isRoot(state)) continue;
                    BlockPos root = cursor.immutable();
                    level.setBlock(root.below(), Asterion.MAZESTEEL_BLOCK.defaultBlockState(), 18);
                    PillarBlock.placeStructure((pos, part) -> level.setBlock(pos, part, 18), root, 27);
                    break;
                }
            }
        }
        WorldGenerator.armBossArena(level);
        return all;
    }
}
