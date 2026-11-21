/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.RotatedPillarBlock
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 */
package com.groid.cinematics.added.bestiary.block;

import com.groid.cinematics.added.bestiary.block.AshBlock;
import com.groid.cinematics.added.bestiary.block.AshLayerBlock;
import com.groid.cinematics.added.bestiary.block.EmbersBlock;
import com.groid.cinematics.added.bestiary.block.ScorchedEarthBlock;
import com.groid.cinematics.added.bestiary.block.SmoulderingLogBlock;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredItem;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class SkarrnBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("bestiary");
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("bestiary");
    private static final List<DeferredItem<? extends Item>> ITEM_LIST = new ArrayList<DeferredItem<? extends Item>>();
    public static final DeferredBlock<Block> ASH = SkarrnBlocks.reg("ash", () -> new AshBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.4f).sound(SoundType.SAND).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<AshLayerBlock> ASH_LAYER = SkarrnBlocks.reg("ash_layer", () -> new AshLayerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.15f).sound(SoundType.SAND).noOcclusion().replaceable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<ScorchedEarthBlock> SCORCHED_EARTH = SkarrnBlocks.reg("scorched_earth", () -> new ScorchedEarthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(0.6f).sound(SoundType.ROOTED_DIRT)));
    public static final DeferredBlock<RotatedPillarBlock> CHARRED_LOG = SkarrnBlocks.reg("charred_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.8f).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<SmoulderingLogBlock> SMOULDERING_LOG = SkarrnBlocks.reg("smouldering_log", () -> new SmoulderingLogBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.8f).sound(SoundType.WOOD).lightLevel(s -> 7).ignitedByLava()));
    public static final DeferredBlock<ScorchedEarthBlock> CHARCOAL_BLOCK = SkarrnBlocks.reg("charcoal_block", () -> new ScorchedEarthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.4f).sound(SoundType.BASALT)));
    public static final DeferredBlock<EmbersBlock> EMBERS = SkarrnBlocks.reg("embers", () -> new EmbersBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f).sound(SoundType.BASALT).lightLevel(s -> 10).requiresCorrectToolForDrops()));

    private SkarrnBlocks() {
    }

    private static <T extends Block> DeferredBlock<T> reg(String name, Supplier<T> block) {
        DeferredHolder b = BLOCKS.register(name, block);
        ITEM_LIST.add(ITEMS.registerSimpleBlockItem(name, b));
        return (DeferredBlock<T>) (Object) b;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    public static List<DeferredItem<? extends Item>> items() {
        return ITEM_LIST;
    }
}

