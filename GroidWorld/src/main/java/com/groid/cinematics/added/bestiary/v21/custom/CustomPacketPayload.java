/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.bestiary.v21.custom;

import net.minecraft.resources.ResourceLocation;

public interface CustomPacketPayload {
    public Type<? extends CustomPacketPayload> type();

    public record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}

