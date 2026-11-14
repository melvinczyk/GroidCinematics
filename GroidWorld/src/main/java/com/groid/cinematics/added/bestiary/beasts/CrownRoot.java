/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.IntegerProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class CrownRoot
extends Block {
    public static final IntegerProperty PART = IntegerProperty.create((String)"part", (int)0, (int)5);
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("bestiary");
    public static final DeferredBlock<CrownRoot> ROOT = BLOCKS.register("crown_root", () -> new CrownRoot(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(-1.0f, 3600000.0f).sound(SoundType.ROOTED_DIRT).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));

    public CrownRoot(BlockBehaviour.Properties p) {
        super(p);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)PART, (Comparable)Integer.valueOf(0)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(new Property[]{PART});
    }

    public static BlockState part(int p) {
        return (BlockState)((CrownRoot)(ROOT.get())).defaultBlockState().setValue((Property)PART, (Comparable)Integer.valueOf(p));
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}

