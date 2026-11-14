/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.groid.cinematics.added.bestiary.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.fx.SkarrnParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class AshBlock
extends Block {
    public static final MapCodec<AshBlock> CODEC = null;

    public AshBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    public MapCodec<?> codec_() {
        return CODEC;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        AshBlock.drift(level, pos, rnd, 1.0, 16);
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        AshBlock.kick(level, entity, (double)pos.getY() + 1.0);
        super.stepOn(level, pos, state, entity);
    }

    public static void kick(Level level, Entity entity, double top) {
        int i;
        if (!level.isClientSide) {
            return;
        }
        double sp = entity.getDeltaMovement().horizontalDistance();
        if (sp < 0.015) {
            return;
        }
        RandomSource rnd = level.getRandom();
        float w = Math.max(0.6f, entity.getBbWidth());
        int n = 1 + (int)Math.min(4.0, sp * 14.0 * (double)w);
        double bx = entity.getDeltaMovement().x / (sp + 1.0E-9);
        double bz = entity.getDeltaMovement().z / (sp + 1.0E-9);
        for (i = 0; i < n; ++i) {
            double x = entity.getX() + rnd.nextGaussian() * (double)w * 0.35;
            double z = entity.getZ() + rnd.nextGaussian() * (double)w * 0.35;
            double push = 0.03 + sp * 0.35;
            level.addParticle(rnd.nextInt(3) == 0 ? (ParticleOptions)SkarrnParticles.ASH_FLAKE.get() : (ParticleOptions)SkarrnParticles.ASH_PUFF.get(), x, top + rnd.nextDouble() * 0.25, z, -bx * push + rnd.nextGaussian() * 0.03, 0.04 + rnd.nextDouble() * (0.08 + sp * 0.4), -bz * push + rnd.nextGaussian() * 0.03);
        }
        if (sp > 0.2 && rnd.nextInt(3) == 0) {
            for (i = 0; i < 3; ++i) {
                level.addParticle((ParticleOptions)SkarrnParticles.ASH_FLAKE.get(), entity.getX() + rnd.nextGaussian() * (double)w * 0.5, top + 0.1 + rnd.nextDouble() * 0.5, entity.getZ() + rnd.nextGaussian() * (double)w * 0.5, rnd.nextGaussian() * 0.06, 0.06 + rnd.nextDouble() * 0.12, rnd.nextGaussian() * 0.06);
            }
        }
    }

    static void drift(Level level, BlockPos pos, RandomSource rnd, double top, int chance) {
        if (!level.getBlockState(pos.above()).isAir() || rnd.nextInt(chance) != 0) {
            return;
        }
        level.addParticle((ParticleOptions)SkarrnParticles.ASH_FLAKE.get(), (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + top + rnd.nextDouble() * 0.4, (double)pos.getZ() + rnd.nextDouble(), rnd.nextGaussian() * 0.02, 0.012 + rnd.nextDouble() * 0.025, rnd.nextGaussian() * 0.02);
        if (rnd.nextInt(9) == 0) {
            level.addParticle((ParticleOptions)SkarrnParticles.ASH_FLAKE.get(), (double)pos.getX() + rnd.nextDouble(), (double)pos.getY() + top + 0.2, (double)pos.getZ() + rnd.nextDouble(), rnd.nextGaussian() * 0.03, 0.05 + rnd.nextDouble() * 0.06, rnd.nextGaussian() * 0.03);
        }
    }
}

