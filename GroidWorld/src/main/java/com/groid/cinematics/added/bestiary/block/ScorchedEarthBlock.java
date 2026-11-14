/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.groid.cinematics.added.bestiary.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.block.AshBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ScorchedEarthBlock
extends Block {
    public static final MapCodec<ScorchedEarthBlock> CODEC = null;

    public ScorchedEarthBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    public MapCodec<?> codec_() {
        return CODEC;
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        AshBlock.kick(level, entity, (double)pos.getY() + 1.0);
        super.stepOn(level, pos, state, entity);
    }
}

