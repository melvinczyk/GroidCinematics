/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.FriendlyByteBuf
 */
package com.groid.cinematics.added.bestiary.v21;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

public class RegistryFriendlyByteBuf
extends FriendlyByteBuf {
    public RegistryFriendlyByteBuf(ByteBuf source) {
        super(source);
    }

    public static RegistryFriendlyByteBuf of(FriendlyByteBuf buf) {
        RegistryFriendlyByteBuf r;
        return buf instanceof RegistryFriendlyByteBuf ? (r = (RegistryFriendlyByteBuf)buf) : new RegistryFriendlyByteBuf((ByteBuf)buf);
    }
}

