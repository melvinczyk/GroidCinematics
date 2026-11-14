/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class DeferredItem<I extends Item>
extends DeferredHolder<Item, I>
implements ItemLike {
    protected DeferredItem(ResourceKey<Item> key) {
        super(key);
    }

    public Item asItem() {
        return (Item)this.get();
    }

    public ItemStack toStack() {
        return new ItemStack((ItemLike)this.get());
    }

    public ItemStack toStack(int count) {
        return new ItemStack((ItemLike)this.get(), count);
    }
}

