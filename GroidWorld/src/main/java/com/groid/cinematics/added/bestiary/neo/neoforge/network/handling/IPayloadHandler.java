/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.network.handling;

import com.groid.cinematics.added.bestiary.neo.neoforge.network.handling.IPayloadContext;

@FunctionalInterface
public interface IPayloadHandler<T> {
    public void handle(T var1, IPayloadContext var2);
}

