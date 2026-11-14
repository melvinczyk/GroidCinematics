/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.Block
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class DeferredBlock<B extends Block>
extends DeferredHolder<Block, B>
implements ItemLike {
    protected DeferredBlock(ResourceKey<Block> key) {
        super(key);
    }

    public Item asItem() {
        return ((Block)this.get()).asItem();
    }

    public ItemStack toStack() {
        return new ItemStack((ItemLike)this);
    }
}

