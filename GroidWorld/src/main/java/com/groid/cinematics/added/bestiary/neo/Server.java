/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraftforge.server.ServerLifecycleHooks
 */
package com.groid.cinematics.added.bestiary.neo;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class Server {
    private Server() {
    }

    public static MinecraftServer get() {
        return ServerLifecycleHooks.getCurrentServer();
    }
}

