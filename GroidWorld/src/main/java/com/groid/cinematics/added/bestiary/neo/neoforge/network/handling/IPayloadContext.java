/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import net.minecraft.world.entity.player.Player;

public interface IPayloadContext {
    public Player player();

    public CompletableFuture<Void> enqueueWork(Runnable var1);
}

