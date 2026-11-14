/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package com.groid.cinematics.added.bestiary.beasts;

import net.minecraft.nbt.CompoundTag;

public interface Wounded {
    public static final int FLESH = 0;
    public static final int ICHOR = 1;
    public static final int MOLTEN = 2;
    public static final int ICE = 3;

    public CompoundTag wounds();

    default public int woundStyle() {
        return 0;
    }
}

