/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.RotatedPillarBlock
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.groid.cinematics.added.bestiary.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class SmoulderingLogBlock
extends RotatedPillarBlock {
    public static final MapCodec<SmoulderingLogBlock> CODEC = null;

    public SmoulderingLogBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    public MapCodec<?> codec_() {
        return CODEC;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (rnd.nextInt(8) == 0) {
            level.addParticle((ParticleOptions)ParticleTypes.SMOKE, (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + 1.02, (double)pos.getZ() + rnd.nextDouble(), rnd.nextGaussian() * 0.008, 0.015, rnd.nextGaussian() * 0.008);
        }
        if (rnd.nextInt(24) == 0) {
            level.addParticle((ParticleOptions)ParticleTypes.SMALL_FLAME, (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + rnd.nextDouble(), (double)pos.getZ() + rnd.nextDouble(), 0.0, 0.01, 0.0);
        }
    }
}

