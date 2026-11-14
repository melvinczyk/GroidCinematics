/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.groid.cinematics.added.bestiary.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.block.AshBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class EmbersBlock
extends Block {
    public static final MapCodec<EmbersBlock> CODEC = null;

    public EmbersBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    public MapCodec<?> codec_() {
        return CODEC;
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully() && entity instanceof LivingEntity) {
            entity.hurt(level.damageSources().hotFloor(), 1.0f);
        }
        AshBlock.kick(level, entity, (double)pos.getY() + 1.0);
        super.stepOn(level, pos, state, entity);
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (rnd.nextInt(8) == 0) {
            level.addParticle((ParticleOptions)ParticleTypes.SMALL_FLAME, (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + 1.02, (double)pos.getZ() + rnd.nextDouble(), 0.0, 0.01 + rnd.nextDouble() * 0.02, 0.0);
        }
        if (rnd.nextInt(14) == 0) {
            level.addParticle((ParticleOptions)ParticleTypes.SMOKE, (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + 1.05, (double)pos.getZ() + rnd.nextDouble(), rnd.nextGaussian() * 0.01, 0.02, rnd.nextGaussian() * 0.01);
        }
        if (rnd.nextInt(2600) == 0) {
            level.playLocalSound((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.2f + rnd.nextFloat() * 0.14f, 0.6f + rnd.nextFloat() * 0.4f, false);
        }
    }
}

