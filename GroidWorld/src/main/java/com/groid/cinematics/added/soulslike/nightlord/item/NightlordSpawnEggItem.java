package com.groid.cinematics.added.soulslike.nightlord.item;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;

public class NightlordSpawnEggItem
extends ForgeSpawnEggItem {
    private static final int NO_TINT = 0xFFFFFF;

    public NightlordSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type) {
        super(type, 0xFFFFFF, 0xFFFFFF, new Item.Properties());
    }

    public int getColor(int tintIndex) {
        return 0xFFFFFF;
    }
}

