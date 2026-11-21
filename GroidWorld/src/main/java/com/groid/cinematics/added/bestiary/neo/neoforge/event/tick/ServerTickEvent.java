/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.tick;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import net.minecraft.server.MinecraftServer;

public abstract class ServerTickEvent
extends Event {
    private final MinecraftServer server;

    protected ServerTickEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public boolean hasTime() {
        return true;
    }

    public static class Post
    extends ServerTickEvent {
        public Post(MinecraftServer server) {
            super(server);
        }
    }

    public static class Pre
    extends ServerTickEvent {
        public Pre(MinecraftServer server) {
            super(server);
        }
    }
}

