package com.groid.cinematics.trophy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Whose trophy it is: the fighter it was given to (or, for one given before 0.122.0, who held it: {@code TrophyRewards.stamp}). Kept
 * beside the {@link Solo} mark in the Forge data (ForgeData: {Owner, OwnerId}), so it rides placing, breaking and Twilight Forest's
 * trophies as that does. A trophy's look follows its owner's record live ({@code client/TrophyTier}): it turns gold once they have
 * soloed its boss, wherever it is, without a new one being given.
 */
public record Owner(String name, UUID id) {
    @Nullable
    private static Owner read(@Nullable CompoundTag forgeData) {
        if (forgeData == null || !forgeData.hasUUID("OwnerId")) return null;
        return new Owner(forgeData.getString("Owner"), forgeData.getUUID("OwnerId"));
    }

    @Nullable
    public static Owner of(BlockEntity be) {
        return be == null ? null : read(be.getPersistentData());
    }

    @Nullable
    public static Owner of(ItemStack stack) {
        CompoundTag t = BlockItem.getBlockEntityData(stack);
        return t == null ? null : read(t.getCompound("ForgeData"));
    }

    public CompoundTag tag() {
        CompoundTag t = new CompoundTag();
        t.putString("Owner", name);
        t.putUUID("OwnerId", id);
        return t;
    }

    /** Marks a trophy item as this player's. */
    public ItemStack mark(ItemStack stack) {
        CompoundTag be = stack.getOrCreateTagElement("BlockEntityTag");
        CompoundTag fd = be.getCompound("ForgeData");
        fd.merge(tag());
        be.put("ForgeData", fd);
        return stack;
    }
}
