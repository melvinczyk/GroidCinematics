package com.groid.cinematics.trophy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A solo trophy's mark: who soloed the boss and in how long (ms; -1 untimed). Kept in the block entity's Forge data (ForgeData:
 * {Soloist, SoloMs}), which every block entity saves and loads, ours and Twilight Forest's alike; on the item it is the same under
 * BlockEntityTag, so placing it restores it and {@link TrophySoloLoot} puts it back on the drop.
 */
public record Solo(String name, long ms) {
    @Nullable
    private static Solo read(@Nullable CompoundTag forgeData) {
        if (forgeData == null || forgeData.getString("Soloist").isEmpty()) return null;
        return new Solo(forgeData.getString("Soloist"), forgeData.contains("SoloMs") ? forgeData.getLong("SoloMs") : -1);
    }

    @Nullable
    public static Solo of(BlockEntity be) {
        return be == null ? null : read(be.getPersistentData());
    }

    @Nullable
    public static Solo of(ItemStack stack) {
        CompoundTag t = BlockItem.getBlockEntityData(stack);
        return t == null ? null : read(t.getCompound("ForgeData"));
    }

    public CompoundTag tag() {
        CompoundTag t = new CompoundTag();
        t.putString("Soloist", name);
        if (ms >= 0) t.putLong("SoloMs", ms);
        return t;
    }

    /** Marks a trophy item as this soloist's. */
    public ItemStack mark(ItemStack stack) {
        CompoundTag be = stack.getOrCreateTagElement("BlockEntityTag");
        CompoundTag fd = be.getCompound("ForgeData");
        fd.merge(tag());
        be.put("ForgeData", fd);
        return stack;
    }
}
