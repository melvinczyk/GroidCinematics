package com.groid.cinematics.added.slopstrocity.content.worldgen.structure_processor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityStructureProcessorsTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockAgeProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SloppingArenaMossifierProcessor
extends BlockAgeProcessor {
    public static final Codec<SloppingArenaMossifierProcessor> CODEC = Codec.FLOAT.fieldOf("mossiness").xmap(SloppingArenaMossifierProcessor::new, mossifierProcessor -> Float.valueOf(mossifierProcessor.mossiness)).codec();
    /** GROID: 1.20.1 keeps {@code mossiness} private. */
    private final float mossiness;

    public SloppingArenaMossifierProcessor(float mossiness) {
        super(mossiness);
        this.mossiness = mossiness;
    }

    /**
     * GROID: 1.20.1's {@code maybeReplaceFullStoneBlock} is private, so his override of it is applied here: a full stone block takes his replacement, anything else
     * goes to vanilla's ageing as before (the same per-position random).
     */
    @Override
    @Nullable
    public net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo processBlock(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos offset, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo blockInfo, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo relativeBlockInfo,
            net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings) {
        BlockState state = relativeBlockInfo.state();
        if (!state.is(Blocks.STONE_BRICKS) && !state.is(Blocks.STONE) && !state.is(Blocks.CHISELED_STONE_BRICKS))
            return super.processBlock(level, offset, pos, blockInfo, relativeBlockInfo, settings);
        BlockState out = this.maybeReplaceFullStoneBlock(settings.getRandom(relativeBlockInfo.pos()));
        return out != null ? new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), out, relativeBlockInfo.nbt()) : relativeBlockInfo;
    }

    /** GROID: vanilla's private {@code getRandomBlock} pair, as 1.20.1 has it. */
    private BlockState getRandomBlock(RandomSource random, BlockState[] normal, BlockState[] mossy) {
        BlockState[] pick = random.nextFloat() < this.mossiness ? mossy : normal;
        return pick[random.nextInt(pick.length)];
    }

    @Nullable
    protected BlockState maybeReplaceFullStoneBlock(RandomSource random) {
        if (random.nextFloat() >= 0.5f) {
            return null;
        }
        BlockState[] standardStates = new BlockState[]{Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState()};
        BlockState[] mossyStates = new BlockState[]{Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState()};
        return this.getRandomBlock(random, standardStates, mossyStates);
    }

    @NotNull
    protected StructureProcessorType<?> getType() {
        return (StructureProcessorType)SlopstrocityStructureProcessorsTypes.SLOPPING_ARENA_MOSSIFIER.get();
    }
}

