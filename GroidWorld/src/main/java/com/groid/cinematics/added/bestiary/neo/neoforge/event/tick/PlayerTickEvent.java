/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.tick;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerTickEvent
extends Event {
    private final Player player;

    protected PlayerTickEvent(Player player) {
        this.player = player;
    }

    public Player getEntity() {
        return this.player;
    }

    public static class Post
    extends PlayerTickEvent {
        public Post(Player player) {
            super(player);
        }
    }

    public static class Pre
    extends PlayerTickEvent {
        public Pre(Player player) {
            super(player);
        }
    }
}

